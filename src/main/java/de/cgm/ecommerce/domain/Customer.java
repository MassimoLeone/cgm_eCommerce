package de.cgm.ecommerce.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="customers")
@Getter @Setter
public class Customer
{
  @Id @UuidGenerator
  private UUID id;

  @Column(nullable=false)
  private String fullName;

  @Column(nullable=false)
  private String email;

  @Column(nullable=false)
  private boolean active = true;

  @Column(nullable=false)
  private Instant createdAt = Instant.now();

  @Column(nullable=false)
  private Instant updatedAt = Instant.now();

  @PreUpdate
  void preUpdate() { this.updatedAt = Instant.now(); }
}
