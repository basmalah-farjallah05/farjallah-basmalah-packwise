package com.packwise.repository;

import com.packwise.entity.Activity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
    Optional<Activity> findByCodeIgnoreCase(String code);
}
