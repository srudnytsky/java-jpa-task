package com.example.service;

import com.example.entity.Client;
import com.example.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.Optional;

public class ClientCrudService {

    private final EntityManagerFactory emf;

    public ClientCrudService() {
        this.emf = HibernateUtil.getEntityManagerFactory();
    }

    // constructor injection for testing
    public ClientCrudService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public Client create(String name) {
        validateName(name);
        Client client = new Client(name);
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(client);
            em.getTransaction().commit();
            return client;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException("Failed to create client: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public Optional<Client> findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return Optional.ofNullable(em.find(Client.class, id));
        } finally {
            em.close();
        }
    }

    public List<Client> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT c FROM Client c", Client.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Client update(Long id, String newName) {
        validateName(newName);
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Client client = em.find(Client.class, id);
            if (client == null) {
                throw new IllegalArgumentException("Client not found with id=" + id);
            }
            client.setName(newName);
            em.getTransaction().commit();
            return client;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException("Failed to update client: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Client client = em.find(Client.class, id);
            if (client != null) {
                em.remove(client);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException("Failed to delete client: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    private void validateName(String name) {
        if (name == null || name.trim().length() < 3 || name.trim().length() > 200) {
            throw new IllegalArgumentException("Client name must be between 3 and 200 characters.");
        }
    }
}
