package com.relatosdepapel.catalogue.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.relatosdepapel.catalogue.dto.request.CreateBookRequest;
import com.relatosdepapel.catalogue.dto.request.UpdateBookRequest;
import com.relatosdepapel.catalogue.dto.response.BookResponse;
import com.relatosdepapel.catalogue.entity.Book;
import com.relatosdepapel.catalogue.exception.InsufficientStockException;
import com.relatosdepapel.catalogue.exception.ResourceNotFoundException;
import com.relatosdepapel.catalogue.mapper.BookMapper;
import com.relatosdepapel.catalogue.repository.BookRepository;
import com.relatosdepapel.catalogue.service.interfaces.BookService;
import com.relatosdepapel.catalogue.specification.BookSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public BookResponse create(CreateBookRequest request) {
        // Validar ISBN único para evitar duplicados
        if (request.getIsbn() != null && bookRepository.findByIsbnAndDeletedFalse(request.getIsbn()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un libro registrado con el ISBN: " + request.getIsbn());
        }
        
        Book book = bookMapper.toEntity(request);
        Book saved = bookRepository.save(book);
        return bookMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponse findById(Long id) {
        Book book = bookRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con el ID: " + id));
        return bookMapper.toResponse(book);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponse> findAll(String author, String category, BigDecimal minRating) {
        // Combinamos las especificaciones dinámicas
        Specification<Book> spec = Specification.where(BookSpecification.isNotDeleted())
                .and(BookSpecification.isVisible(true))
                .and(BookSpecification.hasAuthor(author))
                .and(BookSpecification.hasCategory(category))
                .and(BookSpecification.hasMinRating(minRating));

        return bookRepository.findAll(spec).stream()
                .map(bookMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BookResponse update(Long id, UpdateBookRequest request) {
        Book book = bookRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con el ID: " + id));

        // Validar que el nuevo ISBN no choque con otro libro existente
        if (request.getIsbn() != null && !request.getIsbn().equals(book.getIsbn()) 
                && bookRepository.findByIsbnAndDeletedFalse(request.getIsbn()).isPresent()) {
            throw new IllegalArgumentException("Ya existe otro libro registrado con el ISBN: " + request.getIsbn());
        }

        bookMapper.updateEntityFromPut(request, book);
        Book saved = bookRepository.save(book);
        return bookMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public BookResponse patch(Long id, Map<String, Object> patch) {
        Book book = bookRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con el ID: " + id));

        try {
            // Aplicación del Merge Patch Profesional mediante Jackson readerForUpdating
            byte[] jsonBytes = objectMapper.writeValueAsBytes(patch);
            objectMapper.readerForUpdating(book).readValue(jsonBytes);

            // Validaciones después del parche
            if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
                throw new IllegalArgumentException("El título del libro no puede quedar vacío");
            }
            if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
                throw new IllegalArgumentException("El autor del libro no puede quedar vacío");
            }
            if (book.getRating() != null && (book.getRating().compareTo(BigDecimal.ONE) < 0 || book.getRating().compareTo(BigDecimal.valueOf(5)) > 0)) {
                throw new IllegalArgumentException("La valoración debe estar entre 1 y 5");
            }
            if (book.getStock() != null && book.getStock() < 0) {
                throw new IllegalArgumentException("El stock no puede ser negativo");
            }

            Book saved = bookRepository.save(book);
            return bookMapper.toResponse(saved);
        } catch (IOException e) {
            throw new IllegalArgumentException("Error al deserializar y procesar los campos del Merge Patch", e);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Book book = bookRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con el ID: " + id));
        
        // Soft delete (eliminación lógica)
        book.setDeleted(true);
        bookRepository.save(book);
    }

    @Override
    @Transactional
    public BookResponse updateStock(Long id, Integer quantity) {
        // Este endpoint es invocado de forma interna y transaccional por el microservicio de órdenes
        Book book = bookRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con el ID: " + id));

        int newStock = book.getStock() + quantity; // quantity puede ser negativo (descontar) o positivo (reponer)
        
        if (newStock < 0) {
            throw new InsufficientStockException("Stock insuficiente para el libro: '" + book.getTitle() 
                    + "'. Solicitado: " + Math.abs(quantity) + ", Disponible: " + book.getStock());
        }

        book.setStock(newStock);
        Book saved = bookRepository.save(book);
        return bookMapper.toResponse(saved);
    }
}
