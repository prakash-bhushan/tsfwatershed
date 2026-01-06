package com.tatasteel.tsfwatershed.watersheduserform;

public class SpinnerItem {
    private long id;
    private String name;

    public SpinnerItem(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return name; // This appears in the Spinner UI
    }
}

