package de.cgm.ecommerce.api;

import de.cgm.ecommerce.api.dto.ProductDto;
import de.cgm.ecommerce.domain.Product;
import de.cgm.ecommerce.repo.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController
{
    private final ProductRepository repo;

    public ProductController(ProductRepository repo) { this.repo = repo; }

    @PostMapping
    public Product create(@Valid @RequestBody ProductDto dto)
    {
        Product p = new Product();
        p.setSku(dto.sku());
        p.setName(dto.name());
        p.setPrice(dto.price());
        p.setCurrency(dto.currency());
        p.setStock(dto.stock());
        p.setActive(dto.active());
        return repo.save(p);
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable UUID id)
    {
        return repo.findById(id).orElseThrow();
    }

    @GetMapping
    public List<Product> list()
    {
        return repo.findAll();
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable UUID id, @Valid @RequestBody ProductDto dto)
    {
        Product p = repo.findById(id).orElseThrow();
        p.setSku(dto.sku());
        p.setName(dto.name());
        p.setPrice(dto.price());
        p.setCurrency(dto.currency());
        p.setStock(dto.stock());
        p.setActive(dto.active());
        return repo.save(p);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id)
    {
        repo.deleteById(id);
    }
}