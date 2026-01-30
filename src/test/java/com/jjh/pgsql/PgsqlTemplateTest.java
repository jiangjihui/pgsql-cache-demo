package com.jjh.pgsql;

import com.jjh.pgsql.operations.HashOperations;
import com.jjh.pgsql.operations.ListOperations;
import com.jjh.pgsql.operations.ValueOperations;
import com.jjh.pgsql.template.PgsqlTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:postgresql://localhost:5432/public",
    "spring.datasource.username=root",
    "spring.datasource.password=123456",
    "spring.datasource.hikari.schema=db_test"
})
public class PgsqlTemplateTest {

    @Autowired
    private PgsqlTemplate pgsqlTemplate;

    private ValueOperations valueOps;
    private HashOperations hashOps;
    private ListOperations listOps;

    @BeforeEach
    void setUp() {
        valueOps = pgsqlTemplate.opsForValue();
        hashOps = pgsqlTemplate.opsForHash();
        listOps = pgsqlTemplate.opsForList();
    }

    // ========== ValueOperations Tests ==========

    @Test
    void testSetAndGet() {
        valueOps.set("test:key1", "Hello");
        String result = valueOps.get("test:key1", String.class);
        assertEquals("Hello", result);
    }

    @Test
    void testSetWithExpiration() throws InterruptedException {
        valueOps.set("test:key2", "World", 2, java.util.concurrent.TimeUnit.SECONDS);
        String result = valueOps.get("test:key2", String.class);
        assertEquals("World", result);

        Thread.sleep(3000);
        assertFalse(valueOps.exists("test:key2"));
    }

    @Test
    void testExists() {
        valueOps.set("test:key3", "Exists");
        assertTrue(valueOps.exists("test:key3"));
        valueOps.delete("test:key3");
        assertFalse(valueOps.exists("test:key3"));
    }

    @Test
    void testDelete() {
        valueOps.set("test:key4", "ToDelete");
        assertTrue(valueOps.delete("test:key4"));
        assertFalse(valueOps.exists("test:key4"));
    }

    @Test
    void testExpire() {
        valueOps.set("test:key5", "Expire");
        boolean result = valueOps.expire("test:key5", 5, java.util.concurrent.TimeUnit.SECONDS);
        assertTrue(result);

        long ttl = valueOps.ttl("test:key5");
        assertTrue(ttl > 0 && ttl <= 5);
    }

    @Test
    void testTtl() {
        valueOps.set("test:key6", "TTL");
        long ttl = valueOps.ttl("test:key6");
        assertEquals(-1, ttl); // No expiration set

        valueOps.set("test:key7", "TTL", 10, java.util.concurrent.TimeUnit.SECONDS);
        long ttlWithExpire = valueOps.ttl("test:key7");
        assertTrue(ttlWithExpire > 0 && ttlWithExpire <= 10);
    }

    // ========== HashOperations Tests ==========

    @Test
    void testHsetAndHget() {
        hashOps.hset("test:hash1", "field1", "value1");
        String result = hashOps.hget("test:hash1", "field1", String.class);
        assertEquals("value1", result);
    }

    @Test
    void testHdel() {
        hashOps.hset("test:hash2", "field2", "value2");
        assertTrue(hashOps.hexists("test:hash2", "field2"));
        hashOps.hdel("test:hash2", "field2");
        assertFalse(hashOps.hexists("test:hash2", "field2"));
    }

    @Test
    void testHgetall() {
        hashOps.hset("test:hash3", "f1", "v1");
        hashOps.hset("test:hash3", "f2", "v2");
        hashOps.hset("test:hash3", "f3", "v3");

        List<String> all = hashOps.hgetall("test:hash3", String.class);
        assertEquals(3, all.size());
    }

    @Test
    void testHlen() {
        hashOps.hset("test:hash4", "f1", "v1");
        hashOps.hset("test:hash4", "f2", "v2");
        long len = hashOps.hlen("test:hash4");
        assertEquals(2, len);
    }

    // ========== ListOperations Tests ==========

    @Test
    void testLpushAndLpop() {
        long size = listOps.lpush("test:list1", "a", "b", "c");
        assertEquals(3, size);

        String first = listOps.lpop("test:list1", String.class);
        assertEquals("c", first); // LIFO - c was pushed last
    }

    @Test
    void testRpushAndRpop() {
        long size = listOps.rpush("test:list2", "x", "y", "z");
        assertEquals(3, size);

        String last = listOps.rpop("test:list2", String.class);
        assertEquals("z", last);
    }

    @Test
    void testLrange() {
        listOps.rpush("test:list3", "1", "2", "3", "4", "5");

        List<String> range = listOps.lrange("test:list3", 0, 2, String.class);
        assertEquals(3, range.size());
        assertEquals("1", range.get(0));
        assertEquals("2", range.get(1));
        assertEquals("3", range.get(2));
    }

    @Test
    void testLlen() {
        listOps.rpush("test:list4", "a", "b");
        long len = listOps.llen("test:list4");
        assertEquals(2, len);
    }

    // ========== Complex Type Test ==========

    @Test
    void testComplexObject() {
        User user = new User("John", 25);
        valueOps.set("test:user", user);

        User retrieved = valueOps.get("test:user", User.class);
        assertEquals(user.getName(), retrieved.getName());
        assertEquals(user.getAge(), retrieved.getAge());
    }

    static class User {
        private String name;
        private int age;

        public User() {}

        public User(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }
}
