package com.pao.proiect.magazin.model;

import java.util.Objects;

public class Categorie {
    private int id;
    private String nume;
    private String descriere;

    public Categorie(int id, String nume, String descriere) {
        this.id = id;
        this.nume = nume;
        this.descriere = descriere;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getDescriere() {
        return descriere;
    }

    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }

    @Override
    public String toString() {
        return "Categorie{id=" + id + ", nume='" + nume + "', descriere='" + descriere + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Categorie categorie = (Categorie) o;
        return id == categorie.id && Objects.equals(nume, categorie.nume);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nume);
    }
}
