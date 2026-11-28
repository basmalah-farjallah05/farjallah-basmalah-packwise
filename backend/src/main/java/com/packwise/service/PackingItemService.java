package com.packwise.service;

import com.packwise.dto.ItemDto;
import com.packwise.dto.ItemRequest;
import com.packwise.entity.*;
import com.packwise.exception.BusinessException;
import com.packwise.exception.ForbiddenException;
import com.packwise.exception.NotFoundException;
import com.packwise.repository.*;
import com.packwise.security.CurrentUser;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CRUD des objets de la valise, avec le contrôle du poids maximum du bagage. */
@Service
public class PackingItemService {

    private final PackingItemRepository items;
    private final CategoryRepository categories;
    private final AlternativeRepository alternatives;
    private final TripService tripService;
    private final CurrentUser currentUser;

    public PackingItemService(PackingItemRepository items, CategoryRepository categories,
                              AlternativeRepository alternatives, TripService tripService, CurrentUser currentUser) {
        this.items = items;
        this.categories = categories;
        this.alternatives = alternatives;
        this.tripService = tripService;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<ItemDto> list(Long tripId, Boolean missingOnly) {
        tripService.findOwned(tripId);
        return items.findByTripIdOrderByCategorySortOrderAscNameAsc(tripId).stream()
                .filter(i -> missingOnly == null || !missingOnly || !i.isOwned())
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ItemDto get(Long id) {
        return toDto(findOwned(id));
    }

    @Transactional
    public ItemDto create(Long tripId, ItemRequest req) {
        Trip trip = tripService.findOwned(tripId);
        PackingItem item = new PackingItem();
        item.setTrip(trip);
        item.setSource(ItemSource.MANUAL);
        apply(item, req);
        checkWeight(trip, item.getTotalWeightGrams());
        trip.getItems().add(item);
        return toDto(items.save(item));
    }

    @Transactional
    public ItemDto update(Long id, ItemRequest req) {
        PackingItem item = findOwned(id);
        int before = item.getTotalWeightGrams();
        apply(item, req);
        checkWeight(item.getTrip(), item.getTotalWeightGrams() - before);
        return toDto(item);
    }

    /** Coche / décoche un objet (mise à jour du pourcentage de préparation). */
    @Transactional
    public ItemDto setPacked(Long id, boolean packed) {
        PackingItem item = findOwned(id);
        item.setPacked(packed);
        return toDto(item);
    }

    /** "Je ne l'ai pas" (owned=false) ou "Je l'ai" (owned=true). Un objet manquant ne peut pas être rangé. */
    @Transactional
    public ItemDto setOwned(Long id, boolean owned) {
        PackingItem item = findOwned(id);
        item.setOwned(owned);
        if (!owned) item.setPacked(false);
        return toDto(item);
    }

    @Transactional
    public void delete(Long id) {
        PackingItem item = findOwned(id);
        item.getTrip().getItems().remove(item);
        items.delete(item);
    }

    /** Vérifie l'existence (404) et le propriétaire du voyage (403). */
    public PackingItem findOwned(Long id) {
        PackingItem item = items.findById(id).orElseThrow(() -> new NotFoundException("Objet introuvable"));
        if (!item.getTrip().getUser().getId().equals(currentUser.id())) {
            throw new ForbiddenException("Cet objet appartient à un autre utilisateur");
        }
        return item;
    }

    ItemDto toDto(PackingItem i) {
        return ItemDto.from(i, !alternatives.findByItemNameIgnoreCase(i.getName()).isEmpty());
    }

    private void apply(PackingItem item, ItemRequest req) {
        Category category = categories.findById(req.categoryId())
                .orElseThrow(() -> new NotFoundException("Catégorie introuvable"));
        item.setName(req.name().trim());
        item.setCategory(category);
        item.setQuantity(req.quantity());
        item.setWeightGrams(req.weightGrams());
        if (req.owned() != null) item.setOwned(req.owned());
        if (req.packed() != null) item.setPacked(req.packed() && item.isOwned());
    }

    /** Refuse un ajout qui ferait dépasser le poids maximum du bagage (US08). */
    private void checkWeight(Trip trip, int addedGrams) {
        if (addedGrams <= 0) return;
        int current = trip.getItems().stream().mapToInt(PackingItem::getTotalWeightGrams).sum();
        int max = trip.getMaxWeightKg().multiply(java.math.BigDecimal.valueOf(1000)).intValue();
        if (current + addedGrams > max) {
            throw new BusinessException(String.format(
                    "Poids maximum dépassé : %.1f kg + %.1f kg > %.1f kg autorisés pour ce bagage. Retirez un objet ou changez de bagage.",
                    current / 1000.0, addedGrams / 1000.0, max / 1000.0));
        }
    }
}
