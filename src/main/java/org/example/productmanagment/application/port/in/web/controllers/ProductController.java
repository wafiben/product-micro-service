package org.example.productmanagment.application.port.in.web.controllers;

import org.example.productmanagment.application.Endpoints;
import org.example.productmanagment.application.port.in.command.CreateProductCommand;
import org.example.productmanagment.application.port.in.interafces.ProductManagement;
import org.example.productmanagment.application.port.in.query.GetCategoryQuery;
import org.example.productmanagment.application.port.in.query.GetProductQuery;
import org.example.productmanagment.application.port.in.web.requests.product.CreateProductRequest;
import org.example.productmanagment.application.port.in.web.response.category.CategoryDto;
import org.example.productmanagment.application.port.in.web.response.product.ProductDto;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(Endpoints.PRODUCT)
public class ProductController {

    private final ProductManagement productManagement;

    public ProductController(ProductManagement productManagement) {
        this.productManagement = productManagement;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestBody CreateProductRequest request) {

        var command = new CreateProductCommand(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getStockQuantity(),
                request.getCategoryName()
        );
        //lunch event here
        this.productManagement.createProduct(command);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ProductDto> getAllProducts(@PageableDefault(page = 0, size = 10) Pageable pageable) {
        GetProductQuery getProductQuery = new GetProductQuery(
                pageable.getPageNumber(),
                pageable.getPageSize()
        );

        return this.productManagement.getProducts(getProductQuery)
                .stream().map(
                        product -> new ProductDto(
                                product.getId().toString(),
                                product.getName(),
                                product.getPrice().toString(),
                                product.getCategory()
                        )).toList();
    }
}
