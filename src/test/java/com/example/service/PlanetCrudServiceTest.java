package com.example.service;

import com.example.entity.Planet;
import com.example.util.HibernateUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PlanetCrudServiceTest {

    private static PlanetCrudService service;

    @BeforeAll
    static void setUp() {
        service = new PlanetCrudService(HibernateUtil.getEntityManagerFactory());
    }

    @Test
    @Order(1)
    void createPlanet_valid_success() {
        Planet planet = service.create("PLUTO", "Pluto");
        assertEquals("PLUTO", planet.getId());
        assertEquals("Pluto", planet.getName());
    }

    @Test
    @Order(2)
    void createPlanet_lowercaseId_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.create("mars", "Mars"));
    }

    @Test
    @Order(3)
    void createPlanet_idWithSpecialChars_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.create("MAR-S", "Mars"));
    }

    @Test
    @Order(4)
    void createPlanet_nullId_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.create(null, "Mars"));
    }

    @Test
    @Order(5)
    void createPlanet_emptyName_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.create("NEWPL", ""));
    }

    @Test
    @Order(6)
    void findAll_containsSeededPlanets() {
        List<Planet> planets = service.findAll();
        assertFalse(planets.isEmpty());
    }

    @Test
    @Order(7)
    void findById_existingPlanet_found() {
        Optional<Planet> planet = service.findById("EARTH");
        assertTrue(planet.isPresent());
        assertEquals("Earth", planet.get().getName());
    }

    @Test
    @Order(8)
    void findById_nonExistent_empty() {
        assertTrue(service.findById("ZZZZ").isEmpty());
    }

    @Test
    @Order(9)
    void updatePlanet_validName_success() {
        service.update("PLUTO", "Pluto (dwarf planet)");
        Optional<Planet> updated = service.findById("PLUTO");
        assertTrue(updated.isPresent());
        assertEquals("Pluto (dwarf planet)", updated.get().getName());
    }

    @Test
    @Order(10)
    void deletePlanet_existingId_removed() {
        service.create("TEMP1", "Temporary");
        service.delete("TEMP1");
        assertTrue(service.findById("TEMP1").isEmpty());
    }

}