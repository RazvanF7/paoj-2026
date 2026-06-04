package com.pao.proiect.magazin.service;

import com.pao.proiect.magazin.exception.ProdusNegasitException;
import com.pao.proiect.magazin.exception.StocInsuficientException;
import com.pao.proiect.magazin.model.CodProdus;
import com.pao.proiect.magazin.model.Produs;
import com.pao.proiect.magazin.repository.ProdusRepository;

import java.util.*;

public class ProdusService {
    private static ProdusService instance;
    private final ProdusRepository repository;

    private ProdusService() {
        this.repository = new ProdusRepository();
    }

    public static ProdusService getInstance() {
        if (instance == null) {
            instance = new ProdusService();
        }
        return instance;
    }

    public void adaugaProdus(Produs produs) {
        if (produs == null) {
            System.out.println("eroare: produsul nu poate fi null.");
            return;
        }
        repository.save(produs);
    }

    public void stergeProdus(CodProdus cod) throws ProdusNegasitException {
        if (cod == null) throw new ProdusNegasitException("codul produsului nu poate fi null.");
        Optional<Produs> opt = repository.findByCod(cod.getPrefix(), cod.getNumar());
        if (opt.isEmpty()) throw new ProdusNegasitException("produsul cu codul " + cod + " nu a fost gasit.");
        repository.deleteByCod(cod.getPrefix(), cod.getNumar());
    }

    public Produs cautaProduseDupaNume(String nume) throws ProdusNegasitException {
        if (nume == null) throw new ProdusNegasitException("numele produsului nu poate fi null.");
        return repository.findByNume(nume)
                .orElseThrow(() -> new ProdusNegasitException("produsul cu numele '" + nume + "' nu a fost gasit."));
    }

    public Produs cautaProdusDupaCod(CodProdus cod) throws ProdusNegasitException {
        if (cod == null) throw new ProdusNegasitException("codul produsului nu poate fi null.");
        return repository.findByCod(cod.getPrefix(), cod.getNumar())
                .orElseThrow(() -> new ProdusNegasitException("produsul cu codul " + cod + " nu a fost gasit."));
    }

    public List<Produs> cautaProduseDupaCategorie(String numeCategorie) {
        if (numeCategorie == null) return new ArrayList<>();
        return repository.findByCategorie(numeCategorie);
    }

    public TreeSet<Produs> listeazaProduseSortateDupaPret() {
        TreeSet<Produs> sortate = new TreeSet<>();
        sortate.addAll(repository.findAllSortedByPret());
        return sortate;
    }

    public void actualizeazaStoc(CodProdus cod, int cantitate) throws ProdusNegasitException, StocInsuficientException {
        Produs produs = cautaProdusDupaCod(cod);
        int stocNou = produs.getStoc() + cantitate;
        if (stocNou < 0) {
            throw new StocInsuficientException("stoc insuficient pentru '" + produs.getNume() + "'. stoc curent: " + produs.getStoc() + ", modificare: " + cantitate);
        }
        repository.updateStoc(cod.getPrefix(), cod.getNumar(), stocNou);
    }

    public Map<String, List<Produs>> grupeazaProdusePeCategorie() {
        Map<String, List<Produs>> grupate = new HashMap<>();
        for (Produs p : repository.findAll()) {
            grupate.computeIfAbsent(p.getCategorie().getNume(), k -> new ArrayList<>()).add(p);
        }
        return grupate;
    }

    public List<Produs> listeazaToateProdusele() {
        return repository.findAll();
    }

    // join: top 5 produse cu categoria
    public List<String> top5ProduseCuCategorie() {
        return repository.top5ProduseCuCategorie();
    }

    // join: nr produse per categorie
    public List<String> produsePeCategorieCount() {
        return repository.produsePeCategorieCount();
    }
}
