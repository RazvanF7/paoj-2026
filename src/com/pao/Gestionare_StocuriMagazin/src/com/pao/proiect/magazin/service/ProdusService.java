package com.pao.proiect.magazin.service;

import com.pao.proiect.magazin.exception.ProdusNegasitException;
import com.pao.proiect.magazin.exception.StocInsuficientException;
import com.pao.proiect.magazin.model.CodProdus;
import com.pao.proiect.magazin.model.Produs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

public class ProdusService {
    private static ProdusService instance;
    private final List<Produs> produse;

    private ProdusService() {
        this.produse = new ArrayList<>();
    }

    public static ProdusService getInstance() {
        if (instance == null) {
            instance = new ProdusService();
        }
        return instance;
    }

    public void adaugaProdus(Produs produs) {
        if (produs == null) {
            System.out.println("Eroare: produsul nu poate fi null.");
            return;
        }
        produse.add(produs);
    }

    public void stergeProdus(CodProdus cod) throws ProdusNegasitException {
        if (cod == null) {
            throw new ProdusNegasitException("Codul produsului nu poate fi null.");
        }
        boolean sters = produse.removeIf(p -> p.getCodProdus().equals(cod));
        if (!sters) {
            throw new ProdusNegasitException("Produsul cu codul " + cod + " nu a fost gasit.");
        }
    }

    public Produs cautaProduseDupaNume(String nume) throws ProdusNegasitException {
        if (nume == null) {
            throw new ProdusNegasitException("Numele produsului nu poate fi null.");
        }
        for (Produs p : produse) {
            if (nume.equalsIgnoreCase(p.getNume())) {
                return p;
            }
        }
        throw new ProdusNegasitException("Produsul cu numele '" + nume + "' nu a fost gasit.");
    }

    public Produs cautaProdusDupaCod(CodProdus cod) throws ProdusNegasitException {
        if (cod == null) {
            throw new ProdusNegasitException("Codul produsului nu poate fi null.");
        }
        for (Produs p : produse) {
            if (p.getCodProdus().equals(cod)) {
                return p;
            }
        }
        throw new ProdusNegasitException("Produsul cu codul " + cod + " nu a fost gasit.");
    }

    public List<Produs> cautaProduseDupaCategorie(String numeCategorie) {
        List<Produs> rezultat = new ArrayList<>();
        if (numeCategorie == null) {
            return rezultat;
        }
        for (Produs p : produse) {
            if (numeCategorie.equalsIgnoreCase(p.getCategorie().getNume())) {
                rezultat.add(p);
            }
        }
        return rezultat;
    }

    public TreeSet<Produs> listeazaProduseSortateDupaPret() {
        TreeSet<Produs> sortate = new TreeSet<>();
        sortate.addAll(produse);
        return sortate;
    }

    public void actualizeazaStoc(CodProdus cod, int cantitate)
            throws ProdusNegasitException, StocInsuficientException {
        Produs produs = cautaProdusDupaCod(cod);
        int stocNou = produs.getStoc() + cantitate;
        if (stocNou < 0) {
            throw new StocInsuficientException(
                    "Stoc insuficient pentru produsul '" + produs.getNume()
                            + "'. Stoc curent: " + produs.getStoc()
                            + ", modificare ceruta: " + cantitate);
        }
        produs.setStoc(stocNou);
    }

    public Map<String, List<Produs>> grupeazaProdusePeCategorie() {
        Map<String, List<Produs>> grupate = new HashMap<>();
        for (Produs p : produse) {
            String numeCategorie = p.getCategorie().getNume();
            grupate.computeIfAbsent(numeCategorie, k -> new ArrayList<>()).add(p);
        }
        return grupate;
    }

    public List<Produs> listeazaToateProdusele() {
        return new ArrayList<>(produse);
    }
}
