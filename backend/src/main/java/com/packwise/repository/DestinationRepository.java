package com.packwise.repository;

import com.packwise.entity.Destination;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DestinationRepository extends JpaRepository<Destination, Long> {
    List<Destination> findAllByOrderByNameAsc();
    Optional<Destination> findByCodeIgnoreCase(String code);
    Optional<Destination> findByNameIgnoreCase(String name);
}
