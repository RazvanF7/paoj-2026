package com.pao.proiect.magazin.model;

public class ItemComanda {
    private Produs produs;
    private int cantitate;

    public ItemComanda(Produs produs, int cantitate) {
        this.produs = produs;
        this.cantitate = cantitate;
    }

    public Produs getProdus() {
        return produs;
    }

    public void setProdus(Produs produs) {
        this.produs = produs;
    }

    public int getCantitate() {
        return cantitate;
    }

    public void setCantitate(int cantitate) {
        this.cantitate = cantitate;
    }

    @Override
    public String toString() {
        return "ItemComanda{produs='" + produs.getNume() + "', cantitate=" + cantitate + "}";
    }
}
