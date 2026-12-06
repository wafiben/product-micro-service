package org.example.productmanagment.Infrastructure.product;

import org.example.productmanagment.application.port.in.command.CreateProductCommand;
import org.example.productmanagment.application.port.in.query.GetProductQuery;
import org.example.productmanagment.application.port.out.ProductRepository;
import org.example.productmanagment.domain.entities.Category;
import org.example.productmanagment.domain.entities.Product;
import org.example.productmanagment.domain.errors.CategoryNotFoundError;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryProductRepository implements ProductRepository {

    private List<Product> products = new ArrayList<>();

    private final List<Category> categories = new ArrayList<>();

    public void save(Product product) {
        this.products.add(product);
    }

    @Override
    public Optional<Product> findById(String id) {
        return Optional.empty();
    }

    @Override
    public List<Product> findProducts(GetProductQuery getProductQuery) {
        List<Product> filtered = products.stream()
                .toList();

        int size = getProductQuery.getSize() > 0 ? getProductQuery.getSize() : 10;
        int from = Math.max(getProductQuery.getPage(), 0) * size;

        if (from >= filtered.size()) {
            return List.of();
        }

        int to = Math.min(from + size, filtered.size());
        return filtered.subList(from, to);
    }

    @Override
    public void deleteById(Long id) {

    }

    @Override
    public void deleteAll() {


    }

    public void DeleteAll() {
        this.products.clear();
    }

    public void createProduct(CreateProductCommand command) {

        BigDecimal price = new BigDecimal(command.getPrice());

        int stock = Integer.parseInt(command.getStockQuantity());

        var category = categories.stream()
                .filter(cat -> cat.getName().equals(command.getCategoryName()))
                .findFirst()
                .orElseThrow(() -> {
                    return new CategoryNotFoundError();
                });

        Product product = new Product(
                command.getName(),
                command.getDescription(),
                price,
                stock,
                command.getCategoryName()
        );
        this.save(product);
    }

    public void addCategory(Category category) {
        categories.add(category);
    }
}
