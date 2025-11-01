package com.IAH.map_micro.controller;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LocalityDTOTest {

    @Test
    void testDefaultConstructor() {
        // When
        LocalityDTO locality = new LocalityDTO();

        // Then
        assertNull(locality.getLocalidad());
        assertEquals(0, locality.getCantidad());
        assertNull(locality.getNivel());
        assertNull(locality.getColor());
        assertNull(locality.getLatitud());
        assertNull(locality.getLongitud());
    }

    @Test
    void testParameterizedConstructor() {
        // When
        LocalityDTO locality = new LocalityDTO("Test Locality", 15, "medio", "#FFFF00", 40.7128, -74.0060);

        // Then
        assertEquals("Test Locality", locality.getLocalidad());
        assertEquals(15, locality.getCantidad());
        assertEquals("medio", locality.getNivel());
        assertEquals("#FFFF00", locality.getColor());
        assertEquals(40.7128, locality.getLatitud());
        assertEquals(-74.0060, locality.getLongitud());
    }

    @Test
    void testSettersAndGetters() {
        // Given
        LocalityDTO locality = new LocalityDTO();

        // When
        locality.setLocalidad("Nueva Localidad");
        locality.setCantidad(20);
        locality.setNivel("alto");
        locality.setColor("#FF0000");
        locality.setLatitud(34.0522);
        locality.setLongitud(-118.2437);

        // Then
        assertEquals("Nueva Localidad", locality.getLocalidad());
        assertEquals(20, locality.getCantidad());
        assertEquals("alto", locality.getNivel());
        assertEquals("#FF0000", locality.getColor());
        assertEquals(34.0522, locality.getLatitud());
        assertEquals(-118.2437, locality.getLongitud());
    }

    @Test
    void testEdgeCases() {
        // Test con valores límite
        LocalityDTO locality = new LocalityDTO("", 0, "", "", 0.0, 0.0);

        assertEquals("", locality.getLocalidad());
        assertEquals(0, locality.getCantidad());
        assertEquals("", locality.getNivel());
        assertEquals("", locality.getColor());
        assertEquals(0.0, locality.getLatitud());
        assertEquals(0.0, locality.getLongitud());
    }

    @Test
    void testNullSafety() {
        LocalityDTO locality = new LocalityDTO(null, 0, null, null, null, null);

        assertNull(locality.getLocalidad());
        assertNull(locality.getNivel());
        assertNull(locality.getColor());
        assertNull(locality.getLatitud());
        assertNull(locality.getLongitud());
    }
}