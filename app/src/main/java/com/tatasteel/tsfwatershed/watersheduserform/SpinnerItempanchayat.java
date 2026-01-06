package com.tatasteel.tsfwatershed.watersheduserform;

public class SpinnerItempanchayat {
    private long id;
    private String name;

    public SpinnerItempanchayat(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name; // for spinner display
    }

}
