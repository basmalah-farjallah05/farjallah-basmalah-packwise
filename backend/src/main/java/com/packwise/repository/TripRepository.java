package com.packwise.repository;

import com.packwise.entity.Trip;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// ★ NOTION B4 — Repository Spring Data
//   Aucune requête SQL à écrire : Spring génère save, findById, delete... à partir de l'interface.
public interface TripRepository extends JpaRepository<Trip, Long> {
    /** Voyages d'un utilisateur, triés par date de départ. */
    List<Trip> findByUserIdOrderByStartDateAsc(Long userId);
}
