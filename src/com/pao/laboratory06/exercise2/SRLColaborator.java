package com.pao.laboratory06.exercise2;

import java.util.Scanner;

public class SRLColaborator extends PersoanaJuridica {
    private double cheltuieliLunare;

    @Override
    public void citeste(Scanner in) {
        this.nume = in.next();
        this.prenume = in.next();
        this.venitBrutLunar = in.nextDouble();
        this.cheltuieliLunare = in.nextDouble();
    }

    @Override
    public String tipContract() {
        return TipColaborator.SRL.name();
    }

    @Override
    public double calculeazaVenitNetAnual() {
        return (this.venitBrutLunar - this.cheltuieliLunare) * 12 * 0.84;
    }
}
