package com.example.canteen.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "canteen_seed_history")
public class DemoSeedState {
    @Id
    private String id;

    protected DemoSeedState() { }

    public DemoSeedState(String id) { this.id = id; }
}
