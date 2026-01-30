package com.jjh.pgsql.operations;

import java.util.List;

public interface HashOperations {

    void hset(String key, String field, Object value);

    <T> T hget(String key, String field, Class<T> type);

    boolean hdel(String key, String... fields);

    <T> List<T> hgetall(String key, Class<T> type);

    boolean hexists(String key, String field);

    long hlen(String key);
}
