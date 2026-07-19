package com.suptechnology.bibliotheque.repository;

import com.suptechnology.bibliotheque.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository permettant d'accéder aux catégories.
 */
@Repository
public interface CategoryRepository
        extends JpaRepository<Category, Long> {

    /**
     * Vérifie si une catégorie existe déjà selon son nom.
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Recherche une catégorie selon son nom.
     */
    Optional<Category> findByNameIgnoreCase(String name);
}