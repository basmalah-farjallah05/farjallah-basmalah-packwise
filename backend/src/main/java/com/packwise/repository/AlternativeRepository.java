package com.packwise.repository;

import com.packwise.entity.Alternative;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlternativeRepository extends JpaRepository<Alternative, Long> {
    List<Alternative> findByItemNameIgnoreCase(String itemName);
}
