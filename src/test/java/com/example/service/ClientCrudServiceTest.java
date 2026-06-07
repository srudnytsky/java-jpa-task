package com.example.service;

import com.example.entity.Client;
import com.example.util.HibernateUtil;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ClientCrudServiceTest {

    private static ClientCrudService service;

    @BeforeAll
    static void setUp() {
        service = new ClientCrudService(HibernateUtil.getEntityManagerFactory());
    }

    @AfterAll
    static void tearDown() {
        // EntityManagerFactory is shared — do not close here
    }

    @Test
    @Order(1)
    void createClient_validName_success() {
        Client client = service.create("Test User");
        assertNotNull(client.getId());
        assertEquals("Test User", client.getName());
    }

    @Test
    @Order(2)
    void createClient_nameTooShort_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.create("AB"));
    }

    @Test
    @Order(3)
    void createClient_nullName_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.create(null));
    }

    @Test
    @Order(4)
    void createClient_nameTooLong_throws() {
        String longName = "A".repeat(201);
        assertThrows(IllegalArgumentException.class, () -> service.create(longName));
    }

    @Test
    @Order(5)
    void findAll_returnsAtLeastSeedData() {
        List<Client> clients = service.findAll();
        assertFalse(clients.isEmpty(), "Should have at least the seeded clients");
    }

    @Test
    @Order(6)
    void findById_existingId_returnsClient() {
        Client created = service.create("Find Me");
        Optional<Client> found = service.findById(created.getId());
        assertTrue(found.isPresent());
        assertEquals("Find Me", found.get().getName());
    }

    @Test
    @Order(7)
    void findById_nonExistingId_returnsEmpty() {
        Optional<Client> found = service.findById(99999L);
        assertTrue(found.isEmpty());
    }

    @Test
    @Order(8)
    void updateClient_validName_success() {
        Client created = service.create("Old Name");
        service.update(created.getId(), "New Name");
        Optional<Client> updated = service.findById(created.getId());
        assertTrue(updated.isPresent());
        assertEquals("New Name", updated.get().getName());
    }

    @Test
    @Order(9)
    void deleteClient_existingId_removesClient() {
        Client created = service.create("To Delete");
        Long id = created.getId();
        service.delete(id);
        assertTrue(service.findById(id).isEmpty());
    }

    @Test
    @Order(10)
    void deleteClient_nonExistingId_noException() {
        assertDoesNotThrow(() -> service.delete(99999L));
    }
}