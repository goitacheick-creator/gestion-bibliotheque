package com.suptechnology.bibliotheque.repository;

import com.suptechnology.bibliotheque.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository permettant d'accéder aux livres.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Retourne les livres selon leur disponibilité.
     */
    List<Book> findByAvailable(boolean available);

    /**
     * Recherche les livres par auteur, sans tenir compte
     * des majuscules et minuscules.
     */
    List<Book> findByAuthorContainingIgnoreCase(String author);

    /**
     * Vérifie si un ISBN existe déjà.
     */
    boolean existsByIsbn(String isbn);

    /**
     * Recherche un livre par son ISBN.
     */
    Optional<Book> findByIsbn(String isbn);

    /**
     * Compte les livres appartenant à une catégorie.
     */
    long countByCategory_Id(Long categoryId);

    /**
     * Retourne les livres appartenant à une catégorie.
     */
    List<Book> findByCategory_Id(Long categoryId);
}