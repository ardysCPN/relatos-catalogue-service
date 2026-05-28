package com.relatosdepapel.catalogue.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateBookRequest {

    @NotBlank(message = "El título es obligatorio")
    private String title;

    @NotBlank(message = "El autor es obligatorio")
    private String author;

    @Pattern(regexp = "^(97[89])?\\d{9}(\\d|X)$", message = "El formato del ISBN no es válido (Debe ser un ISBN-10 o ISBN-13 válido)")
    private String isbn;

    @NotBlank(message = "La categoría es obligatoria")
    private String category;

    private LocalDate publicationDate;

    @Min(value = 1, message = "La valoración mínima es 1")
    @Max(value = 5, message = "La valoración máxima es 5")
    private BigDecimal rating;

    @PositiveOrZero(message = "El stock debe ser igual o mayor a cero")
    private Integer stock;
}
