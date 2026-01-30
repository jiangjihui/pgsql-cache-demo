package com.jjh.pgsql.operations;

import com.jjh.pgsql.serializer.JacksonSerializer;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class ListOperationsImpl implements ListOperations {

    private final JdbcTemplate jdbcTemplate;

    public ListOperationsImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public long lpush(String key, Object... values) {
        String sql = "INSERT INTO pgsql_list (key, value) VALUES (?, ?)";
        for (Object value : values) {
            jdbcTemplate.update(sql, key, JacksonSerializer.serialize(value));
        }
        return llen(key);
    }

    @Override
    public long rpush(String key, Object... values) {
        String sql = "INSERT INTO pgsql_list (key, value) VALUES (?, ?)";
        for (Object value : values) {
            jdbcTemplate.update(sql, key, JacksonSerializer.serialize(value));
        }
        return llen(key);
    }

    @Override
    public <T> T lpop(String key, Class<T> type) {
        String selectSql = "SELECT value FROM pgsql_list WHERE key = ? ORDER BY id ASC LIMIT 1";
        List<T> results = jdbcTemplate.query(selectSql, (rs, rowNum) ->
            JacksonSerializer.deserialize(rs.getString("value"), type), key);

        if (results.isEmpty()) {
            return null;
        }

        String deleteSql = "DELETE FROM pgsql_list WHERE id = (SELECT id FROM pgsql_list WHERE key = ? ORDER BY id ASC LIMIT 1)";
        jdbcTemplate.update(deleteSql, key);

        return results.get(0);
    }

    @Override
    public <T> T rpop(String key, Class<T> type) {
        String selectSql = "SELECT value FROM pgsql_list WHERE key = ? ORDER BY id DESC LIMIT 1";
        List<T> results = jdbcTemplate.query(selectSql, (rs, rowNum) ->
            JacksonSerializer.deserialize(rs.getString("value"), type), key);

        if (results.isEmpty()) {
            return null;
        }

        String deleteSql = "DELETE FROM pgsql_list WHERE id = (SELECT id FROM pgsql_list WHERE key = ? ORDER BY id DESC LIMIT 1)";
        jdbcTemplate.update(deleteSql, key);

        return results.get(0);
    }

    @Override
    public <T> List<T> lrange(String key, long start, long end, Class<T> type) {
        String sql = "SELECT value FROM pgsql_list WHERE key = ? ORDER BY id ASC LIMIT ? OFFSET ?";
        long limit = end - start + 1;
        long offset = start;
        return jdbcTemplate.query(sql, (rs, rowNum) ->
            JacksonSerializer.deserialize(rs.getString("value"), type), key, limit, offset);
    }

    @Override
    public long llen(String key) {
        String sql = "SELECT COUNT(*) FROM pgsql_list WHERE key = ?";
        return jdbcTemplate.queryForObject(sql, Long.class, key);
    }
}
