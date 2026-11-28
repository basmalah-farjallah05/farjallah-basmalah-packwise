package com.packwise.service;

import com.packwise.dto.AlternativeDto;
import com.packwise.dto.ItemDto;
import com.packwise.entity.Activity;
import com.packwise.entity.Alternative;
import com.packwise.entity.PackingItem;
import com.packwise.exception.BusinessException;
import com.packwise.exception.NotFoundException;
import com.packwise.repository.AlternativeRepository;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Alternatives intelligentes (US09-US10) : règles en base, sans IA externe.
 * Les alternatives d'un objet manquant sont classées selon le nombre d'activités du voyage
 * auxquelles elles conviennent, puis par poids ; une explication est construite à partir de ces règles.
 */
@Service
public class AlternativeService {

    private final AlternativeRepository alternatives;
    private final PackingItemService itemService;

    public AlternativeService(AlternativeRepository alternatives, PackingItemService itemService) {
        this.alternatives = alternatives;
        this.itemService = itemService;
    }

    @Transactional(readOnly = true)
    public List<AlternativeDto> forItem(Long itemId) {
        PackingItem item = itemService.findOwned(itemId);
        Map<String, String> tripActivities = new LinkedHashMap<>();
        for (Activity a : item.getTrip().getActivities()) tripActivities.put(a.getCode(), a.getName());

        return alternatives.findByItemNameIgnoreCase(item.getName()).stream()
                .map(alt -> toDto(alt, item, tripActivities))
                .sorted(Comparator.comparingInt(AlternativeDto::score).reversed()
                        .thenComparingInt(AlternativeDto::weightGrams))
                .toList();
    }

    /** "Choisir cette option" : l'alternative remplace l'objet dans la valise. */
    @Transactional
    public ItemDto choose(Long itemId, Long alternativeId) {
        PackingItem item = itemService.findOwned(itemId);
        Alternative alt = alternatives.findById(alternativeId)
                .orElseThrow(() -> new NotFoundException("Alternative introuvable"));
        if (!alt.getItemName().equalsIgnoreCase(item.getName())) {
            throw new BusinessException("Cette alternative ne correspond pas à l'objet « " + item.getName() + " »");
        }
        item.setReplacedFrom(item.getName());
        item.setName(alt.getName());
        item.setWeightGrams(alt.getWeightGrams());
        item.setOwned(true);      // l'objet de remplacement est considéré comme disponible
        item.setPacked(false);
        return itemService.toDto(item);
    }

    private AlternativeDto toDto(Alternative alt, PackingItem item, Map<String, String> tripActivities) {
        List<String> suited = Arrays.stream(alt.getActivityCodes().split(","))
                .map(String::trim).filter(tripActivities::containsKey).map(tripActivities::get).toList();
        int diff = alt.getWeightGrams() - item.getWeightGrams();
        StringBuilder why = new StringBuilder();
        if (!suited.isEmpty()) why.append("Adaptée à : ").append(String.join(", ", suited)).append(". ");
        if (diff < 0) why.append(-diff).append(" g plus légère que l'objet d'origine. ");
        else if (diff > 0) why.append(diff).append(" g plus lourde que l'objet d'origine. ");
        else why.append("Même poids que l'objet d'origine. ");
        why.append("Inconvénient : ").append(alt.getDrawback());
        return new AlternativeDto(alt.getId(), alt.getName(), alt.getDescription(),
                Arrays.stream(alt.getQualities().split(",")).map(String::trim).toList(),
                alt.getDrawback(), alt.getWeightGrams(), diff, alt.getIcon(), suited.size(), why.toString().trim());
    }
}
