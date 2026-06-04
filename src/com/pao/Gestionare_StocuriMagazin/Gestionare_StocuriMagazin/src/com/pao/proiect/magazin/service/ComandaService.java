package com.pao.proiect.magazin.service;

import com.pao.proiect.magazin.exception.ProdusNegasitException;
import com.pao.proiect.magazin.exception.StocInsuficientException;
import com.pao.proiect.magazin.model.Comanda;
import com.pao.proiect.magazin.model.ItemComanda;
import com.pao.proiect.magazin.repository.ComandaRepository;
import com.pao.proiect.magazin.repository.ProdusRepository;
import com.pao.proiect.magazin.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ComandaService {
    private static ComandaService instance;
    private final ComandaRepository repository;

    private ComandaService() {
        this.repository = new ComandaRepository();
    }

    public static ComandaService getInstance() {
        if (instance == null) {
            instance = new ComandaService();
        }
        return instance;
    }

    // salveaza comanda si itemele in db
    public void plaseazaComanda(Comanda comanda) {
        if (comanda == null) {
            System.out.println("eroare: comanda nu poate fi null.");
            return;
        }
        repository.save(comanda);
        repository.saveItems(comanda);
    }

    // tranzactie jdbc: marcheaza comanda receptionata + actualizeaza stocurile
    public void receptioneazaComanda(int idComanda) throws ProdusNegasitException, StocInsuficientException {
        Comanda comanda = repository.findById(idComanda).orElse(null);
        if (comanda == null) {
            System.out.println("eroare: comanda cu id-ul " + idComanda + " nu a fost gasita.");
            return;
        }
        if (comanda.isReceptionata()) {
            System.out.println("comanda " + idComanda + " a fost deja receptionata.");
            return;
        }

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try {
            // tranzactie explicita: update comanda + update stocuri
            conn.setAutoCommit(false);
            try {
                comanda.setReceptionata(true);
                repository.update(comanda);

                ProdusRepository produsRepo = new ProdusRepository();
                for (ItemComanda item : comanda.getItems()) {
                    var codProdus = item.getProdus().getCodProdus();
                    var produsOpt = produsRepo.findByCod(codProdus.getPrefix(), codProdus.getNumar());
                    if (produsOpt.isEmpty()) {
                        throw new ProdusNegasitException("produsul " + codProdus + " nu exista.");
                    }
                    int stocNou = produsOpt.get().getStoc() + item.getCantitate();
                    produsRepo.updateStoc(codProdus.getPrefix(), codProdus.getNumar(), stocNou);
                }
                conn.commit();
            } catch (SQLException | ProdusNegasitException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("eroare tranzactie: " + e.getMessage(), e);
        }
    }

    public List<Comanda> istoricComenzi(int idFurnizor) {
        return repository.findByFurnizorId(idFurnizor);
    }

    public Comanda cautaComandaDupaId(int id) {
        return repository.findById(id).orElse(null);
    }

    public List<Comanda> listeazaToateComenzile() {
        return repository.findAll();
    }

    // join: comenzile cu totalul calculat
    public List<String> comenziCuTotal() {
        return repository.comenziCuTotal();
    }
}
