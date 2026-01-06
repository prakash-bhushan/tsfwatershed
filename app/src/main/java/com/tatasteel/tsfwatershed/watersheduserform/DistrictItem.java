package com.tatasteel.tsfwatershed.watersheduserform;

public class DistrictItem {
    private int id;
    private String name;

    public DistrictItem(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }

    public String getName() { return name; }

    @Override
    public String toString() {
        return name; // Spinner will show this
    }
}
