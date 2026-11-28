package com.packwise.entity;

/**
 * Statut d'un voyage. Seul BROUILLON est stocké (colonne "draft") :
 * les autres statuts sont calculés à partir des dates (voir Trip#getStatus).
 */
public enum TripStatus { BROUILLON, PLANIFIE, EN_COURS, TERMINE }
