package com.project.ecoleplus.services;

public class AbsenceModel {
    private String date ;
    private String matiere ;
    private boolean justifie ;

    public AbsenceModel(){}

    public AbsenceModel(String date, String matiere, boolean justifie) {
        this.date = date;
        this.matiere = matiere;
        this.justifie = justifie;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getMatiere() {
        return matiere;
    }

    public void setMatiere(String matiere) {
        this.matiere = matiere;
    }

    public boolean isJustifie() {
        return justifie;
    }

    public void setJustifie(boolean justifie) {
        this.justifie = justifie;
    }
}
