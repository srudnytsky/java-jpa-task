package com.example.entity;


import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "planet")
public class Planet {

    @Id
    @Column(name = "id", nullable = false, length = 50)
    private String id;

    @Column(name = "name", nullable = false, length = 500)
    private String name;

    @OneToMany(mappedBy = "fromPlanet", cascade = CascadeType.ALL)
    private List<Ticket> departingTickets = new ArrayList<>();

    @OneToMany(mappedBy = "toPlanet", cascade = CascadeType.ALL)
    private List<Ticket> arrivingTickets = new ArrayList<>();

    public Planet() {}

    public Planet(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<Ticket> getDepartingTickets() { return departingTickets; }
    public void setDepartingTickets(List<Ticket> departingTickets) { this.departingTickets = departingTickets; }

    public List<Ticket> getArrivingTickets() { return arrivingTickets; }
    public void setArrivingTickets(List<Ticket> arrivingTickets) { this.arrivingTickets = arrivingTickets; }

    @Override
    public String toString() {
        return "Planet{id='" + id + "', name='" + name + "'}";
    }
}
