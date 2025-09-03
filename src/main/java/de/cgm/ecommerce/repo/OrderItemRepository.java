package de.cgm.ecommerce.repo;

import de.cgm.ecommerce.domain.OrderItem;
import de.cgm.ecommerce.repo.view.FbtSuggestionView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.UUID;

/**
 * FBT (tenant-scoped controlled at service layer
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    // GLOBAL (no tenant filter)
    // I join Product to fetch sku/name for readability in demo & evaluations of the assignment (and testing, of course).
    @Query("""
    select new de.cgm.ecommerce.repo.view.FbtSuggestionView(
      oi2.product.id, p2.sku, p2.name, count(oi2.id)
    )
    from OrderItem oi1
      join OrderItem oi2 on oi1.order.id = oi2.order.id and oi2.product.id <> oi1.product.id
      join Product p2 on p2.id = oi2.product.id
    where oi1.product.id = :productId
    group by oi2.product.id, p2.sku, p2.name
    order by count(oi2.id) desc, oi2.product.id
  """)
    List<FbtSuggestionView> findFbtGlobal(UUID productId);


    // TENANT-SCOPED (placeholder;TODO)
    @Query("""
    select new de.cgm.ecommerce.repo.view.FbtSuggestionView(
      oi2.product.id, p2.sku, p2.name, count(oi2.id)
    )
    from OrderItem oi1
      join OrderItem oi2 on oi1.order.id = oi2.order.id and oi2.product.id <> oi1.product.id
      join Product p2 on p2.id = oi2.product.id
    where oi1.product.id = :productId
    group by oi2.product.id, p2.sku, p2.name
    order by count(oi2.id) desc, oi2.product.id
  """)
    List<FbtSuggestionView> findFbtForTenant(UUID productId /*, UUID tenantId */); // TODO add tenandID

}