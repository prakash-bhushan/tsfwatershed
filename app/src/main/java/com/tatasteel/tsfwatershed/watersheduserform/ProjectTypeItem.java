package com.tatasteel.tsfwatershed.watersheduserform;

public class ProjectTypeItem {
    private int id;
    private String name;

    public ProjectTypeItem(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }

    public String getName() { return name; }

    @Override
    public String toString() {
        return name;  // This is what will be shown in the Spinner
    }
}
