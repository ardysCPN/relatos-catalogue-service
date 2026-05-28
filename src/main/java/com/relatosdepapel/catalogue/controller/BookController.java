package com.relatosdepapel.catalogue.controller;

import com.relatosdepapel.catalogue.dto.request.CreateBookRequest;
import com.relatosdepapel.catalogue.dto.request.UpdateBookRequest;
import com.relatosdepapel.catalogue.dto.response.ApiResponse;
import com.relatosdepapel.catalogue.dto.response.BookResponse;
import com.relatosdepapel.catalogue.service.interfaces.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @PostMapping
    public ResponseEntity<ApiResponse<BookResponse>> create(@Valid @RequestBody CreateBookRequest request) {
        BookResponse book = bookService.create(request);
        ApiResponse<BookResponse> response = ApiResponse.<BookResponse>builder()
                .success(true)
                .message("Libro creado correctamente")
                .data(book)
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookResponse>> findById(@PathVariable Long id) {
        BookResponse book = bookService.findById(id);
        ApiResponse<BookResponse> response = ApiResponse.<BookResponse>builder()
                .success(true)
                .message("Libro recuperado correctamente")
                .data(book)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookResponse>>> findAll(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minRating) {
        
        List<BookResponse> books = bookService.findAll(author, category, minRating);
        ApiResponse<List<BookResponse>> response = ApiResponse.<List<BookResponse>>builder()
                .success(true)
                .message("Listado de libros recuperado correctamente")
                .data(books)
                .build();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BookResponse>> update(
            @PathVariable Long id, 
            @Valid @RequestBody UpdateBookRequest request) {
        
        BookResponse book = bookService.update(id, request);
        ApiResponse<BookResponse> response = ApiResponse.<BookResponse>builder()
                .success(true)
                .message("Libro actualizado correctamente")
                .data(book)
                .build();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<BookResponse>> patch(
            @PathVariable Long id, 
            @RequestBody Map<String, Object> fields) {
        
        BookResponse book = bookService.patch(id, fields);
        ApiResponse<BookResponse> response = ApiResponse.<BookResponse>builder()
                .success(true)
                .message("Libro modificado parcialmente (Merge Patch) correctamente")
                .data(book)
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        bookService.delete(id);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("Libro eliminado lógicamente de la plataforma")
                .data(null)
                .build();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<BookResponse>> updateStock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        
        BookResponse book = bookService.updateStock(id, quantity);
        ApiResponse<BookResponse> response = ApiResponse.<BookResponse>builder()
                .success(true)
                .message("Stock de libro actualizado correctamente")
                .data(book)
                .build();
        return ResponseEntity.ok(response);
    }
}
