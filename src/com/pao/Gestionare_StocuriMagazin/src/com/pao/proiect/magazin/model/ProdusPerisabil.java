package com.pao.proiect.magazin.model;

import java.time.LocalDate;

public class ProdusPerisabil extends Produs {
    private LocalDate dataExpirare;

    public ProdusPerisabil(CodProdus codProdus, String nume, double pret, int stoc,
                           Categorie categorie, LocalDate dataExpirare) {
        super(codProdus, nume, pret, stoc, categorie);
        this.dataExpirare = dataExpirare;
    }

    public LocalDate getDataExpirare() {
        return dataExpirare;
    }

    public void setDataExpirare(LocalDate dataExpirare) {
        this.dataExpirare = dataExpirare;
    }

    @Override
    public String getDescriereTip() {
        return "Perisabil - expira la " + dataExpirare;
    }
}
