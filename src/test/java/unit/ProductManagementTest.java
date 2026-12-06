package unit;

import org.example.productmanagment.Infrastructure.product.InMemoryProductRepository;
import org.example.productmanagment.application.port.in.command.CreateProductCommand;
import org.example.productmanagment.application.port.in.query.GetProductQuery;
import org.example.productmanagment.application.service.ProductManagementService;
import org.example.productmanagment.application.service.validators.ProductValidator;
import org.example.productmanagment.domain.entities.Category;
import org.example.productmanagment.domain.entities.Product;
import org.example.productmanagment.domain.errors.EmptyPriceError;
import org.example.productmanagment.domain.errors.NegativePriceError;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class ProductManagementTest {

    private InMemoryProductRepository productRepository;

    private ProductManagementService productService;

    private ProductValidator validator;

    @BeforeEach
    void setUp() {
        validator = new ProductValidator();
        productRepository = new InMemoryProductRepository();
        productService = new ProductManagementService(productRepository, validator);
    }

    @AfterEach
    void TearDown() {
        productRepository.DeleteAll();
    }

    @Test
    void shouldSaveAndFindProduct() {
        saveProducts();

        var products = productService.getProducts(new GetProductQuery(0, 0));

        assertEquals(3, products.size());

        Product saved = products.get(0);
        assertEquals("Laptop", saved.getName());
        assertEquals(0, new BigDecimal("100").compareTo(saved.getPrice()));
        assertEquals(10, saved.getStockQuantity());
    }

    @Test
    void shouldThrowAnErrorWhenEmptyPrice() {
        saveCategory();

        CreateProductCommand command = new CreateProductCommand(
                "Laptop",
                "Gaming laptop",
                "",
                "10",
                "ELECTRONICS"
        );

        assertThrows(EmptyPriceError.class, () -> productService.createProduct(command));
    }

    @Test
    void shouldThrowAnErrorWhenEmptyPriceIsNegative() {
        saveCategory();

        CreateProductCommand command = new CreateProductCommand(
                "Laptop",
                "Gaming laptop",
                "-1200",
                "10",
                "ELECTRONICS"
        );

        assertThrows(NegativePriceError.class, () -> productService.createProduct(command));
    }

    @Test
    void shouldReturnFirstPage() {
        saveProducts();

        var products = productService.getProducts(new GetProductQuery(0, 10));

        assertEquals(3, products.size());
    }

    @Test
    void shouldReturnEmptyWhenDoesNotMatchPage() {
        saveProducts();

        var products = productService.getProducts(new GetProductQuery(1, 10));

        assertEquals(0, products.size());
    }

    @Test
    void shouldUseDefaultSizeWhenSizeIsZero() {
        saveProducts();

        var products = productService.getProducts(new GetProductQuery(0, 0));

        assertEquals(3, products.size());
    }

    @Test
    void shouldReturnOnlyFirstItemsWhenSizeIsSmaller() {
        saveProducts();

        var products = productService.getProducts(new GetProductQuery(0, 2));

        assertEquals(2, products.size());
        assertEquals("Laptop", products.get(0).getName());
        assertEquals("Phone", products.get(1).getName());
    }

    @Test
    void shouldReturnLastPartialPage() {
        saveProducts();

        var products = productService.getProducts(new GetProductQuery(1, 2));

        assertEquals(1, products.size());
        assertEquals("Shirt", products.get(0).getName());
    }

    @Test
    void shouldReturnEmptyWhenRepositoryIsEmpty() {
        var products = productService.getProducts(new GetProductQuery(0, 10));

        assertEquals(0, products.size());
    }

    private void saveCategory() {
        productRepository.addCategory(new Category(
                1L,
                "ELECTRONICS",
                "Tech products",
                LocalDateTime.now(),
                LocalDateTime.now()
        ));
    }

    private void saveProducts() {
        saveCategory();

        String[] names = {"Laptop", "Phone", "Shirt"};

        for (String name : names) {
            productService.createProduct(new CreateProductCommand(
                    name,
                    "Description",
                    "100",
                    "10",
                    "ELECTRONICS"
            ));
        }
    }
}