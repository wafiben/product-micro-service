package org.example.productmanagment.application.port.out;

import org.example.productmanagment.application.port.in.query.GetProductQuery;
import org.example.productmanagment.domain.entities.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    void save(Product product);

    Optional<Product> findById(String id);

    List<Product> findProducts(GetProductQuery getProductQuery);

    void deleteById(Long id);

    void deleteAll();
}