package com.relatosdepapel.catalogue.repository;

import com.relatosdepapel.catalogue.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {
    
    // Método rápido para buscar libros no eliminados por su ISBN
    Optional<Book> findByIsbnAndDeletedFalse(String isbn);
    
    // Método rápido para buscar libros no eliminados por su ID
    Optional<Book> findByIdAndDeletedFalse(Long id);
}
