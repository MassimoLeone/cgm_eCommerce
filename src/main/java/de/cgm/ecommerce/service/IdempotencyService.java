package de.cgm.ecommerce.service;

public interface IdempotencyService
{
    record Stored(Integer status, String body) {}

    String hashBody(Object body);

    Stored find(String key);

    void store(String key, String reqHash, int status, Object body);

    boolean collision(String key, String reqHash);

}
