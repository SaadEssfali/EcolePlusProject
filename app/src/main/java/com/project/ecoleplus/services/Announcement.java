package com.project.ecoleplus.services;

public class Announcement {
    private final String titre;
    private final String text;

    public Announcement(String titre, String text) {
        this.titre = titre;
        this.text = text;
    }

    public String getTitre() {
        return titre;
    }

    public String getText() {
        return text;
    }
}
