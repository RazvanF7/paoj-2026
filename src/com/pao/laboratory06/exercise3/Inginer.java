package com.pao.laboratory06.exercise3;

public class Inginer extends Angajat implements PlataOnline, Comparable<Inginer> {

    public Inginer(String nume, String prenume, String telefon, double salariu) {
        super(nume, prenume, telefon, salariu);
    }

    public double getSalariu() {
        return salariu;
    }

    @Override
    public int compareTo(Inginer altul) {
        if (this.nume == null && altul.nume == null) return 0;
        if (this.nume == null) return -1;
        if (altul.nume == null) return 1;
        return this.nume.compareTo(altul.nume);
    }

    @Override
    public void autentificare(String user, String parola) {
        if (user == null || user.isEmpty() || parola == null || parola.isEmpty()) {
            throw new IllegalArgumentException("User sau parola incorecte sau goale");
        }
        System.out.println("Autentificare inginer cu succes.");
    }

    @Override
    public double consultareSold() {
        return salariu;
    }

    @Override
    public boolean efectuarePlata(double suma) {
        if (suma <= 0) {
            throw new IllegalArgumentException("Suma invalida (<= 0)");
        }
        return salariu >= suma;
    }

    @Override
    public String toString() {
        return String.format("Inginer {nume='%s', prenume='%s', telefon='%s', salariu=%.2f}", 
                nume, prenume, telefon, salariu);
    }
}
