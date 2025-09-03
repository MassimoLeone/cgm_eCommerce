package de.cgm.ecommerce.service;

public class BusinessExceptions {
    public static class NotFound extends RuntimeException {
        public NotFound(String msg) { super(msg); }
    }
    public static class InsufficientStock extends RuntimeException {
        public InsufficientStock(String msg) { super(msg); }
    }
    public static class IdempotencyConflict extends RuntimeException {
        public IdempotencyConflict(String msg) { super(msg); }
    }
}
