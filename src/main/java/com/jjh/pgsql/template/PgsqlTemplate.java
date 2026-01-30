package com.jjh.pgsql.template;

import com.jjh.pgsql.operations.HashOperations;
import com.jjh.pgsql.operations.HashOperationsImpl;
import com.jjh.pgsql.operations.ListOperations;
import com.jjh.pgsql.operations.ListOperationsImpl;
import com.jjh.pgsql.operations.ValueOperations;
import com.jjh.pgsql.operations.ValueOperationsImpl;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class PgsqlTemplate {

    private final ValueOperations valueOps;
    private final HashOperations hashOps;
    private final ListOperations listOps;

    public PgsqlTemplate(JdbcTemplate jdbcTemplate) {
        this.valueOps = new ValueOperationsImpl(jdbcTemplate);
        this.hashOps = new HashOperationsImpl(jdbcTemplate);
        this.listOps = new ListOperationsImpl(jdbcTemplate);
    }

    public ValueOperations opsForValue() {
        return valueOps;
    }

    public HashOperations opsForHash() {
        return hashOps;
    }

    public ListOperations opsForList() {
        return listOps;
    }
}
