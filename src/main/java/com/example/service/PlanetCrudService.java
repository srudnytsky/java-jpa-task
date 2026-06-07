package com.example.service;

import com.example.entity.Planet;
import com.example.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class PlanetCrudService {

    private static final Pattern PLANET_ID_PATTERN = Pattern.compile("^[A-Z0-9]+$");

    private final EntityManagerFactory emf;

    public PlanetCrudService() {
        this.emf = HibernateUtil.getEntityManagerFactory();
    }

    public PlanetCrudService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public Planet create(String id, String name) {
        validateId(id);
        validateName(name);
        Planet planet = new Planet(id, name);
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(planet);
            em.getTransaction().commit();
            return planet;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException("Failed to create planet: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public Optional<Planet> findById(String id) {
        EntityManager em = emf.createEntityManager();
        try {
            return Optional.ofNullable(em.find(Planet.class, id));
        } finally {
            em.close();
        }
    }

    public List<Planet> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT p FROM Planet p", Planet.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Planet update(String id, String newName) {
        validateName(newName);
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Planet planet = em.find(Planet.class, id);
            if (planet == null) {
                throw new IllegalArgumentException("Planet not found with id=" + id);
            }
            planet.setName(newName);
            em.getTransaction().commit();
            return planet;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException("Failed to update planet: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public void delete(String id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Planet planet = em.find(Planet.class, id);
            if (planet != null) {
                em.remove(planet);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException("Failed to delete planet: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    private void validateId(String id) {
        if (id == null || id.isEmpty() || !PLANET_ID_PATTERN.matcher(id).matches()) {
            throw new IllegalArgumentException(
                    "Planet id must consist only of uppercase Latin letters and digits (e.g. MARS, VEN3).");
        }
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty() || name.trim().length() > 500) {
            throw new IllegalArgumentException("Planet name must be between 1 and 500 characters.");
        }
    }
}
