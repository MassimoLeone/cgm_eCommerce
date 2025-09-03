package de.cgm.ecommerce.repo;

import de.cgm.ecommerce.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
  Optional<Product> findBySkuAndActiveTrue(String sku);
}