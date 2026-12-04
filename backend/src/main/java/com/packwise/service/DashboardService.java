package com.packwise.service;

import com.packwise.dto.DashboardDto;
import com.packwise.dto.TripDto;
import com.packwise.entity.TripStatus;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Statistiques calculées à partir des voyages réels de l'utilisateur. */
@Service
public class DashboardService {

    private final TripService tripService;

    public DashboardService(TripService tripService) {
        this.tripService = tripService;
    }

    @Transactional(readOnly = true)
    public DashboardDto get() {
        List<TripDto> trips = tripService.list(null, null);
        int ready = (int) trips.stream().filter(t -> t.itemCount() > 0 && t.progress() == 100).count();
        List<TripDto> active = trips.stream().filter(t -> t.status() != TripStatus.TERMINE).toList();
        int avg = (int) Math.round(active.stream().mapToInt(TripDto::progress).average().orElse(0));
        int missing = active.stream().mapToInt(TripDto::missingCount).sum();
        return new DashboardDto(trips.size(), ready, avg, missing, active.stream().limit(3).toList());
    }
}
