package com.tatasteel.tsfwatershed.watersheduserform;

public class StateItem {
    private int id;
    private String name;

    public StateItem(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return name;  // Ensures Spinner displays the name
    }
}
