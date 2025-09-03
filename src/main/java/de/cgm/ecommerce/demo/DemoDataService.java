package de.cgm.ecommerce.demo;

import de.cgm.ecommerce.domain.*;
import de.cgm.ecommerce.repo.*;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * DemoDataService
 *
 * Intentional design:
 *  - We seed via repositories (NOT via OrderService) to keep the seed:
 *      1) DETERMINISTIC: exact totals/stock per row, stable across refactors.
 *      2) ISOLATED: not coupled to current/future business policies (idempotency, events).
 *  - We DO still enforce core invariants manually in this seed (eg., stock decrement, total calc).
 *  - Acceptance tests should go through services; this seeder is for demo/evaluation UX and fast spin-up.
 *
 */
@Service
@Profile("demo")
public class DemoDataService {

    private final ProductRepository products;
    private final CustomerRepository customers;
    private final OrderRepository orders;
    private final JdbcTemplate jdbc;

    public DemoDataService(ProductRepository products, CustomerRepository customers,
                           OrderRepository orders, JdbcTemplate jdbc) {
        this.products = products; this.customers = customers; this.orders = orders; this.jdbc = jdbc;
    }

    /** Seed only if DB is empty, so repeated boots don't duplicate rows. */
    @Transactional
    public void seedIfEmpty() {
        if (products.count() > 0 || customers.count() > 0 || orders.count() > 0) return;
        seed();
    }

    /** Seed a fixed, deterministic dataset (CGM-products) for demo */
    @Transactional
    public void seed() {

        final Product kocobox     = p("CGM-KOCOBOX-MED+", "KoCoBox MED+ TI Connector", eur("1299.00"), 50);
        final Product clininet    = p("CGM-CLININET-CORE", "CGM CLININET HIS Core",    eur("39999.00"), 10);
        final Product clininetOR  = p("CGM-CLININET-OR",   "CGM CLININET OR Module",   eur("14999.00"), 10);
        final Product clickdoc    = p("CGM-CLICKDOC",      "CLICKDOC Video Consults",  eur("1999.00"),  100);
        final Product m1pro       = p("CGM-M1-PRO",        "CGM M1 PRO Practice IS",   eur("7999.00"),  20);

        products.saveAll(List.of(kocobox, clininet, clininetOR, clickdoc, m1pro));

        final Customer customer = new Customer();
        customer.setFullName("Bundeswehr Central Hospital in Koblenz");
        customer.setEmail("it@bwkrankenhaus.de");
        customers.save(customer);

        // Orders (crafted to produce meaningful FBT)
        order(customer, List.of(item(kocobox, 1),    item(clininet, 1)));          // KoCoBox + CLININET
        order(customer, List.of(item(clininet, 1),   item(clininetOR, 1)));        // CLININET + OR
        order(customer, List.of(item(kocobox, 1),    item(clickdoc, 5)));          // KoCoBox + CLICKDOC
        order(customer, List.of(item(clininet, 1),   item(clickdoc, 3)));          // CLININET + CLICKDOC
        order(customer, List.of(item(m1pro, 1),      item(clickdoc, 2)));          // M1 PRO + CLICKDOC
        order(customer, List.of(item(clininet, 1),   item(clininetOR, 1), item(clickdoc, 2))); // CLININET + OR + CLICKDOC
    }

    /**
     * Delete all data
     */
    @Transactional
    public void reset() {
        // Fast TRUNCATE via JDBC (orders first because of FK cascade)
        jdbc.execute("TRUNCATE TABLE order_items RESTART IDENTITY CASCADE");
        jdbc.execute("TRUNCATE TABLE orders RESTART IDENTITY CASCADE");
        jdbc.execute("TRUNCATE TABLE customers RESTART IDENTITY CASCADE");
        jdbc.execute("TRUNCATE TABLE products RESTART IDENTITY CASCADE");
        jdbc.execute("TRUNCATE TABLE idempotency_keys RESTART IDENTITY CASCADE");
    }

    // helping setters below
    //
    private Product p(String sku, String name, BigDecimal price, int stock) {
        Product p = new Product();
        p.setSku(sku);
        p.setName(name);
        p.setPrice(price);
        p.setCurrency("EUR");
        p.setStock(stock);
        p.setActive(true);
        return p;
    }
    private BigDecimal eur(String v) { return new BigDecimal(v); }

    private OrderItem item(Product p, int qty) {
        OrderItem oi = new OrderItem();
        oi.setProduct(p);
        oi.setQuantity(qty);
        oi.setUnitPrice(p.getPrice());
        oi.setCurrency(p.getCurrency());
        return oi;
    }
    private void order(Customer c, List<OrderItem> items) {
        Order o = new Order();
        o.setCustomer(c);
        o.setCurrency("EUR");

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem oi : items) {
            oi.setOrder(o);
            total = total.add(oi.getUnitPrice().multiply(BigDecimal.valueOf(oi.getQuantity())));
            o.getItems().add(oi);

            // Maintain core invariant: decrement stock just like service does
            Product prod = oi.getProduct();
            prod.setStock(prod.getStock() - oi.getQuantity());
            products.save(prod);
        }
        o.setTotalAmount(total);
        orders.save(o);
    }

}
