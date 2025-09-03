package de.cgm.ecommerce.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="products")
@Getter @Setter
public class Product {
    @Id
    @UuidGenerator
    private UUID id;

    @Column(unique = true, nullable=false)
    private String sku;

    @Column(nullable=false)
    private String name;

    @Column(nullable=false, precision=19, scale=4)
    private BigDecimal price;

    @Column(nullable=false, length=3)
    private String currency = "EUR";

    @Column(nullable=false)
    private int stock;

    @Column(nullable=false)
    private boolean active = true;

    @Version
    private int version;

    @Column(nullable=false)
    private Instant createdAt = Instant.now();

    @Column(nullable=false)
    private Instant updatedAt = Instant.now();

    @PreUpdate
    void preUpdate() { this.updatedAt = Instant.now(); }
}
