package com.jjh.pgsql.operations;

import com.jjh.pgsql.serializer.JacksonSerializer;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Duration;
import java.time.Instant;

public class ValueOperationsImpl implements ValueOperations {

    private final JdbcTemplate jdbcTemplate;

    public ValueOperationsImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void set(String key, Object value) {
        String sql = "INSERT INTO pgsql_kv (key, value, updated_at) VALUES (?, ?, NOW()) " +
                     "ON CONFLICT (key) DO UPDATE SET value = ?, updated_at = NOW()";
        jdbcTemplate.update(sql, key, JacksonSerializer.serialize(value), JacksonSerializer.serialize(value));
    }

    @Override
    public void set(String key, Object value, long timeout, java.util.concurrent.TimeUnit unit) {
        long expireSeconds = unit.toSeconds(timeout);
        Instant expireAt = Instant.now().plusSeconds(expireSeconds);
        String sql = "INSERT INTO pgsql_kv (key, value, expire_at, updated_at) VALUES (?, ?, ?, NOW()) " +
                     "ON CONFLICT (key) DO UPDATE SET value = ?, expire_at = ?, updated_at = NOW()";
        jdbcTemplate.update(sql, key, JacksonSerializer.serialize(value), expireAt,
                           JacksonSerializer.serialize(value), expireAt);
    }

    @Override
    public <T> T get(String key, Class<T> type) {
        String sql = "SELECT value FROM pgsql_kv WHERE key = ? AND (expire_at IS NULL OR expire_at > NOW())";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
            JacksonSerializer.deserialize(rs.getString("value"), type), key);
    }

    @Override
    public boolean exists(String key) {
        String sql = "SELECT 1 FROM pgsql_kv WHERE key = ? AND (expire_at IS NULL OR expire_at > NOW()) LIMIT 1";
        return jdbcTemplate.queryForObject(sql, Integer.class, key) != null;
    }

    @Override
    public boolean delete(String key) {
        String sql = "DELETE FROM pgsql_kv WHERE key = ?";
        return jdbcTemplate.update(sql, key) > 0;
    }

    @Override
    public boolean expire(String key, long timeout, java.util.concurrent.TimeUnit unit) {
        long expireSeconds = unit.toSeconds(timeout);
        Instant expireAt = Instant.now().plusSeconds(expireSeconds);
        String sql = "UPDATE pgsql_kv SET expire_at = ? WHERE key = ?";
        return jdbcTemplate.update(sql, expireAt, key) > 0;
    }

    @Override
    public long ttl(String key) {
        String sql = "SELECT expire_at FROM pgsql_kv WHERE key = ?";
        try {
            Instant expireAt = jdbcTemplate.queryForObject(sql, Instant.class, key);
            if (expireAt == null) {
                return -1;
            }
            long seconds = Duration.between(Instant.now(), expireAt).getSeconds();
            return seconds > 0 ? seconds : -2;
        } catch (Exception e) {
            return -2;
        }
    }
}
