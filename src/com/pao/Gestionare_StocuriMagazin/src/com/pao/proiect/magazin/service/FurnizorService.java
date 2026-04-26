package com.pao.proiect.magazin.service;

import com.pao.proiect.magazin.model.Furnizor;

import java.util.HashSet;
import java.util.Set;

public class FurnizorService {
    private static FurnizorService instance;
    private final Set<Furnizor> furnizori;

    private FurnizorService() {
        this.furnizori = new HashSet<>();
    }

    public static FurnizorService getInstance() {
        if (instance == null) {
            instance = new FurnizorService();
        }
        return instance;
    }

    public void adaugaFurnizor(Furnizor furnizor) {
        if (furnizor == null) {
            System.out.println("Eroare: furnizorul nu poate fi null.");
            return;
        }
        furnizori.add(furnizor);
    }

    public void stergeFurnizor(int id) {
        furnizori.removeIf(f -> f.getId() == id);
    }

    public Furnizor cautaFurnizorDupaId(int id) {
        for (Furnizor f : furnizori) {
            if (f.getId() == id) {
                return f;
            }
        }
        return null;
    }

    public Furnizor cautaFurnizorDupaNume(String nume) {
        if (nume == null) {
            return null;
        }
        for (Furnizor f : furnizori) {
            if (nume.equalsIgnoreCase(f.getNume())) {
                return f;
            }
        }
        return null;
    }

    public Set<Furnizor> listeazaTotiFurnizorii() {
        return new HashSet<>(furnizori);
    }
}
