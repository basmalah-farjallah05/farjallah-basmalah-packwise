package com.packwise.service;

import com.packwise.dto.ReferenceDtos.*;
import com.packwise.repository.*;
import java.util.List;
import org.springframework.stereotype.Service;

/** Lecture des données de référence (destinations, activités, catégories). */
@Service
public class ReferenceService {

    private final DestinationRepository destinations;
    private final ActivityRepository activities;
    private final CategoryRepository categories;

    public ReferenceService(DestinationRepository destinations, ActivityRepository activities, CategoryRepository categories) {
        this.destinations = destinations;
        this.activities = activities;
        this.categories = categories;
    }

    public List<DestinationDto> destinations() {
        return destinations.findAllByOrderByNameAsc().stream().map(DestinationDto::from).toList();
    }

    public List<ActivityDto> activities() {
        return activities.findAll().stream().map(ActivityDto::from).toList();
    }

    public List<CategoryDto> categories() {
        return categories.findAllByOrderBySortOrderAsc().stream().map(CategoryDto::from).toList();
    }
}
