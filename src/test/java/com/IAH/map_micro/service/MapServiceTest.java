package com.IAH.map_micro.service;

import com.IAH.map_micro.controller.LocalityDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MapServiceTest {

    private MapService mapService;

    @BeforeEach
    void setUp() {
        mapService = new MapService();
    }

    @Test
    void testGetLocalitiesWithHeatmap() {
        List<LocalityDTO> localities = mapService.getLocalitiesWithHeatmap();

        assertNotNull(localities);
        assertFalse(localities.isEmpty());
        assertEquals(20, localities.size());

        for (LocalityDTO locality : localities) {
            assertNotNull(locality.getLocalidad());
            assertTrue(locality.getCantidad() >= 0);
            assertNotNull(locality.getNivel());
            assertNotNull(locality.getColor());
            assertNotNull(locality.getLatitud());
            assertNotNull(locality.getLongitud());
        }

        LocalityDTO usaquen = localities.stream()
                .filter(l -> "Usaquén".equals(l.getLocalidad()))
                .findFirst()
                .orElse(null);

        assertNotNull(usaquen);
        assertEquals(8, usaquen.getCantidad());
        assertEquals("bajo", usaquen.getNivel());
        assertEquals("#A8E6FF", usaquen.getColor());
        assertEquals(4.7761, usaquen.getLatitud());
        assertEquals(-74.0550, usaquen.getLongitud());

        LocalityDTO bosa = localities.stream()
                .filter(l -> "Bosa".equals(l.getLocalidad()))
                .findFirst()
                .orElse(null);

        assertNotNull(bosa);
        assertEquals(48, bosa.getCantidad());
        assertEquals("alto", bosa.getNivel());
        assertEquals("#FF0000", bosa.getColor());
    }

    @Test
    void testGetLocalitiesWithHeatmap_ContainsAllLocalities() {
        List<LocalityDTO> localities = mapService.getLocalitiesWithHeatmap();

        String[] expectedLocalities = {
                "Usaquén", "Chapinero", "Santa Fe", "San Cristóbal", "Usme",
                "Tunjuelito", "Bosa", "Kennedy", "Fontibón", "Engativá",
                "Suba", "Barrios Unidos", "Teusaquillo", "Los Mártires", "Antonio Nariño",
                "Puente Aranda", "La Candelaria", "Rafael Uribe Uribe", "Ciudad Bolívar", "Sumapaz"
        };

        for (String expectedLocality : expectedLocalities) {
            assertTrue(localities.stream()
                            .anyMatch(l -> expectedLocality.equals(l.getLocalidad())),
                    "Should contain: " + expectedLocality);
        }
    }

    @Test
    void testGetLocalitiesWithHeatmap_RiskLevelsDistribution() {
        List<LocalityDTO> localities = mapService.getLocalitiesWithHeatmap();

        long altoCount = localities.stream().filter(l -> "alto".equals(l.getNivel())).count();
        long medioCount = localities.stream().filter(l -> "medio".equals(l.getNivel())).count();
        long bajoCount = localities.stream().filter(l -> "bajo".equals(l.getNivel())).count();

        assertEquals(2, altoCount);
        assertEquals(12, medioCount);
        assertEquals(6, bajoCount);

        assertEquals(20, altoCount + medioCount + bajoCount);
    }

    @Test
    void testGetMapStatistics() {
        Map<String, Object> stats = mapService.getMapStatistics();

        assertNotNull(stats);

        assertTrue(stats.containsKey("totalIncidentes"));
        assertTrue(stats.containsKey("localidadesAltoRiesgo"));
        assertTrue(stats.containsKey("localidadesMedioRiesgo"));
        assertTrue(stats.containsKey("localidadesBajoRiesgo"));
        assertTrue(stats.containsKey("localidadMasPeligrosa"));
        assertTrue(stats.containsKey("totalLocalidades"));
        assertTrue(stats.containsKey("fechaActualizacion"));

        assertEquals(20, stats.get("totalLocalidades"));
        assertEquals(2L, stats.get("localidadesAltoRiesgo"));
        assertEquals(12L, stats.get("localidadesMedioRiesgo")); // CORREGIDO
        assertEquals(6L, stats.get("localidadesBajoRiesgo")); // CORREGIDO
        assertEquals("Bosa", stats.get("localidadMasPeligrosa"));

        assertInstanceOf(Integer.class, stats.get("totalIncidentes"));
        assertInstanceOf(Long.class, stats.get("localidadesAltoRiesgo"));
        assertInstanceOf(Long.class, stats.get("localidadesMedioRiesgo"));
        assertInstanceOf(Long.class, stats.get("localidadesBajoRiesgo"));
        assertInstanceOf(String.class, stats.get("localidadMasPeligrosa"));
        assertInstanceOf(Integer.class, stats.get("totalLocalidades"));
        assertInstanceOf(java.util.Date.class, stats.get("fechaActualizacion"));
    }

    @Test
    void testGetMapStatistics_TotalIncidentsCalculation() {
        Map<String, Object> stats = mapService.getMapStatistics();

        int expectedTotal = 8 + 12 + 25 + 18 + 32 + 15 + 48 + 34 + 22 + 23 +
                7 + 9 + 6 + 28 + 16 + 20 + 14 + 26 + 45 + 3;

        assertEquals(expectedTotal, stats.get("totalIncidentes"));
    }

    @Test
    void testGetMapStatistics_MostDangerousLocality() {
        Map<String, Object> stats = mapService.getMapStatistics();

        assertEquals("Bosa", stats.get("localidadMasPeligrosa"));
    }

    @Test
    void testLocalityCoordinatesInitialization() {
        List<LocalityDTO> localities = mapService.getLocalitiesWithHeatmap();

        for (LocalityDTO locality : localities) {
            assertNotNull(locality.getLatitud(),
                    "Latitud should not be null for: " + locality.getLocalidad());
            assertNotNull(locality.getLongitud(),
                    "Longitud should not be null for: " + locality.getLocalidad());

            assertTrue(locality.getLatitud() > 4.0 && locality.getLatitud() < 5.0,
                    "Latitud should be in Bogotá range for: " + locality.getLocalidad());
            assertTrue(locality.getLongitud() > -75.0 && locality.getLongitud() < -74.0,
                    "Longitud should be in Bogotá range for: " + locality.getLocalidad());
        }
    }

    @Test
    void testServiceConstructor() {
        assertDoesNotThrow(() -> new MapService());

        MapService newService = new MapService();
        assertNotNull(newService.getLocalitiesWithHeatmap());
        assertFalse(newService.getLocalitiesWithHeatmap().isEmpty());
    }

    @Test
    void testRiskLevelsAreCorrectlyAssigned() {
        List<LocalityDTO> localities = mapService.getLocalitiesWithHeatmap();

        assertTrue(localities.stream()
                .filter(l -> "Bosa".equals(l.getLocalidad()))
                .allMatch(l -> "alto".equals(l.getNivel())));
        assertTrue(localities.stream()
                .filter(l -> "Ciudad Bolívar".equals(l.getLocalidad()))
                .allMatch(l -> "alto".equals(l.getNivel())));

        String[] bajoRiesgo = {"Usaquén", "Chapinero", "Suba", "Barrios Unidos", "Teusaquillo", "Sumapaz"};
        for (String localidad : bajoRiesgo) {
            assertTrue(localities.stream()
                            .filter(l -> localidad.equals(l.getLocalidad()))
                            .allMatch(l -> "bajo".equals(l.getNivel())),
                    localidad + " debería ser de riesgo bajo");
        }
    }
}