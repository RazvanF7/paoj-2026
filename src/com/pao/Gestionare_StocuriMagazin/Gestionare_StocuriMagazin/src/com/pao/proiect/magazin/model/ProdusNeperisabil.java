package com.pao.proiect.magazin.model;

public class ProdusNeperisabil extends Produs {
    private String material;

    public ProdusNeperisabil(CodProdus codProdus, String nume, double pret, int stoc,
                             Categorie categorie, String material) {
        super(codProdus, nume, pret, stoc, categorie);
        this.material = material;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    @Override
    public String getDescriereTip() {
        return "Neperisabil - material: " + material;
    }
}
