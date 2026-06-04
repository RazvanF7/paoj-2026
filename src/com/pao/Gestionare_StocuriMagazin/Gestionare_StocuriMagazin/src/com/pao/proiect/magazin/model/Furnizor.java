package com.pao.proiect.magazin.model;

import java.util.Objects;

public class Furnizor {
    private int id;
    private String nume;
    private String email;
    private String telefon;

    public Furnizor(int id, String nume, String email, String telefon) {
        this.id = id;
        this.nume = nume;
        this.email = email;
        this.telefon = telefon;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    @Override
    public String toString() {
        return "Furnizor{id=" + id + ", nume='" + nume + "', email='" + email
                + "', telefon='" + telefon + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Furnizor furnizor = (Furnizor) o;
        return id == furnizor.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
