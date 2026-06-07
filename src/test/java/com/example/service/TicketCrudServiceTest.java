package com.example.service;

import com.example.entity.Ticket;
import com.example.util.HibernateUtil;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TicketCrudServiceTest {

    private static TicketCrudService service;

    @BeforeAll
    static void setUp() {
        service = new TicketCrudService(HibernateUtil.getEntityManagerFactory());
    }

    @Test
    @Order(1)
    void createTicket_validData_success() {
        Ticket ticket = service.create(1L, "EARTH", "MARS");
        assertNotNull(ticket.getId());
        assertNotNull(ticket.getCreatedAt());
    }

    @Test
    @Order(2)
    void createTicket_nullClientId_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create(null, "EARTH", "MARS"));
    }

    @Test
    @Order(3)
    void createTicket_nullFromPlanet_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create(1L, null, "MARS"));
    }

    @Test
    @Order(4)
    void createTicket_nullToPlanet_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create(1L, "EARTH", null));
    }

    @Test
    @Order(5)
    void createTicket_nonExistentClient_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.create(99999L, "EARTH", "MARS"));
        assertTrue(ex.getMessage().contains("Client not found"));
    }

    @Test
    @Order(6)
    void createTicket_nonExistentFromPlanet_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.create(1L, "PLUTO", "MARS"));
        assertTrue(ex.getMessage().contains("Planet not found"));
    }

    @Test
    @Order(7)
    void createTicket_nonExistentToPlanet_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.create(1L, "EARTH", "PLUTO"));
        assertTrue(ex.getMessage().contains("Planet not found"));
    }

    @Test
    @Order(8)
    void findAll_returnsAtLeastSeedData() {
        List<Ticket> tickets = service.findAll();
        assertFalse(tickets.isEmpty());
        // verify lazy associations are loaded (JOIN FETCH in query)
        assertNotNull(tickets.get(0).getClient());
        assertNotNull(tickets.get(0).getFromPlanet());
        assertNotNull(tickets.get(0).getToPlanet());
    }

    @Test
    @Order(9)
    void findById_existing_found() {
        Ticket ticket = service.create(2L, "VENUS", "JUPITER");
        Optional<Ticket> found = service.findById(ticket.getId());
        assertTrue(found.isPresent());
    }

    @Test
    @Order(10)
    void findByClientId_returnsMatchingTickets() {
        List<Ticket> tickets = service.findByClientId(1L);
        assertFalse(tickets.isEmpty());
        tickets.forEach(t -> assertEquals(1L, t.getClient().getId()));
    }

    @Test
    @Order(11)
    void updateTicket_changePlanets_success() {
        Ticket ticket = service.create(3L, "EARTH", "MARS");
        service.update(ticket.getId(), null, "SATURN", "VENUS");
        Optional<Ticket> updated = service.findById(ticket.getId());
        assertTrue(updated.isPresent());
    }

    @Test
    @Order(12)
    void deleteTicket_existingId_removed() {
        Ticket ticket = service.create(4L, "MARS", "SATURN");
        Long id = ticket.getId();
        service.delete(id);
        assertTrue(service.findById(id).isEmpty());
    }

}