package com.relatosdepapel.catalogue.service.interfaces;

import com.relatosdepapel.catalogue.dto.request.CreateBookRequest;
import com.relatosdepapel.catalogue.dto.request.UpdateBookRequest;
import com.relatosdepapel.catalogue.dto.response.BookResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface BookService {
    BookResponse create(CreateBookRequest request);
    BookResponse findById(Long id);
    List<BookResponse> findAll(String author, String category, BigDecimal minRating);
    BookResponse update(Long id, UpdateBookRequest request);
    BookResponse patch(Long id, Map<String, Object> patch);
    void delete(Long id);
    BookResponse updateStock(Long id, Integer quantity);
}
