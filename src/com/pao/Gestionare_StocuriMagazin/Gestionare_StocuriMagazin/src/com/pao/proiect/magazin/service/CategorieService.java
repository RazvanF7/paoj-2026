package com.pao.proiect.magazin.service;

import com.pao.proiect.magazin.model.Categorie;
import com.pao.proiect.magazin.repository.CategorieRepository;

import java.util.List;

public class CategorieService {
    private static CategorieService instance;
    private final CategorieRepository repository;

    private CategorieService() {
        this.repository = new CategorieRepository();
    }

    public static CategorieService getInstance() {
        if (instance == null) {
            instance = new CategorieService();
        }
        return instance;
    }

    public void adaugaCategorie(Categorie categorie) {
        if (categorie == null) {
            System.out.println("eroare: categoria nu poate fi null.");
            return;
        }
        repository.save(categorie);
    }

    public void stergeCategorie(int id) {
        repository.delete(id);
    }

    public Categorie cautaCategorieDupaId(int id) {
        return repository.findById(id).orElse(null);
    }

    public Categorie cautaCategorieDupaNume(String nume) {
        if (nume == null) return null;
        for (Categorie c : repository.findAll()) {
            if (nume.equalsIgnoreCase(c.getNume())) return c;
        }
        return null;
    }

    public List<Categorie> listeazaToateCategoriile() {
        return repository.findAll();
    }
}
