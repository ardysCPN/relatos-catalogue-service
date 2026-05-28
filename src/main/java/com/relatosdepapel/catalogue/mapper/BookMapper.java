package com.relatosdepapel.catalogue.mapper;

import com.relatosdepapel.catalogue.dto.request.CreateBookRequest;
import com.relatosdepapel.catalogue.dto.request.UpdateBookRequest;
import com.relatosdepapel.catalogue.dto.response.BookResponse;
import com.relatosdepapel.catalogue.entity.Book;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public Book toEntity(CreateBookRequest request) {
        if (request == null) {
            return null;
        }
        return Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .category(request.getCategory())
                .publicationDate(request.getPublicationDate())
                .rating(request.getRating())
                .stock(request.getStock() != null ? request.getStock() : 0)
                .visible(true)
                .deleted(false)
                .build();
    }

    public BookResponse toResponse(Book entity) {
        if (entity == null) {
            return null;
        }
        return BookResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .author(entity.getAuthor())
                .isbn(entity.getIsbn())
                .category(entity.getCategory())
                .publicationDate(entity.getPublicationDate())
                .rating(entity.getRating())
                .visible(entity.getVisible())
                .stock(entity.getStock())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public void updateEntityFromPut(UpdateBookRequest request, Book entity) {
        if (request == null || entity == null) {
            return;
        }
        entity.setTitle(request.getTitle());
        entity.setAuthor(request.getAuthor());
        entity.setIsbn(request.getIsbn());
        entity.setCategory(request.getCategory());
        entity.setPublicationDate(request.getPublicationDate());
        entity.setRating(request.getRating());
        entity.setStock(request.getStock());
        if (request.getVisible() != null) {
            entity.setVisible(request.getVisible());
        }
    }
}
