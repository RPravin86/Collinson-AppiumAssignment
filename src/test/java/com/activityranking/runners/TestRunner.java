package com.activityranking.runners;

import com.activityranking.config.ConfigManager;
import com.activityranking.driver.AppiumServerManager;
import com.activityranking.driver.DeviceManager;
import com.activityranking.enums.Platform;
import com.activityranking.hooks.Hooks;
import io.cucumber.testng.CucumberOptions;
import io.cucumber.testng.FeatureWrapper;
import io.cucumber.testng.PickleWrapper;
import io.cucumber.testng.TestNGCucumberRunner;
import org.testng.ITestContext;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@CucumberOptions(features = "classpath:features",
        glue = {"com.activityranking.steps", "com.activityranking.hooks"})
public class TestRunner {

    private final Map<Platform, TestNGCucumberRunner> runners = new EnumMap<>(Platform.class);
    private final AppiumServerManager servers = new AppiumServerManager();
    private DeviceManager devices;
    private Set<Platform> platforms;
    private boolean dryRun;

    // Runner configuration: Read execution options before initializing platform runners.
    private void configure(ITestContext context) {
        ConfigManager config = new ConfigManager();
        platforms = switch (config.get("platform").toLowerCase(Locale.ROOT)) {
            case "android" -> EnumSet.of(Platform.ANDROID);
            case "ios" -> EnumSet.of(Platform.IOS);
            case "both" -> EnumSet.allOf(Platform.class);
            default -> throw new IllegalArgumentException("Use android, ios or both");
        };

        boolean parallel = Boolean.parseBoolean(config.get("parallel.execution"));
        int requested = config.getInt("thread.count");
        if (requested < 1) {
            throw new IllegalArgumentException("thread.count must be positive");
        }

        dryRun = Boolean.parseBoolean(System.getProperty("cucumber.execution.dry-run",
                System.getenv().getOrDefault("CUCUMBER_EXECUTION_DRY_RUN", "false")));
        // Dry-run mode: Skip device allocation during scenario binding validation.
        if (!dryRun) {
            devices = new DeviceManager(platforms);
            int capacity = platforms.stream().mapToInt(devices::capacity).sum();
            requested = Math.min(requested, capacity);
        }
        // Worker limit: Cap parallel workers by capacity or use one worker.
        context.getSuite().getXmlSuite().setDataProviderThreadCount(parallel ? requested : 1);
    }

    // Runner lifecycle: Initialize through a lifecycle supporting TestNG context injection.
    @BeforeClass(alwaysRun = true)
    public void start(ITestContext context) {
        configure(context);
        // Report protection: Reject overrides that could conflict with platform reports.
        if (System.getProperty("cucumber.plugin") != null
                || System.getenv("CUCUMBER_PLUGIN") != null) {
            throw new IllegalArgumentException("Report plugins are managed per platform by TestRunner");
        }

        // Report separation: Keep Cucumber reports independent for each platform.
        for (Platform platform : platforms) {
            String folder = "target/cucumber/" + platform.name().toLowerCase(Locale.ROOT);
            runners.put(platform, new TestNGCucumberRunner(getClass(), key ->
                "cucumber.plugin".equals(key)
                        ? "html:" + folder + "/report.html,json:" + folder + "/report.json"
                        : null));
        }

        if (!dryRun) {
            servers.start(platforms);
        }
    }

    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        Map<Platform, Object[][]> scenarios = new EnumMap<>(Platform.class);
        runners.forEach((platform, runner) -> scenarios.put(platform, runner.provideScenarios()));
        // Uneven scenario lists: Continue until the longest platform list is exhausted.
        int maxRows = scenarios.values().stream().mapToInt(rows -> rows.length).max().orElse(0);
        List<Object[]> rows = new ArrayList<>();

        // Scenario scheduling: Interleave platform tasks instead of queueing one platform first.
        for (int i = 0; i < maxRows; i++) {
            for (Platform platform : platforms) {
                Object[][] platformRows = scenarios.get(platform);
                if (i < platformRows.length) {
                    rows.add(new Object[]{platform, platformRows[i][0], platformRows[i][1]});
                }
            }
        }
        if (rows.isEmpty()) {
            throw new IllegalStateException("No matching Cucumber scenarios");
        }
        return rows.toArray(Object[][]::new);
    }

    // Scenario execution: Bind each platform-scenario pair to its worker context.
    @Test(groups = "cucumber", dataProvider = "scenarios")
    public void runScenario(Platform platform, PickleWrapper pickle, FeatureWrapper feature) {
        Hooks.bind(platform, devices, servers);
        Throwable failure = null;
        try {
            runners.get(platform).runScenario(pickle.getPickle());
        } catch (RuntimeException | Error e) {
            failure = e;
            throw e;
        } finally {
            try {
                // Cleanup fallback: Close sessions left behind by failed Cucumber hooks.
                Hooks.cleanup();
            } catch (RuntimeException | Error cleanup) {
                if (failure == null) {
                    throw cleanup;
                }
                // Exception preservation: Retain the original failure alongside cleanup errors.
                failure.addSuppressed(cleanup);
            } finally {
                Hooks.unbind();
            }
        }
    }

    // Runner shutdown: Finalize every runner and stop framework-owned servers.
    @AfterClass(alwaysRun = true)
    public void finish() {
        Throwable failure = null;
        // Shutdown resilience: Finalize all runners even if one fails.
        for (TestNGCucumberRunner runner : runners.values()) {
            try {
                runner.finish();
            } catch (RuntimeException | Error e) {
                if (failure == null) {
                    failure = e;
                } else {
                    failure.addSuppressed(e);
                }
            }
        }
        try {
            servers.stop();
        } catch (RuntimeException | Error e) {
            if (failure == null) {
                failure = e;
            } else {
                failure.addSuppressed(e);
            }
        }
        if (failure instanceof RuntimeException runtime) {
            throw runtime;
        }
        if (failure instanceof Error error) {
            throw error;
        }
    }
}
