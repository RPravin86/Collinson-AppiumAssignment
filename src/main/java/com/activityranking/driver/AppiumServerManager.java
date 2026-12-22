package com.activityranking.driver;

import com.activityranking.config.ConfigManager;
import com.activityranking.enums.Platform;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class AppiumServerManager {

    private final Map<Platform, URL> endpoints = new EnumMap<>(Platform.class);
    private final Map<Integer, AppiumDriverLocalService> localServices = new HashMap<>();

    // Server startup: Resolve endpoints and start framework-owned local services.
    public synchronized void start(Set<Platform> platforms) {
        if (platforms.isEmpty() || !endpoints.isEmpty()) {
            throw new IllegalStateException("Select platforms and start servers once per suite");
        }

        try {
            for (Platform platform : platforms) {
                ConfigManager config = new ConfigManager(platform);
                URI uri = URI.create(config.get("appium.server.url"));
                if (uri.getHost() == null
                        || !("http".equalsIgnoreCase(uri.getScheme())
                        || "https".equalsIgnoreCase(uri.getScheme()))) {
                    throw new IllegalArgumentException("Invalid Appium server URL for " + platform);
                }

                URL endpoint = switch (config.get("appium.server.mode")) {
                    case "local" -> startLocal(uri);
                    case "remote" -> toUrl(uri);
                    default -> throw new IllegalArgumentException("Unknown Appium server mode");
                };
                endpoints.put(platform, endpoint);
            }
        } catch (RuntimeException | Error failure) {
            // Startup rollback: Stop owned services if initialization fails.
            try {
                stop();
            } catch (RuntimeException cleanup) {
                failure.addSuppressed(cleanup);
            }
            throw failure;
        }
    }

    public synchronized URL getUrl(Platform platform) {
        URL endpoint = endpoints.get(platform);
        if (endpoint == null) {
            throw new IllegalStateException("No Appium endpoint for " + platform);
        }
        return endpoint;
    }

    // Server shutdown: Stop owned services without affecting remote endpoints.
    public synchronized void stop() {
        RuntimeException failure = null;
        // Shutdown resilience: Attempt every server shutdown despite individual failures.
        for (AppiumDriverLocalService service : localServices.values()) {
            try {
                service.stop();
            } catch (RuntimeException e) {
                if (failure == null) {
                    failure = e;
                } else {
                    failure.addSuppressed(e);
                }
            }
        }
        localServices.clear();
        endpoints.clear();
        if (failure != null) {
            throw failure;
        }
    }

    private URL startLocal(URI uri) {
        String path = uri.getPath();
        int port = uri.getPort();
        // Local endpoint: Restrict managed servers to loopback HTTP endpoints.
        if (!"http".equalsIgnoreCase(uri.getScheme())
                || !("127.0.0.1".equals(uri.getHost()) || "localhost".equalsIgnoreCase(uri.getHost()))
                || port < 1 || port > 65535
                || !(path.isEmpty() || "/".equals(path))
                || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) {
            throw new IllegalArgumentException("Local Appium requires an HTTP loopback URL with port and root path");
        }

        // Server reuse: Share a local service on the same port.
        AppiumDriverLocalService service = localServices.get(port);
        if (service == null) {
            service = AppiumDriverLocalService.buildService(new AppiumServiceBuilder()
                    .withIPAddress("127.0.0.1")
                    .usingPort(port));
            localServices.put(port, service);
            service.start();
        }
        if (!service.isRunning()) {
            throw new IllegalStateException("Appium server is not running on port " + port);
        }
        return service.getUrl();
    }

    private URL toUrl(URI uri) {
        try {
            return uri.toURL();
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid Appium server URL", e);
        }
    }
}
