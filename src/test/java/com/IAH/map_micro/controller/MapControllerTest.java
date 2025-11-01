package com.IAH.map_micro.controller;

import com.IAH.map_micro.service.MapService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapControllerTest {

    @Mock
    private MapService mapService;

    @InjectMocks
    private MapController mapController;

    private List<LocalityDTO> createMockLocalities() {
        List<LocalityDTO> localities = new ArrayList<>();
        localities.add(new LocalityDTO("Localidad A", 10, "alto", "#FF0000", 40.7128, -74.0060));
        localities.add(new LocalityDTO("Localidad B", 5, "medio", "#FFFF00", 34.0522, -118.2437));
        localities.add(new LocalityDTO("Localidad C", 2, "bajo", "#00FF00", 41.8781, -87.6298));
        return localities;
    }

    @Test
    void testGetLocalities() {
        List<LocalityDTO> expectedLocalities = createMockLocalities();
        when(mapService.getLocalitiesWithHeatmap()).thenReturn(expectedLocalities);

        List<LocalityDTO> result = mapController.getLocalities();

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(mapService, times(1)).getLocalitiesWithHeatmap();
    }

    @Test
    void testGetLocalityByName_Found() {
        List<LocalityDTO> localities = createMockLocalities();
        when(mapService.getLocalitiesWithHeatmap()).thenReturn(localities);
        String localityName = "Localidad A";

        LocalityDTO result = mapController.getLocalityByName(localityName);

        assertNotNull(result);
        assertEquals("Localidad A", result.getLocalidad());
        assertEquals(10, result.getCantidad());
        assertEquals("alto", result.getNivel());
    }

    @Test
    void testGetLocalityByName_NotFound() {
        List<LocalityDTO> localities = createMockLocalities();
        when(mapService.getLocalitiesWithHeatmap()).thenReturn(localities);
        String localityName = "Localidad Inexistente";

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> mapController.getLocalityByName(localityName));
        assertEquals("Localidad no encontrada", exception.getMessage());
    }

    @Test
    void testGetLocalityByName_CaseInsensitive() {
        List<LocalityDTO> localities = createMockLocalities();
        when(mapService.getLocalitiesWithHeatmap()).thenReturn(localities);

        LocalityDTO result = mapController.getLocalityByName("LOCALIDAD a");

        assertNotNull(result);
        assertEquals("Localidad A", result.getLocalidad());
    }

    @Test
    void testGetMapStatistics() {
        Map<String, Object> expectedStats = new HashMap<>();
        expectedStats.put("totalLocalities", 3);
        expectedStats.put("totalIncidents", 17);
        expectedStats.put("averageRisk", "medio");
        when(mapService.getMapStatistics()).thenReturn(expectedStats);

        Map<String, Object> result = mapController.getMapStatistics();

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(3, result.get("totalLocalities"));
        verify(mapService, times(1)).getMapStatistics();
    }

    @Test
    void testGetHeatmapData() {
        List<LocalityDTO> localities = createMockLocalities();
        when(mapService.getLocalitiesWithHeatmap()).thenReturn(localities);

        List<Map<String, Object>> result = mapController.getHeatmapData();

        assertNotNull(result);
        assertEquals(3, result.size());

        Map<String, Object> firstPoint = result.get(0);
        assertTrue(firstPoint.containsKey("lat"));
        assertTrue(firstPoint.containsKey("lng"));
        assertTrue(firstPoint.containsKey("weight"));
        assertTrue(firstPoint.containsKey("localidad"));

        assertEquals(40.7128, firstPoint.get("lat"));
        assertEquals(-74.0060, firstPoint.get("lng"));
        assertEquals(10, firstPoint.get("weight"));
        assertEquals("Localidad A", firstPoint.get("localidad"));
    }

    @Test
    void testGetLocalitiesByRiskLevel() {
        List<LocalityDTO> localities = createMockLocalities();
        when(mapService.getLocalitiesWithHeatmap()).thenReturn(localities);

        Map<String, List<LocalityDTO>> result = mapController.getLocalitiesByRiskLevel();

        assertNotNull(result);
        assertTrue(result.containsKey("alto"));
        assertTrue(result.containsKey("medio"));
        assertTrue(result.containsKey("bajo"));

        assertEquals(1, result.get("alto").size());
        assertEquals(1, result.get("medio").size());
        assertEquals(1, result.get("bajo").size());

        assertEquals("Localidad A", result.get("alto").get(0).getLocalidad());
        assertEquals("Localidad B", result.get("medio").get(0).getLocalidad());
        assertEquals("Localidad C", result.get("bajo").get(0).getLocalidad());
    }

    @Test
    void testGetLocalitiesByRiskLevel_EmptyLists() {
        when(mapService.getLocalitiesWithHeatmap()).thenReturn(Collections.emptyList());

        Map<String, List<LocalityDTO>> result = mapController.getLocalitiesByRiskLevel();

        assertNotNull(result);
        assertEquals(0, result.get("alto").size());
        assertEquals(0, result.get("medio").size());
        assertEquals(0, result.get("bajo").size());
    }

    @Test
    void testSimulateRealtimeData() {
        List<LocalityDTO> localities = createMockLocalities();
        when(mapService.getLocalitiesWithHeatmap()).thenReturn(localities);

        List<Map<String, Object>> result = mapController.simulateRealtimeData();

        assertNotNull(result);
        assertEquals(5, result.size());

        Map<String, Object> firstEvent = result.get(0);
        assertTrue(firstEvent.containsKey("id"));
        assertTrue(firstEvent.containsKey("tipo"));
        assertTrue(firstEvent.containsKey("localidad"));
        assertTrue(firstEvent.containsKey("latitud"));
        assertTrue(firstEvent.containsKey("longitud"));
        assertTrue(firstEvent.containsKey("timestamp"));
        assertTrue(firstEvent.containsKey("severidad"));

        assertInstanceOf(String.class, firstEvent.get("id"));
        assertInstanceOf(String.class, firstEvent.get("tipo"));
        assertInstanceOf(String.class, firstEvent.get("localidad"));
        assertInstanceOf(Double.class, firstEvent.get("latitud"));
        assertInstanceOf(Double.class, firstEvent.get("longitud"));
        assertInstanceOf(Date.class, firstEvent.get("timestamp"));
        assertInstanceOf(Integer.class, firstEvent.get("severidad"));

        int severidad = (Integer) firstEvent.get("severidad");
        assertTrue(severidad >= 1 && severidad <= 3);
    }

    @Test
    void testSimulateRealtimeData_WithEmptyLocalities() {
        when(mapService.getLocalitiesWithHeatmap()).thenReturn(Collections.emptyList());

        assertThrows(IllegalArgumentException.class,
                () -> mapController.simulateRealtimeData());
    }
}