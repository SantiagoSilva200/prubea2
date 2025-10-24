package com.IAH.map_micro.controller;

import com.IAH.map_micro.controller.LocalityDTO;
import com.IAH.map_micro.service.MapService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/map")
@CrossOrigin(origins = "*")
public class MapController {

    private final MapService mapService;

    public MapController(MapService mapService) {
        this.mapService = mapService;
    }

    @GetMapping("/localities")
    public List<LocalityDTO> getLocalities() {
        return mapService.getLocalitiesWithHeatmap();
    }

    @GetMapping("/localities/{localidad}")
    public LocalityDTO getLocalityByName(@PathVariable String localidad) {
        return mapService.getLocalitiesWithHeatmap().stream()
                .filter(l -> l.getLocalidad().equalsIgnoreCase(localidad))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Localidad no encontrada"));
    }

    @GetMapping("/statistics")
    public Map<String, Object> getMapStatistics() {
        return mapService.getMapStatistics();
    }

    @GetMapping("/heatmap/data")
    public List<Map<String, Object>> getHeatmapData() {
        List<LocalityDTO> localities = mapService.getLocalitiesWithHeatmap();
        List<Map<String, Object>> heatmapData = new ArrayList<>();

        for (LocalityDTO locality : localities) {
            Map<String, Object> point = new HashMap<>();
            point.put("lat", locality.getLatitud());
            point.put("lng", locality.getLongitud());
            point.put("weight", locality.getCantidad());
            point.put("localidad", locality.getLocalidad());
            heatmapData.add(point);
        }

        return heatmapData;
    }

    @GetMapping("/risk-levels")
    public Map<String, List<LocalityDTO>> getLocalitiesByRiskLevel() {
        List<LocalityDTO> localities = mapService.getLocalitiesWithHeatmap();

        Map<String, List<LocalityDTO>> riskLevels = new HashMap<>();
        riskLevels.put("alto", new ArrayList<>());
        riskLevels.put("medio", new ArrayList<>());
        riskLevels.put("bajo", new ArrayList<>());

        for (LocalityDTO locality : localities) {
            riskLevels.get(locality.getNivel()).add(locality);
        }

        return riskLevels;
    }
    @GetMapping("/simulate/realtime")
    public List<Map<String, Object>> simulateRealtimeData() {
        List<Map<String, Object>> realtimeEvents = new ArrayList<>();
        Random random = new Random();
        List<LocalityDTO> localities = mapService.getLocalitiesWithHeatmap();

        // Simular algunos eventos en tiempo real
        for (int i = 0; i < 5; i++) {
            LocalityDTO randomLocality = localities.get(random.nextInt(localities.size()));
            String[] tiposIncidente = {"Robo", "Accidente", "Altercado", "Emergencia"};

            Map<String, Object> event = new HashMap<>();
            event.put("id", UUID.randomUUID().toString());
            event.put("tipo", tiposIncidente[random.nextInt(tiposIncidente.length)]);
            event.put("localidad", randomLocality.getLocalidad());
            event.put("latitud", randomLocality.getLatitud() + (random.nextDouble() - 0.5) * 0.01);
            event.put("longitud", randomLocality.getLongitud() + (random.nextDouble() - 0.5) * 0.01);
            event.put("timestamp", new Date());
            event.put("severidad", random.nextInt(3) + 1); // 1-3

            realtimeEvents.add(event);
        }
        return realtimeEvents;
    }
}