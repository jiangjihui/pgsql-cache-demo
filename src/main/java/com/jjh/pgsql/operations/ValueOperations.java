package com.jjh.pgsql.operations;

public interface ValueOperations {

    void set(String key, Object value);

    void set(String key, Object value, long timeout, java.util.concurrent.TimeUnit unit);

    <T> T get(String key, Class<T> type);

    boolean exists(String key);

    boolean delete(String key);

    boolean expire(String key, long timeout, java.util.concurrent.TimeUnit unit);

    long ttl(String key);
}
