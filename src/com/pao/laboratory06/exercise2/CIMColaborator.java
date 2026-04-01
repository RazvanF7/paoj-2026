package com.pao.laboratory06.exercise2;

import java.util.Scanner;

public class CIMColaborator extends PersoanaFizica {
    private boolean bonus;

    @Override
    public void citeste(Scanner in) {
        this.nume = in.next();
        this.prenume = in.next();
        this.venitBrutLunar = in.nextDouble();
        if (in.hasNext()) {
            this.bonus = in.next().equalsIgnoreCase("DA");
        } else {
            this.bonus = false;
        }
    }

    @Override
    public String tipContract() {
        return TipColaborator.CIM.name();
    }

    @Override
    public boolean areBonus() {
        return bonus;
    }

    @Override
    public double calculeazaVenitNetAnual() {
        double baza = this.venitBrutLunar * 12 * 0.55;
        if (areBonus()) {
            baza += baza * 0.10;
        }
        return baza;
    }
}
