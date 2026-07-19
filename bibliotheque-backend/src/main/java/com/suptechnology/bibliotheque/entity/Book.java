package com.suptechnology.bibliotheque.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entité représentant un livre dans la bibliothèque.
 */
@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Book {

    /**
     * Identifiant unique du livre.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Titre du livre.
     */
    @NotBlank(message = "Le titre est obligatoire")
    @Column(nullable = false)
    private String title;

    /**
     * Auteur du livre.
     */
    @NotBlank(message = "L'auteur est obligatoire")
    @Column(nullable = false)
    private String author;

    /**
     * Numéro ISBN du livre.
     */
    @NotBlank(message = "L'ISBN est obligatoire")
    @Column(nullable = false, unique = true)
    private String isbn;

    /**
     * Année de publication du livre.
     */
    @Min(value = 1000, message = "L'année de publication est invalide")
    @Column(name = "publication_year")
    private Integer publicationYear;

    /**
     * Indique si le livre est disponible.
     */
    @Column(nullable = false)
    private boolean available = true;

    /**
     * Catégorie à laquelle appartient le livre.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
            name = "category_id",
            foreignKey = @ForeignKey(name = "fk_books_category")
    )
    private Category category;
}