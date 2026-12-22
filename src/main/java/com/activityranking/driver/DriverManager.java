package com.activityranking.driver;

import com.activityranking.enums.Platform;
import io.appium.java_client.AppiumDriver;

import java.net.URL;

public final class DriverManager {

    private record Session(AppiumDriver driver, DeviceManager.Device device, DeviceManager devices) {
    }

    // Thread ownership: Keep driver and device lease on the same thread.
    private static final ThreadLocal<Session> SESSION = new ThreadLocal<>();

    private DriverManager() {
    }

    // Session creation: Lease a device before opening the driver session.
    public static void startSession(Platform platform, DeviceManager devices,
                                    AppiumServerManager servers) {
        if (hasDriver()) {
            throw new IllegalStateException("Thread already owns a driver session");
        }

        URL endpoint = servers.getUrl(platform);
        DeviceManager.Device device = devices.acquire(platform);
        try {
            AppiumDriver driver = DriverFactory.createDriver(device, endpoint);
            SESSION.set(new Session(driver, device, devices));
        } catch (RuntimeException | Error failure) {
            // Session failure: Quarantine devices with potentially active remote sessions.
            devices.quarantine(device);
            throw failure;
        }
    }

    public static AppiumDriver getDriver() {
        return session().driver();
    }

    public static DeviceManager.Device getDevice() {
        return session().device();
    }

    public static boolean hasDriver() {
        return SESSION.get() != null;
    }

    // Session cleanup: Quit before releasing the device; quarantine failed sessions.
    public static void quitDriver() {
        Session current = SESSION.get();
        if (current == null) {
            return;
        }

        try {
            current.driver().quit();
        } catch (RuntimeException | Error failure) {
            current.devices().quarantine(current.device());
            throw failure;
        } finally {
            // Thread cleanup: Remove session references even when driver cleanup fails.
            SESSION.remove();
        }
        current.devices().release(current.device());
    }

    private static Session session() {
        Session current = SESSION.get();
        if (current == null) {
            throw new IllegalStateException("No driver session for the current thread");
        }
        return current;
    }
}
