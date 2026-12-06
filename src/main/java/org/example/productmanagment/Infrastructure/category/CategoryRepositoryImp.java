package org.example.productmanagment.Infrastructure.category;

import org.example.productmanagment.application.port.in.query.GetCategoryQuery;
import org.example.productmanagment.domain.entities.Category;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.example.productmanagment.application.port.out.CategoryRepository;

import java.util.List;
import java.util.Optional;


@Repository
public class CategoryRepositoryImp implements CategoryRepository {

    private final SpringDataCategoryRepository categoryDataManagement;

    public CategoryRepositoryImp(SpringDataCategoryRepository categoryDataManagement) {
        this.categoryDataManagement = categoryDataManagement;
    }

    public void save(Category category) {
        CategoryJpaEntity categoryData = this.toEntityData(category);
        this.categoryDataManagement.save(categoryData);
    }

    public Optional<Category> findById(String id) {
        return categoryDataManagement.findById(Long.valueOf(id))
                .map(e -> new Category(
                        e.getId(),
                        e.getName(),
                        e.getDescription(),
                        e.getCreatedAt(),
                        e.getUpdatedAt()
                ));
    }

    public List<Category> findAll() {
        return categoryDataManagement.findAll()
                .stream()
                .map(e -> new Category(
                        e.getId(),
                        e.getName(),
                        e.getDescription(),
                        e.getCreatedAt(),
                        e.getUpdatedAt()
                ))
                .toList();
    }


    public void deleteById(String id) {
        Long idConverted = Long.valueOf(id);
        categoryDataManagement.deleteById(idConverted);
    }

    public List<Category> fetchCategories(GetCategoryQuery query) {
        Specification<CategoryJpaEntity> spec = (root, q, cb) -> cb.conjunction();
        if (query.getId() != null) {
            Long id = Long.valueOf(query.getId());
            spec = spec.and((root, q, cb) -> cb.equal(root.get("id"), id));
        }

        if (query.getName() != null) {
            String name = query.getName();
            spec = spec.and((root, q, cb) -> cb.equal(root.get("name"), name));
        }

        int page = Math.max(query.getPage(), 0);
        int size = query.getSize() > 0 ? query.getSize() : 10;

        return categoryDataManagement
                .findAll(spec, PageRequest.of(page, size))
                .getContent()
                .stream()
                .map(e -> new Category(
                        e.getId(),
                        e.getName(),
                        e.getDescription(),
                        e.getCreatedAt(),
                        e.getUpdatedAt()
                ))
                .toList();
    }

    public void deleteAll() {
        categoryDataManagement.deleteAll();
    }

    private CategoryJpaEntity toEntityData(Category category) {
        return new CategoryJpaEntity(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }
}
