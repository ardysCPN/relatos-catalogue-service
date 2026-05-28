package com.relatosdepapel.catalogue.specification;

import com.relatosdepapel.catalogue.entity.Book;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class BookSpecification {

    /**
     * Filtra por autor de manera parcial (case-insensitive).
     */
    public static Specification<Book> hasAuthor(String author) {
        return (root, query, cb) -> {
            if (author == null || author.trim().isEmpty()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get("author")), "%" + author.toLowerCase() + "%");
        };
    }

    /**
     * Filtra por categoría exacta (case-insensitive).
     */
    public static Specification<Book> hasCategory(String category) {
        return (root, query, cb) -> {
            if (category == null || category.trim().isEmpty()) {
                return cb.conjunction();
            }
            return cb.equal(cb.lower(root.get("category")), category.toLowerCase().trim());
        };
    }

    /**
     * Filtra por valoración mínima (rating mayor o igual a).
     */
    public static Specification<Book> hasMinRating(BigDecimal minRating) {
        return (root, query, cb) -> {
            if (minRating == null) {
                return cb.conjunction();
            }
            return cb.greaterThanOrEqualTo(root.get("rating"), minRating);
        };
    }

    /**
     * Filtra por libros visibles.
     */
    public static Specification<Book> isVisible(Boolean visible) {
        return (root, query, cb) -> {
            if (visible == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get("visible"), visible);
        };
    }

    /**
     * Filtra por estado de borrado lógico (normalmente queremos deleted = false).
     */
    public static Specification<Book> isNotDeleted() {
        return (root, query, cb) -> cb.equal(root.get("deleted"), false);
    }
}
