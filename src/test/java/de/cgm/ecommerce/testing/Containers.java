package de.cgm.ecommerce.testing;

import org.testcontainers.containers.PostgreSQLContainer;

public final class Containers {
    public static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:15-alpine")
                    .withDatabaseName("ecommerce")
                    .withUsername("ecommerce")
                    .withPassword("ecommerce");

    static {
        POSTGRES.start(); // start once for the whole test JVM
    }

    private Containers() {}
}