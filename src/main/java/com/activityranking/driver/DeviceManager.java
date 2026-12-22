package com.activityranking.driver;

import com.activityranking.config.ConfigManager;
import com.activityranking.enums.Platform;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class DeviceManager {

    public record Device(Platform platform, String udid, int sessionPort,
                         String derivedDataPath, Integer mjpegPort) {
    }

    private final Map<Platform, ArrayDeque<Device>> available = new EnumMap<>(Platform.class);
    private final Set<Device> leased = new HashSet<>();

    // Device pools: Build platform pools with unique session resources.
    public DeviceManager(Set<Platform> platforms) {
        if (platforms.isEmpty()) {
            throw new IllegalArgumentException("Select at least one platform");
        }

        Set<String> udids = new HashSet<>();
        Set<Integer> ports = new HashSet<>();
        Set<String> paths = new HashSet<>();

        for (Platform platform : platforms) {
            ConfigManager config = new ConfigManager(platform);
            List<String> devices = values(config.get("device.udid"));
            boolean ios = platform == Platform.IOS;
            String portKey = ios ? "wda.local.ports" : "system.ports";
            List<String> sessionPorts = values(config.get(portKey));
            List<String> derivedPaths = ios
                    ? values(config.get("wda.derived.data.paths")) : List.of();
            List<String> mjpegPorts = ios
                    ? values(config.get("mjpeg.server.ports")) : List.of();

            // Resource alignment: Match devices with corresponding ports and paths.
            if (devices.size() != sessionPorts.size()
                    || (ios && (devices.size() != derivedPaths.size()
                    || devices.size() != mjpegPorts.size()))) {
                throw new IllegalArgumentException("Device and port/path counts differ: " + platform);
            }

            // Resource isolation: Reject duplicate device identifiers, ports and WDA paths.
            ArrayDeque<Device> pool = new ArrayDeque<>();
            for (int i = 0; i < devices.size(); i++) {
                String udid = devices.get(i);
                if (!udids.add(udid)) {
                    throw new IllegalArgumentException("Duplicate device: " + udid);
                }
                int port = uniquePort(sessionPorts.get(i), ports);
                String path = ios ? derivedPaths.get(i) : "";
                if (ios && !paths.add(path)) {
                    throw new IllegalArgumentException("Duplicate WDA derived data path: " + path);
                }
                Integer mjpeg = ios ? uniquePort(mjpegPorts.get(i), ports) : null;
                pool.addLast(new Device(platform, udid, port, path, mjpeg));
            }
            available.put(platform, pool);
        }
    }

    // Device allocation: Wait until an available device can be leased.
    public synchronized Device acquire(Platform platform) {
        ArrayDeque<Device> pool = pool(platform);
        while (pool.isEmpty()) {
            // Pool exhaustion: Fail when no usable devices can become available.
            if (leased.stream().noneMatch(device -> device.platform() == platform)) {
                throw new IllegalStateException("No usable devices for " + platform);
            }
            try {
                // Thread coordination: Release the monitor while waiting for device availability.
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while waiting for " + platform, e);
            }
        }
        Device device = pool.removeFirst();
        leased.add(device);
        return device;
    }

    // Device release: Return healthy devices and wake waiting workers.
    public synchronized void release(Device device) {
        removeLease(device);
        pool(device.platform()).addLast(device);
        notifyAll();
    }

    public synchronized void quarantine(Device device) {
        removeLease(device);
        // Device quarantine: Prevent reuse when session state is uncertain.
        notifyAll();
    }

    // Device capacity: Count available and currently leased devices.
    public synchronized int capacity(Platform platform) {
        return pool(platform).size()
                + (int) leased.stream().filter(device -> device.platform() == platform).count();
    }

    private void removeLease(Device device) {
        if (!leased.remove(Objects.requireNonNull(device))) {
            throw new IllegalStateException("Device is not leased: " + device.udid());
        }
    }

    private ArrayDeque<Device> pool(Platform platform) {
        ArrayDeque<Device> pool = available.get(platform);
        if (pool == null) {
            throw new IllegalArgumentException("Platform is not configured: " + platform);
        }
        return pool;
    }

    private static List<String> values(String value) {
        List<String> items = Arrays.stream(value.split(",", -1)).map(String::trim).toList();
        if (items.stream().anyMatch(String::isEmpty)) {
            throw new IllegalArgumentException("Empty device, port or path entry");
        }
        return items;
    }

    private static int uniquePort(String value, Set<Integer> ports) {
        int port = Integer.parseInt(value);
        if (port < 1 || port > 65535 || !ports.add(port)) {
            throw new IllegalArgumentException("Invalid or duplicate session port: " + port);
        }
        return port;
    }
}
