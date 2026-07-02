package com.example.eventplanner;

import java.io.Serializable;

public class Event implements Serializable {
    private String name;
    private String date;
    private String location;
    private String about;
    private String reminder;
    private String imageUri; // Can be a resource ID string ("1") or a content URI string

    private int id; // Database ID

    public Event(String name, String date, String location, String about, String reminder, String imageUri) {
        this.name = name;
        this.date = date;
        this.location = location;
        this.about = about;
        this.reminder = reminder;
        this.imageUri = imageUri;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getAbout() {
        return about;
    }

    public void setAbout(String about) {
        this.about = about;
    }

    public String getReminder() {
        return reminder;
    }

    public void setReminder(String reminder) {
        this.reminder = reminder;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }
}
