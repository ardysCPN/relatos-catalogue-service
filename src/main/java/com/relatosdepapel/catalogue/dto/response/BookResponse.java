package com.relatosdepapel.catalogue.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookResponse {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private String category;
    private LocalDate publicationDate;
    private BigDecimal rating;
    private Boolean visible;
    private Integer stock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
