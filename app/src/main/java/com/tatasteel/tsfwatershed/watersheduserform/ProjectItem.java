package com.tatasteel.tsfwatershed.watersheduserform;

public class ProjectItem {
    private int id;
    private String name;

    public ProjectItem(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }

    public String getName() { return name; }

    @Override
    public String toString() {
        return name;  // Display name in Spinner
    }
}
