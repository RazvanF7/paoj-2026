package com.pao.proiect.magazin.service;

import com.pao.proiect.magazin.model.Furnizor;
import com.pao.proiect.magazin.repository.FurnizorRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FurnizorService {
    private static FurnizorService instance;
    private final FurnizorRepository repository;

    private FurnizorService() {
        this.repository = new FurnizorRepository();
    }

    public static FurnizorService getInstance() {
        if (instance == null) {
            instance = new FurnizorService();
        }
        return instance;
    }

    public void adaugaFurnizor(Furnizor furnizor) {
        if (furnizor == null) {
            System.out.println("eroare: furnizorul nu poate fi null.");
            return;
        }
        repository.save(furnizor);
    }

    public void stergeFurnizor(int id) {
        repository.delete(id);
    }

    public Furnizor cautaFurnizorDupaId(int id) {
        return repository.findById(id).orElse(null);
    }

    public Furnizor cautaFurnizorDupaNume(String nume) {
        if (nume == null) return null;
        for (Furnizor f : repository.findAll()) {
            if (nume.equalsIgnoreCase(f.getNume())) return f;
        }
        return null;
    }

    public Set<Furnizor> listeazaTotiFurnizorii() {
        return new HashSet<>(repository.findAll());
    }
}
