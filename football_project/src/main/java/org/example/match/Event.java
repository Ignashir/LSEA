package org.example.match;


public abstract class Event {
    protected String name;
    protected String date;

    public Event(String name, String date) {
        this.name = name;
        this.date = date;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

}
