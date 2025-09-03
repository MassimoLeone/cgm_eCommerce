package de.cgm.ecommerce.api;

import de.cgm.ecommerce.api.dto.CustomerDto;
import de.cgm.ecommerce.domain.Customer;
import de.cgm.ecommerce.repo.CustomerRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {
    private final CustomerRepository repo;
    public CustomerController(CustomerRepository repo) { this.repo = repo; }

    @PostMapping
    public Customer create(@Valid @RequestBody CustomerDto dto) {
        Customer c = new Customer();
        c.setFullName(dto.fullName());
        c.setEmail(dto.email());
        c.setActive(dto.active());
        return repo.save(c);
    }

    @GetMapping("/{id}")
    public Customer get(@PathVariable UUID id) {
        return repo.findById(id).orElseThrow();
    }

    @GetMapping
    public List<Customer> list() {
        return repo.findAll();
    }

    @PutMapping("/{id}")
    public Customer update(@PathVariable UUID id, @Valid @RequestBody CustomerDto dto) {
        Customer c = repo.findById(id).orElseThrow();
        c.setFullName(dto.fullName());
        c.setEmail(dto.email());
        c.setActive(dto.active());
        return repo.save(c);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        repo.deleteById(id);
    }
}