package com.jjh.pgsql.operations;

import com.jjh.pgsql.serializer.JacksonSerializer;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class HashOperationsImpl implements HashOperations {

    private final JdbcTemplate jdbcTemplate;

    public HashOperationsImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void hset(String key, String field, Object value) {
        String sql = "INSERT INTO pgsql_hash (key, field, value, updated_at) VALUES (?, ?, ?, NOW()) " +
                     "ON CONFLICT (key, field) DO UPDATE SET value = ?, updated_at = NOW()";
        jdbcTemplate.update(sql, key, field, JacksonSerializer.serialize(value),
                           JacksonSerializer.serialize(value));
    }

    @Override
    public <T> T hget(String key, String field, Class<T> type) {
        String sql = "SELECT value FROM pgsql_hash WHERE key = ? AND field = ?";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
            JacksonSerializer.deserialize(rs.getString("value"), type), key, field);
    }

    @Override
    public boolean hdel(String key, String... fields) {
        if (fields == null || fields.length == 0) {
            return false;
        }
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) placeholders.append(",");
            placeholders.append("?");
        }
        String sql = "DELETE FROM pgsql_hash WHERE key = ? AND field IN (" + placeholders + ")";
        Object[] params = new Object[fields.length + 1];
        params[0] = key;
        System.arraycopy(fields, 0, params, 1, fields.length);
        return jdbcTemplate.update(sql, params) > 0;
    }

    @Override
    public <T> List<T> hgetall(String key, Class<T> type) {
        String sql = "SELECT value FROM pgsql_hash WHERE key = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) ->
            JacksonSerializer.deserialize(rs.getString("value"), type), key);
    }

    @Override
    public boolean hexists(String key, String field) {
        String sql = "SELECT 1 FROM pgsql_hash WHERE key = ? AND field = ? LIMIT 1";
        return jdbcTemplate.queryForObject(sql, Integer.class, key, field) != null;
    }

    @Override
    public long hlen(String key) {
        String sql = "SELECT COUNT(*) FROM pgsql_hash WHERE key = ?";
        return jdbcTemplate.queryForObject(sql, Long.class, key);
    }
}
