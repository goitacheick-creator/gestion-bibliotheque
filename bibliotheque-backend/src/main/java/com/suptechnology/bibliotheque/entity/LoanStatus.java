package com.suptechnology.bibliotheque.entity;

/**
 * Statuts possibles d'un emprunt.
 */
public enum LoanStatus {

    /**
     * Livre actuellement emprunté.
     */
    ACTIVE,

    /**
     * Livre retourné.
     */
    RETURNED,

    /**
     * Date de retour dépassée.
     */
    OVERDUE
}