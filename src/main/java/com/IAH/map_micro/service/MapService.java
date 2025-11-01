package com.IAH.map_micro.service;

import com.IAH.map_micro.controller.LocalityDTO;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class MapService {

    private final Map<String, Double[]> localityCoordinates = new HashMap<>();

    public MapService() {
        localityCoordinates.put("Usaquén", new Double[]{4.7761, -74.0550});
        localityCoordinates.put("Chapinero", new Double[]{4.6483, -74.0618});
        localityCoordinates.put("Santa Fe", new Double[]{4.6057, -74.0700});
        localityCoordinates.put("San Cristóbal", new Double[]{4.5614, -74.0858});
        localityCoordinates.put("Usme", new Double[]{4.4450, -74.1167});
        localityCoordinates.put("Tunjuelito", new Double[]{4.5667, -74.1333});
        localityCoordinates.put("Bosa", new Double[]{4.6097, -74.1894});
        localityCoordinates.put("Kennedy", new Double[]{4.6500, -74.1500});
        localityCoordinates.put("Fontibón", new Double[]{4.6750, -74.1417});
        localityCoordinates.put("Engativá", new Double[]{4.7050, -74.1083});
        localityCoordinates.put("Suba", new Double[]{4.7383, -74.0833});
        localityCoordinates.put("Barrios Unidos", new Double[]{4.6672, -74.0789});
        localityCoordinates.put("Teusaquillo", new Double[]{4.6361, -74.0822});
        localityCoordinates.put("Los Mártires", new Double[]{4.6000, -74.0833});
        localityCoordinates.put("Antonio Nariño", new Double[]{4.5667, -74.1167});
        localityCoordinates.put("Puente Aranda", new Double[]{4.6167, -74.1167});
        localityCoordinates.put("La Candelaria", new Double[]{4.5967, -74.0717});
        localityCoordinates.put("Rafael Uribe Uribe", new Double[]{4.5667, -74.1000});
        localityCoordinates.put("Ciudad Bolívar", new Double[]{4.5000, -74.1333});
        localityCoordinates.put("Sumapaz", new Double[]{4.3167, -74.1667});
    }

    public List<LocalityDTO> getLocalitiesWithHeatmap() {
        List<LocalityDTO> localities = new ArrayList<>();

        localities.add(createLocality("Usaquén", 8, "bajo", "#A8E6FF"));
        localities.add(createLocality("Chapinero", 12, "bajo", "#A8E6FF"));
        localities.add(createLocality("Santa Fe", 25, "medio", "#FFC300"));
        localities.add(createLocality("San Cristóbal", 18, "medio", "#FFC300"));
        localities.add(createLocality("Usme", 32, "medio", "#FFC300"));
        localities.add(createLocality("Tunjuelito", 15, "medio", "#FFC300"));
        localities.add(createLocality("Bosa", 48, "alto", "#FF0000"));
        localities.add(createLocality("Kennedy", 34, "medio", "#FFC300"));
        localities.add(createLocality("Fontibón", 22, "medio", "#FFC300"));
        localities.add(createLocality("Engativá", 23, "medio", "#FFC300"));
        localities.add(createLocality("Suba", 7, "bajo", "#A8E6FF"));
        localities.add(createLocality("Barrios Unidos", 9, "bajo", "#A8E6FF"));
        localities.add(createLocality("Teusaquillo", 6, "bajo", "#A8E6FF"));
        localities.add(createLocality("Los Mártires", 28, "medio", "#FFC300"));
        localities.add(createLocality("Antonio Nariño", 16, "medio", "#FFC300"));
        localities.add(createLocality("Puente Aranda", 20, "medio", "#FFC300"));
        localities.add(createLocality("La Candelaria", 14, "medio", "#FFC300"));
        localities.add(createLocality("Rafael Uribe Uribe", 26, "medio", "#FFC300"));
        localities.add(createLocality("Ciudad Bolívar", 45, "alto", "#FF0000"));
        localities.add(createLocality("Sumapaz", 3, "bajo", "#A8E6FF"));

        return localities;
    }

    private LocalityDTO createLocality(String nombre, int cantidad, String nivel, String color) {
        Double[] coords = localityCoordinates.get(nombre);
        return new LocalityDTO(nombre, cantidad, nivel, color, coords[0], coords[1]);
    }

    public Map<String, Object> getMapStatistics() {
        List<LocalityDTO> localities = getLocalitiesWithHeatmap();

        int totalIncidents = localities.stream().mapToInt(LocalityDTO::getCantidad).sum();
        long highRisk = localities.stream().filter(l -> "alto".equals(l.getNivel())).count();
        long mediumRisk = localities.stream().filter(l -> "medio".equals(l.getNivel())).count();
        long lowRisk = localities.stream().filter(l -> "bajo".equals(l.getNivel())).count();

        Optional<LocalityDTO> mostDangerous = localities.stream()
                .max(Comparator.comparing(LocalityDTO::getCantidad));

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalIncidentes", totalIncidents);
        stats.put("localidadesAltoRiesgo", highRisk);
        stats.put("localidadesMedioRiesgo", mediumRisk);
        stats.put("localidadesBajoRiesgo", lowRisk);
        stats.put("localidadMasPeligrosa", mostDangerous.map(LocalityDTO::getLocalidad).orElse("N/A"));
        stats.put("totalLocalidades", localities.size());
        stats.put("fechaActualizacion", new Date());

        return stats;
    }
}