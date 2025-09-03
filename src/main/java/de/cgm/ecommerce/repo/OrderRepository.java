package de.cgm.ecommerce.repo;

import de.cgm.ecommerce.api.dto.OrderSummaryDto;
import de.cgm.ecommerce.domain.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    // Load customer and items -> product at once for mapping to DTO
    @EntityGraph(attributePaths = {"customer", "items", "items.product"})
    Optional<Order> findWithDetailsById(UUID id);

    @Query("""
    select new de.cgm.ecommerce.api.dto.OrderSummaryDto(
      o.id, c.fullName, o.totalAmount, o.currency, o.createdAt
    )
    from Order o join o.customer c
    order by o.createdAt desc
  """)
    List<OrderSummaryDto> findSummariesOrderByCreatedDesc();

    @Query("select o.id from Order o order by o.createdAt desc")
    List<UUID> findAllIdsOrderByCreatedDesc();

}