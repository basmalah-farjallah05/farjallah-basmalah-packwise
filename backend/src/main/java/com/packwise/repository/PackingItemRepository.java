package com.packwise.repository;

import com.packwise.entity.ItemSource;
import com.packwise.entity.PackingItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PackingItemRepository extends JpaRepository<PackingItem, Long> {
    List<PackingItem> findByTripIdOrderByCategorySortOrderAscNameAsc(Long tripId);
    List<PackingItem> findByTripIdAndSourceNot(Long tripId, ItemSource source);
}
