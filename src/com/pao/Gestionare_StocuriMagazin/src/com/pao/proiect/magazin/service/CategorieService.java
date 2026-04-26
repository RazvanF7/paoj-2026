package com.pao.proiect.magazin.service;

import com.pao.proiect.magazin.model.Categorie;

import java.util.ArrayList;
import java.util.List;

public class CategorieService {
    private static CategorieService instance;
    private final List<Categorie> categorii;

    private CategorieService() {
        this.categorii = new ArrayList<>();
    }

    public static CategorieService getInstance() {
        if (instance == null) {
            instance = new CategorieService();
        }
        return instance;
    }

    public void adaugaCategorie(Categorie categorie) {
        if (categorie == null) {
            System.out.println("Eroare: categoria nu poate fi null.");
            return;
        }
        categorii.add(categorie);
    }

    public void stergeCategorie(int id) {
        categorii.removeIf(c -> c.getId() == id);
    }

    public Categorie cautaCategorieDupaId(int id) {
        for (Categorie c : categorii) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    public Categorie cautaCategorieDupaNume(String nume) {
        if (nume == null) {
            return null;
        }
        for (Categorie c : categorii) {
            if (nume.equalsIgnoreCase(c.getNume())) {
                return c;
            }
        }
        return null;
    }

    public List<Categorie> listeazaToateCategoriile() {
        return new ArrayList<>(categorii);
    }
}
