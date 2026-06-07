package com.example.service;

import com.example.entity.Client;
import com.example.entity.Planet;
import com.example.entity.Ticket;
import com.example.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class TicketCrudService {

    private final EntityManagerFactory emf;

    public TicketCrudService() {
        this.emf = HibernateUtil.getEntityManagerFactory();
    }

    public TicketCrudService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public Ticket create(Long clientId, String fromPlanetId, String toPlanetId) {
        if (clientId == null) {
            throw new IllegalArgumentException("clientId must not be null.");
        }
        if (fromPlanetId == null) {
            throw new IllegalArgumentException("fromPlanetId must not be null.");
        }
        if (toPlanetId == null) {
            throw new IllegalArgumentException("toPlanetId must not be null.");
        }

        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Client client = em.find(Client.class, clientId);
            if (client == null) {
                throw new IllegalArgumentException("Client not found with id=" + clientId);
            }

            Planet fromPlanet = em.find(Planet.class, fromPlanetId);
            if (fromPlanet == null) {
                throw new IllegalArgumentException("Planet not found with id=" + fromPlanetId);
            }

            Planet toPlanet = em.find(Planet.class, toPlanetId);
            if (toPlanet == null) {
                throw new IllegalArgumentException("Planet not found with id=" + toPlanetId);
            }

            Ticket ticket = new Ticket(client, fromPlanet, toPlanet);
            em.persist(ticket);
            em.getTransaction().commit();
            return ticket;
        } catch (IllegalArgumentException e) {
            em.getTransaction().rollback();
            throw e;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException("Failed to create ticket: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public Optional<Ticket> findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return Optional.ofNullable(em.find(Ticket.class, id));
        } finally {
            em.close();
        }
    }

    public List<Ticket> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT t FROM Ticket t " +
                                    "JOIN FETCH t.client " +
                                    "JOIN FETCH t.fromPlanet " +
                                    "JOIN FETCH t.toPlanet", Ticket.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Ticket> findByClientId(Long clientId) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT t FROM Ticket t " +
                                    "JOIN FETCH t.client c " +
                                    "JOIN FETCH t.fromPlanet " +
                                    "JOIN FETCH t.toPlanet " +
                                    "WHERE c.id = :clientId", Ticket.class)
                    .setParameter("clientId", clientId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Ticket update(Long ticketId, Long newClientId, String newFromPlanetId, String newToPlanetId) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Ticket ticket = em.find(Ticket.class, ticketId);
            if (ticket == null) {
                throw new IllegalArgumentException("Ticket not found with id=" + ticketId);
            }

            if (newClientId != null) {
                Client client = em.find(Client.class, newClientId);
                if (client == null) {
                    throw new IllegalArgumentException("Client not found with id=" + newClientId);
                }
                ticket.setClient(client);
            }

            if (newFromPlanetId != null) {
                Planet fromPlanet = em.find(Planet.class, newFromPlanetId);
                if (fromPlanet == null) {
                    throw new IllegalArgumentException("Planet not found with id=" + newFromPlanetId);
                }
                ticket.setFromPlanet(fromPlanet);
            }

            if (newToPlanetId != null) {
                Planet toPlanet = em.find(Planet.class, newToPlanetId);
                if (toPlanet == null) {
                    throw new IllegalArgumentException("Planet not found with id=" + newToPlanetId);
                }
                ticket.setToPlanet(toPlanet);
            }

            ticket.setCreatedAt(LocalDateTime.now());
            em.getTransaction().commit();
            return ticket;
        } catch (IllegalArgumentException e) {
            em.getTransaction().rollback();
            throw e;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException("Failed to update ticket: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Ticket ticket = em.find(Ticket.class, id);
            if (ticket != null) {
                em.remove(ticket);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException("Failed to delete ticket: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}
