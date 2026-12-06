package org.example.productmanagment.endtoend;

import org.example.productmanagment.application.Endpoints;
import org.example.productmanagment.application.port.in.query.GetProductQuery;
import org.example.productmanagment.application.port.in.web.requests.product.CreateProductRequest;
import org.example.productmanagment.application.port.in.web.response.product.ProductDto;
import org.example.productmanagment.application.port.out.CategoryRepository;
import org.example.productmanagment.application.port.out.ProductRepository;
import org.example.productmanagment.application.port.out.messaging.InMemoryEventPublisher;
import org.example.productmanagment.domain.entities.Category;
import org.example.productmanagment.domain.entities.Product;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


@Import(TestMessagingConfig.class)
class ProductManagmentE2ETest extends AbstractIntegrationTest {

    @Autowired
    private InMemoryEventPublisher eventPublisher;

    private RestTemplate restTemplate;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;


    String url = baseUrl();

    @BeforeEach
    void setUp() {
        restTemplate = new RestTemplate();
        url = baseUrl() + Endpoints.PRODUCT;
        eventPublisher.clear();
    }


    @AfterEach
    void tearDown() {
        categoryRepository.deleteAll();
        productRepository.deleteAll();
    }

    @Test
    void shouldCreateAndGetProducts() {
        // ARRANGE
        saveCategory();

        CreateProductRequest request = new CreateProductRequest(
                "Laptop",
                "Gaming laptop",
                "1200",
                "10",
                "ELECTRONICS"
        );

        // ACT
        ResponseEntity<String> response = restTemplate.postForEntity(
                url, request, String.class
        );

        // ASSERT POST
        assertEquals(201, response.getStatusCode().value());

        GetProductQuery getProductQuery = new GetProductQuery(0, 0);

        // ASSERT DATABASE
        List<Product> products = productRepository.findProducts(getProductQuery);

        assertEquals(1, products.size());
        assertEquals("Laptop", products.get(0).getName());
        assertEquals("Gaming laptop", products.get(0).getDescription());
        assertEquals(0, new BigDecimal("1200").compareTo(products.get(0).getPrice()));
        assertEquals(10, products.get(0).getStockQuantity());
        assertEquals("ELECTRONICS", products.get(0).getCategory());

        assertEquals(1, eventPublisher.getPublished().size());
        assertEquals("PRODUCT_CREATED", eventPublisher.getPublished().get(0).eventType());
    }

    @Test
    void shouldReturnNotFoundWhenCategoryDoesNotExist() {
        CreateProductRequest request = new CreateProductRequest(
                "Laptop", "Gaming laptop", "1200", "10", "UNKNOWN");

        HttpClientErrorException exception = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.postForEntity(url, request, String.class));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertTrue(exception.getResponseBodyAsString().contains("CATEGORY_NOT_FOUND"));
    }

    @Test
    void shouldReturnBadRequestWhenPriceIsEmpty() {
        CreateProductRequest request = new CreateProductRequest(
                "Laptop", "Gaming laptop", "", "10", "UNKNOWN");

        HttpClientErrorException exception = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.postForEntity(url, request, String.class));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertTrue(exception.getResponseBodyAsString().contains("EMPTY_PRICE"));
    }

    @Test
    void shouldReturnBadRequestWhenPriceIsNegative() {
        CreateProductRequest request = new CreateProductRequest(
                "Laptop", "Gaming laptop", "-6199", "10", "UNKNOWN");

        HttpClientErrorException exception = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.postForEntity(url, request, String.class));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertTrue(exception.getResponseBodyAsString().contains("PRICE_NEGATIVE")
        );
    }

    @Test
    void shouldReturnFirstPage() {
        createProducts();

        ResponseEntity<ProductDto[]> response =
                restTemplate.getForEntity(url + "?page=0&size=2", ProductDto[].class);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(2, response.getBody().length);
    }

    @Test
    void shouldReturnLastPartialPage() {
        createProducts();

        ResponseEntity<ProductDto[]> response =
                restTemplate.getForEntity(url + "?page=1&size=2", ProductDto[].class);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().length);
    }

    @Test
    void shouldReturnEmptyWhenPageIsBeyondData() {
        createProducts();

        ResponseEntity<ProductDto[]> response =
                restTemplate.getForEntity(url + "?page=5&size=2", ProductDto[].class);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(0, response.getBody().length);
    }

    @Test
    void shouldUseDefaultPaginationWhenNoParams() {
        createProducts();

        ResponseEntity<ProductDto[]> response =
                restTemplate.getForEntity(url, ProductDto[].class);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(3, response.getBody().length);
    }

    @Test
    void shouldReturnEmptyWhenNoProducts() {
        ResponseEntity<ProductDto[]> response =
                restTemplate.getForEntity(url + "?page=0&size=10", ProductDto[].class);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(0, response.getBody().length);
    }

    private void saveCategory() {
        categoryRepository.save(new Category(
                null,
                "ELECTRONICS",
                "Tech products",
                LocalDateTime.now(),
                LocalDateTime.now()
        ));
    }

    private void createProducts() {
        saveCategory();

        String[] names = {"Laptop", "Phone", "Shirt"};

        for (String name : names) {
            restTemplate.postForEntity(
                    url,
                    new CreateProductRequest(name, "Description", "100", "10", "ELECTRONICS"),
                    String.class
            );
        }
    }
}