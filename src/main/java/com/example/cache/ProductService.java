package com.example.cache;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    // In-memory "database" with 3 ready-made products
    private final Map<Long, Product> db = new ConcurrentHashMap<>();

    public ProductService() {
        db.put(1L, new Product(1, "Laptop", 25000.0));
        db.put(2L, new Product(2, "Phone", 12000.0));
        db.put(3L, new Product(3, "Headphones", 1500.0));
    }

    /** Simulates a slow database access: 2 seconds + log line. */
    private void dbAccess() {
        System.out.println("DB hit");
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Cacheable(value = "products", key = "#id")
    public Product get(long id) {
        dbAccess();
        Product p = db.get(id);
        if (p == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " not found");
        }
        return p;
    }

    // @CachePut: always runs the method, then stores the result -> next GET is served from cache
    @CachePut(value = "products", key = "#id")
    public Product update(long id, Product updated) {
        dbAccess();
        if (!db.containsKey(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " not found");
        }
        Product p = new Product(id, updated.getName(), updated.getPrice());
        db.put(id, p);
        return p;
    }

    // @CacheEvict: removes the entry so no stale data remains
    @CacheEvict(value = "products", key = "#id")
    public void delete(long id) {
        dbAccess();
        if (db.remove(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " not found");
        }
    }
}
