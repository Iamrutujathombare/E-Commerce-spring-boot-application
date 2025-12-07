package com.example.minimal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@SpringBootApplication
@RestController
@RequestMapping("/api/products")
public class MinimalEcomApplication {

    private final Map<Long, Product> store = Collections.synchronizedMap(new LinkedHashMap<>());
    private final AtomicLong idGen = new AtomicLong(1);

    public static void main(String[] args) {
        SpringApplication.run(MinimalEcomApplication.class, args);
    }

    // seed a couple of products at startup
    public MinimalEcomApplication() {
        save(new Product(null, "T-Shirt", "Comfort cotton tee", 299.0, 100));
        save(new Product(null, "Water Bottle", "1L steel", 499.0, 50));
    }

    // list
    @GetMapping
    public Collection<Product> list() {
        return store.values();
    }

    // get
    @GetMapping("/{id}")
    public Product get(@PathVariable Long id) {
        Product p = store.get(id);
        if (p == null) throw new ResourceNotFound(id);
        return p;
    }

    // create
    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product p) {
        Product saved = save(new Product(null, p.name, p.description, p.price, p.stock));
        return ResponseEntity.created(URI.create("/api/products/" + saved.id)).body(saved);
    }

    // simple put/update
    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product p) {
        if (!store.containsKey(id)) throw new ResourceNotFound(id);
        Product existing = store.get(id);
        existing.name = p.name != null ? p.name : existing.name;
        existing.description = p.description != null ? p.description : existing.description;
        existing.price = p.price != null ? p.price : existing.price;
        existing.stock = p.stock != null ? p.stock : existing.stock;
        return existing;
    }

    // delete
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        if (store.remove(id) == null) throw new ResourceNotFound(id);
    }

    private Product save(Product p) {
        long id = idGen.getAndIncrement();
        p.id = id;
        store.put(id, p);
        return p;
    }

    // product DTO (public fields to keep it short)
    public static class Product {
        public Long id;
        public String name;
        public String description;
        public Double price;
        public Integer stock;

        public Product() {}
        public Product(Long id, String name, String description, Double price, Integer stock) {
            this.id = id; this.name = name; this.description = description;
            this.price = price; this.stock = stock;
        }
    }

    @ResponseStatus(code = org.springframework.http.HttpStatus.NOT_FOUND)
    static class ResourceNotFound extends RuntimeException {
        ResourceNotFound(Long id) { super("Resource not found: " + id); }
    }
}
