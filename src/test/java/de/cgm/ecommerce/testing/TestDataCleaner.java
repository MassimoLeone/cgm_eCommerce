package de.cgm.ecommerce.testing;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class TestDataCleaner
{

    private final JdbcTemplate jdbc;

    public TestDataCleaner(JdbcTemplate jdbc)
    {
        this.jdbc = jdbc;
    }

    public void clean()
    {
        truncateIfExists("order_items");
        truncateIfExists("orders");
        truncateIfExists("customers");
        truncateIfExists("products");
        truncateIfExists("idempotency_keys");
    }

    private void truncateIfExists(String table)
    {
        Boolean exists = jdbc.queryForObject("select to_regclass(? ) is not null", Boolean.class, "public." + table);
        if (Boolean.TRUE.equals(exists))
        {
            jdbc.execute("TRUNCATE TABLE " + table + " RESTART IDENTITY CASCADE");
        }
    }
}