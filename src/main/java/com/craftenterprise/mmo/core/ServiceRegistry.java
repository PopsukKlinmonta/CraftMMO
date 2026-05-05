package com.craftenterprise.mmo.core;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tiny DI container. Registration order is preserved so startAll() and
 * stopAll() can run lifecycle hooks deterministically.
 */
public final class ServiceRegistry {

    private final Map<Class<?>, Object> services = new LinkedHashMap<>();

    public <T> void register(T service) {
        services.put(service.getClass(), service);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(Class<T> type) {
        Object exact = services.get(type);
        if (exact != null) return (T) exact;
        // search by assignable
        for (Object o : services.values()) {
            if (type.isInstance(o)) return (T) o;
        }
        throw new IllegalStateException("Service not registered: " + type.getName());
    }

    public boolean has(Class<?> type) {
        if (services.containsKey(type)) return true;
        for (Object o : services.values()) if (type.isInstance(o)) return true;
        return false;
    }

    public void startAll() {
        for (Object o : services.values()) {
            if (o instanceof Service s) {
                try { s.start(); }
                catch (Exception e) { throw new RuntimeException("Failed to start " + o.getClass().getSimpleName(), e); }
            }
        }
    }

    public void stopAll() {
        // reverse order
        Object[] arr = services.values().toArray();
        for (int i = arr.length - 1; i >= 0; i--) {
            Object o = arr[i];
            if (o instanceof Service s) {
                try { s.stop(); } catch (Exception ignored) {}
            }
        }
    }

    public interface Service {
        default void start() throws Exception {}
        default void stop() throws Exception {}
    }
}
