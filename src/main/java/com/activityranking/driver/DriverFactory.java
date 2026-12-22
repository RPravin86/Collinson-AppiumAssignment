package com.activityranking.driver;

import com.activityranking.config.ConfigManager;
import com.activityranking.enums.Platform;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.openqa.selenium.MutableCapabilities;

import java.net.URL;
import java.nio.file.Path;

public final class DriverFactory {

    private DriverFactory() {
    }

    // Driver creation: Select capabilities for the leased device.
    public static AppiumDriver createDriver(DeviceManager.Device device, URL serverUrl) {
        ConfigManager config = new ConfigManager(device.platform());
        String udid = device.udid();
        if (udid.matches("(ANDROID|IOS)_\\d+")) {
            throw new IllegalArgumentException("Replace placeholder device UDID before execution: " + udid);
        }

        if (device.platform() == Platform.ANDROID) {
            UiAutomator2Options options = new UiAutomator2Options();
            setCommon(options, config, device);
            // Android port: Assign a distinct UiAutomator2 communication port.
            options.setCapability("appium:systemPort", device.sessionPort());
            String appPackage = config.get("app.package");
            String appActivity = config.get("app.activity");
            // App launch: Require an APK path or installed application identifiers.
            if (config.get("app.path").isEmpty() && (appPackage.isEmpty() || appActivity.isEmpty())) {
                throw new IllegalArgumentException("Configure Android app.path or app.package and app.activity");
            }
            setIfPresent(options, "appium:appPackage", appPackage);
            setIfPresent(options, "appium:appActivity", appActivity);
            return new AndroidDriver(serverUrl, options);
        }

        XCUITestOptions options = new XCUITestOptions();
        setCommon(options, config, device);
        // iOS isolation: Assign dedicated WDA and MJPEG resources.
        options.setCapability("appium:wdaLocalPort", device.sessionPort());
        options.setCapability("appium:mjpegServerPort", device.mjpegPort());
        options.setCapability("appium:derivedDataPath", serverPath(config, device.derivedDataPath()));
        String bundleId = config.get("app.bundle.id");
        if (config.get("app.path").isEmpty() && bundleId.isEmpty()) {
            throw new IllegalArgumentException("Configure iOS app.path or app.bundle.id");
        }
        setIfPresent(options, "appium:bundleId", bundleId);
        return new IOSDriver(serverUrl, options);
    }

    // Shared capabilities: Apply settings common to both platforms.
    private static void setCommon(MutableCapabilities options, ConfigManager config,
                                  DeviceManager.Device device) {
        options.setCapability("appium:udid", device.udid());
        setIfPresent(options, "appium:deviceName", config.get("device.name"));
        setIfPresent(options, "appium:platformVersion", config.get("platform.version"));
        setIfPresent(options, "appium:app", serverPath(config, config.get("app.path")));
        options.setCapability("appium:noReset", Boolean.parseBoolean(config.get("app.no.reset")));
        options.setCapability("appium:newCommandTimeout", config.getInt("new.command.timeout.seconds"));
    }

    // App path: Resolve local paths without rewriting remote paths.
    private static String serverPath(ConfigManager config, String path) {
        if (path.isEmpty() || path.contains("://") || !"local".equals(config.get("appium.server.mode"))) {
            return path;
        }
        return Path.of(path).toAbsolutePath().normalize().toString();
    }

    private static void setIfPresent(MutableCapabilities options, String key, String value) {
        if (!value.isEmpty()) {
            options.setCapability(key, value);
        }
    }
}
