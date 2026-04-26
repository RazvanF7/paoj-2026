package com.pao.proiect.magazin.service;

import com.pao.proiect.magazin.exception.ProdusNegasitException;
import com.pao.proiect.magazin.exception.StocInsuficientException;
import com.pao.proiect.magazin.model.Comanda;
import com.pao.proiect.magazin.model.ItemComanda;

import java.util.ArrayList;
import java.util.List;

public class ComandaService {
    private static ComandaService instance;
    private final List<Comanda> comenzi;

    private ComandaService() {
        this.comenzi = new ArrayList<>();
    }

    public static ComandaService getInstance() {
        if (instance == null) {
            instance = new ComandaService();
        }
        return instance;
    }

    public void plaseazaComanda(Comanda comanda) {
        if (comanda == null) {
            System.out.println("Eroare: comanda nu poate fi null.");
            return;
        }
        comenzi.add(comanda);
    }

    public void receptioneazaComanda(int idComanda)
            throws ProdusNegasitException, StocInsuficientException {
        Comanda comanda = cautaComandaDupaId(idComanda);
        if (comanda == null) {
            System.out.println("Eroare: comanda cu id-ul " + idComanda + " nu a fost gasita.");
            return;
        }
        if (comanda.isReceptionata()) {
            System.out.println("Comanda " + idComanda + " a fost deja receptionata.");
            return;
        }

        ProdusService produsService = ProdusService.getInstance();
        for (ItemComanda item : comanda.getItems()) {
            produsService.actualizeazaStoc(
                    item.getProdus().getCodProdus(),
                    item.getCantitate()
            );
        }
        comanda.setReceptionata(true);
    }

    public List<Comanda> istoricComenzi(int idFurnizor) {
        List<Comanda> rezultat = new ArrayList<>();
        for (Comanda c : comenzi) {
            if (c.getFurnizor().getId() == idFurnizor) {
                rezultat.add(c);
            }
        }
        return rezultat;
    }

    public Comanda cautaComandaDupaId(int id) {
        for (Comanda c : comenzi) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    public List<Comanda> listeazaToateComenzile() {
        return new ArrayList<>(comenzi);
    }
}
