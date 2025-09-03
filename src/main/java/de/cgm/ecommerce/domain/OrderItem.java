package de.cgm.ecommerce.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.util.UUID;

@Entity @Table(name="order_items")
@Getter @Setter
public class OrderItem {
    @Id @UuidGenerator
    private UUID id;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="order_id")
    private Order order;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="product_id")
    private Product product;

    @Column(nullable=false)
    private int quantity;

    @Column(nullable=false, precision=19, scale=4)
    private BigDecimal unitPrice;

    @Column(nullable=false, length=3)
    private String currency = "EUR";
}