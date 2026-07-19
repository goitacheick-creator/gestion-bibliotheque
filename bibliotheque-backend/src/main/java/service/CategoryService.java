package com.suptechnology.bibliotheque.service;

import com.suptechnology.bibliotheque.entity.Category;
import com.suptechnology.bibliotheque.exception.ResourceNotFoundException;
import com.suptechnology.bibliotheque.repository.BookRepository;
import com.suptechnology.bibliotheque.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service contenant les règles métier liées aux catégories.
 */
@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            BookRepository bookRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
    }

    /**
     * Retourne toutes les catégories.
     */
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Retourne une catégorie selon son identifiant.
     */
    @Transactional(readOnly = true)
    public Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Catégorie introuvable : " + id
                        )
                );
    }

    /**
     * Crée une nouvelle catégorie.
     */
    public Category createCategory(Category category) {

        String name = normalizeName(category.getName());

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException(
                    "Une catégorie portant ce nom existe déjà."
            );
        }

        category.setId(null);
        category.setName(name);

        return categoryRepository.save(category);
    }

    /**
     * Modifie une catégorie existante.
     */
    public Category updateCategory(
            Long id,
            Category newCategory
    ) {

        Category existingCategory = getCategory(id);

        String name = normalizeName(newCategory.getName());

        categoryRepository.findByNameIgnoreCase(name)
                .filter(category ->
                        !category.getId().equals(id)
                )
                .ifPresent(category -> {
                    throw new IllegalArgumentException(
                            "Une autre catégorie porte déjà ce nom."
                    );
                });

        existingCategory.setName(name);

        return categoryRepository.save(existingCategory);
    }

    /**
     * Supprime une catégorie lorsqu'aucun livre ne l'utilise.
     */
    public void deleteCategory(Long id) {

        Category category = getCategory(id);

        long bookCount =
                bookRepository.countByCategory_Id(id);

        if (bookCount > 0) {
            throw new IllegalArgumentException(
                    "Impossible de supprimer cette catégorie, car elle contient "
                            + bookCount
                            + " livre(s)."
            );
        }

        categoryRepository.delete(category);
    }

    /**
     * Nettoie et vérifie le nom de la catégorie.
     */
    private String normalizeName(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Le nom de la catégorie est obligatoire."
            );
        }

        return name.trim();
    }
}