package com.example.crud;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository repository;

    public CustomerController(CustomerRepository repository) {
        this.repository = repository;
    }

    // GET /api/customers or /api/customers?name=John
    @GetMapping
    public List<Customer> getAll(@RequestParam(required = false) String name) {
        if (StringUtils.hasText(name)) {
            String value = name.trim();
            return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(value, value);
        }
        return repository.findAll();
    }

    // GET /api/customers/statistics
    // number of customers is counted in the database every time, not hardcoded
    @GetMapping("/statistics")
    public Map<String, Object> getStatistics() {
        Map<String, Object> statistics = new LinkedHashMap<>();
        statistics.put("totalCustomers", repository.count());
        statistics.put("contributorStudentId", "79836");
        return statistics;
    }

    @GetMapping("/{id}")
    public Customer getById(@PathVariable Long id) {
        return findOrThrow(id);
    }

    @PostMapping
    public ResponseEntity<Customer> create(@Valid @RequestBody CustomerRequest request) {
        Customer saved = repository.save(new Customer(request.firstName(), request.lastName(), request.email()));
        return ResponseEntity.created(URI.create("/api/customers/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    public Customer update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        Customer customer = findOrThrow(id);
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setEmail(request.email());
        return repository.save(customer);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Customer customer = findOrThrow(id);
        repository.delete(customer);
        return ResponseEntity.noContent().build();
    }

    private Customer findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }
}
