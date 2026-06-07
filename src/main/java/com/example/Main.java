package com.example;

import com.example.entity.Client;
import com.example.entity.Planet;
import com.example.entity.Ticket;
import com.example.service.ClientCrudService;
import com.example.service.PlanetCrudService;
import com.example.service.TicketCrudService;
import com.example.util.HibernateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            ClientCrudService clientService   = new ClientCrudService();
            PlanetCrudService planetService   = new PlanetCrudService();
            TicketCrudService ticketService   = new TicketCrudService();

            log.info("=== CLIENT CRUD ===");

            Client newClient = clientService.create("Leonid Kadeniuk");
            log.info("Created: {}", newClient);

            List<Client> allClients = clientService.findAll();
            log.info("Total clients in DB: {}", allClients.size());

            clientService.update(newClient.getId(), "Leonid Kadeniuk Jr.");
            log.info("Updated client name: {}", clientService.findById(newClient.getId()));

            clientService.delete(newClient.getId());
            log.info("Deleted client id={}", newClient.getId());
            log.info("Clients after delete: {}", clientService.findAll().size());

            log.info("=== PLANET CRUD ===");

            Planet neptune = planetService.create("NEPTUNE", "Neptune");
            log.info("Created: {}", neptune);

            log.info("All planets: {}", planetService.findAll());

            planetService.update("NEPTUNE", "Neptune (ice giant)");
            log.info("Updated: {}", planetService.findById("NEPTUNE"));

            planetService.delete("NEPTUNE");
            log.info("Deleted planet NEPTUNE");

            log.info("=== TICKET CRUD ===");

            Ticket ticket = ticketService.create(1L, "EARTH", "MARS");
            log.info("Created ticket: {}", ticket);

            log.info("All tickets count: {}", ticketService.findAll().size());

            ticketService.update(ticket.getId(), null, "MARS", "VENUS");
            log.info("Updated ticket: {}", ticketService.findById(ticket.getId()));

            ticketService.delete(ticket.getId());
            log.info("Deleted ticket id={}", ticket.getId());

            log.info("=== VALIDATION ===");

            tryCreate(() -> clientService.create("AB"), "Client name too short");
            tryCreate(() -> ticketService.create(null, "EARTH", "MARS"), "Null clientId");
            tryCreate(() -> ticketService.create(1L, null, "MARS"), "Null fromPlanetId");
            tryCreate(() -> ticketService.create(999L, "EARTH", "MARS"), "Non-existent client");
            tryCreate(() -> ticketService.create(1L, "PLUTO", "MARS"), "Non-existent planet");
            tryCreate(() -> planetService.create("mars", "Mars lowercase"), "Invalid planet id format");

        } finally {
            HibernateUtil.close();
        }
    }

    private static void tryCreate(Runnable action, String scenario) {
        try {
            action.run();
            log.warn("SCENARIO '{}' — should have thrown but did not!", scenario);
        } catch (IllegalArgumentException e) {
            log.info("SCENARIO '{}' — correctly rejected: {}", scenario, e.getMessage());
        }
    }
}
