package com.jjh.pgsql.operations;

import java.util.List;

public interface ListOperations {

    long lpush(String key, Object... values);

    long rpush(String key, Object... values);

    <T> T lpop(String key, Class<T> type);

    <T> T rpop(String key, Class<T> type);

    <T> List<T> lrange(String key, long start, long end, Class<T> type);

    long llen(String key);
}
