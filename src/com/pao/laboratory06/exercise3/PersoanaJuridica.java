package com.pao.laboratory06.exercise3;

import java.util.ArrayList;
import java.util.List;

public class PersoanaJuridica extends Persoana implements PlataOnlineSMS {
    private List<String> smsTrimise;

    public PersoanaJuridica(String nume, String prenume, String telefon) {
        super(nume, prenume, telefon);
        this.smsTrimise = new ArrayList<>();
    }

    @Override
    public void autentificare(String user, String parola) {
        if (user == null || user.isEmpty() || parola == null || parola.isEmpty()) {
            throw new IllegalArgumentException("User sau parola incorecte sau goale");
        }
        System.out.println("Autentificare PJ cu succes.");
    }

    @Override
    public double consultareSold() {
        return 127504.67;
    }

    @Override
    public boolean efectuarePlata(double suma) {
        if (suma <= 0) {
            throw new IllegalArgumentException("Suma invalida (<= 0)");
        }
        return consultareSold() >= suma;
    }

    @Override
    public boolean trimiteSMS(String mesaj) {
        if (mesaj == null || mesaj.isEmpty()) {
            return false;
        }
        if (this.telefon == null || this.telefon.isEmpty()) {
            return false;
        }
        smsTrimise.add(mesaj);
        return true;
    }

    public List<String> getSmsTrimise() {
        return smsTrimise; 
    }

    @Override
    public String toString() {
        return String.format("PersoanaJuridica {nume='%s', telefon='%s', totalSmsTrimise=%d}", 
                nume, telefon, smsTrimise.size());
    }
}
