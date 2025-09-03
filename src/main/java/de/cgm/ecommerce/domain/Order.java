package de.cgm.ecommerce.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity @Table(name="orders")
@Getter @Setter
public class Order {
    @Id @UuidGenerator
    private UUID id;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="customer_id")
    private Customer customer;

    @Column(nullable=false, precision=19, scale=4)
    private BigDecimal totalAmount;

    @Column(nullable=false, length=3)
    private String currency = "EUR";

    @Column(nullable=false)
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy="order", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<OrderItem> items = new ArrayList<>();
}