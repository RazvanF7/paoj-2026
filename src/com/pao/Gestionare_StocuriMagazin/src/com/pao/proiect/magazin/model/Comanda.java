package com.pao.proiect.magazin.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Comanda {
    private int id;
    private Furnizor furnizor;
    private List<ItemComanda> items;
    private LocalDate dataComanda;
    private boolean receptionata;

    public Comanda(int id, Furnizor furnizor, LocalDate dataComanda) {
        this.id = id;
        this.furnizor = furnizor;
        this.items = new ArrayList<>();
        this.dataComanda = dataComanda;
        this.receptionata = false;
    }

    public void adaugaItem(ItemComanda item) {
        if (item != null) {
            items.add(item);
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Furnizor getFurnizor() {
        return furnizor;
    }

    public void setFurnizor(Furnizor furnizor) {
        this.furnizor = furnizor;
    }

    public List<ItemComanda> getItems() {
        return items;
    }

    public LocalDate getDataComanda() {
        return dataComanda;
    }

    public void setDataComanda(LocalDate dataComanda) {
        this.dataComanda = dataComanda;
    }

    public boolean isReceptionata() {
        return receptionata;
    }

    public void setReceptionata(boolean receptionata) {
        this.receptionata = receptionata;
    }

    @Override
    public String toString() {
        return "Comanda{id=" + id + ", furnizor='" + furnizor.getNume()
                + "', data=" + dataComanda + ", items=" + items.size()
                + ", receptionata=" + receptionata + "}";
    }
}
