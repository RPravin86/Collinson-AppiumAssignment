package com.activityranking.hooks;

import com.activityranking.driver.AppiumServerManager;
import com.activityranking.driver.DeviceManager;
import com.activityranking.driver.DriverManager;
import com.activityranking.enums.Platform;
import com.activityranking.utilities.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Hooks {

    private static final Logger LOG = LogManager.getLogger(Hooks.class);

    private record Execution(Platform platform, DeviceManager devices, AppiumServerManager servers) {
    }

    private static final ThreadLocal<Execution> EXECUTION = new ThreadLocal<>();

    // Worker context: Pass platform and shared managers to the current worker.
    public static void bind(Platform platform, DeviceManager devices, AppiumServerManager servers) {
        EXECUTION.set(new Execution(platform, devices, servers));
    }

    public static void unbind() {
        EXECUTION.remove();
    }

    // Scenario setup: Create the driver before step methods access page objects.
    @Before
    public void setUp(Scenario scenario) {
        Execution execution = EXECUTION.get();
        if (execution == null) {
            throw new IllegalStateException("Scenario has no execution context");
        }
        LOG.info("Starting {} on {}", scenario.getName(), execution.platform());
        scenario.log("Platform: " + execution.platform());
        DriverManager.startSession(execution.platform(), execution.devices(), execution.servers());
        scenario.log("Device: " + DriverManager.getDevice().udid());
    }

    // Failure evidence: Capture screenshots before closing the session.
    @After
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed() && DriverManager.hasDriver()) {
                try {
                    scenario.attach(ScreenshotUtils.capture(), "image/png",
                            "Failure - " + DriverManager.getDevice().platform());
                } catch (RuntimeException e) {
                    LOG.warn("Could not capture failure screenshot", e);
                }
            }
        } finally {
            // Guaranteed cleanup: Close the driver even when screenshot handling fails.
            cleanup();
            LOG.info("Finished {}: {}", scenario.getName(), scenario.getStatus());
        }
    }

    public static void cleanup() {
        DriverManager.quitDriver();
    }
}
