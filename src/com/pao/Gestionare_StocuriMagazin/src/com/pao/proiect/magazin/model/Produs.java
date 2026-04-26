package com.pao.proiect.magazin.model;

import java.util.Objects;

public abstract class Produs implements Comparable<Produs> {
    private CodProdus codProdus;
    private String nume;
    private double pret;
    private int stoc;
    private Categorie categorie;

    public Produs(CodProdus codProdus, String nume, double pret, int stoc, Categorie categorie) {
        this.codProdus = codProdus;
        this.nume = nume;
        this.pret = pret;
        this.stoc = stoc;
        this.categorie = categorie;
    }

    public abstract String getDescriereTip();

    public CodProdus getCodProdus() {
        return codProdus;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public double getPret() {
        return pret;
    }

    public void setPret(double pret) {
        this.pret = pret;
    }

    public int getStoc() {
        return stoc;
    }

    public void setStoc(int stoc) {
        this.stoc = stoc;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    @Override
    public int compareTo(Produs other) {
        return Double.compare(this.pret, other.pret);
    }

    @Override
    public String toString() {
        return "Produs{cod=" + codProdus + ", nume='" + nume + "', pret=" + pret
                + ", stoc=" + stoc + ", categorie='" + categorie.getNume()
                + "', tip=" + getDescriereTip() + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Produs produs = (Produs) o;
        return Objects.equals(codProdus, produs.codProdus);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codProdus);
    }
}
