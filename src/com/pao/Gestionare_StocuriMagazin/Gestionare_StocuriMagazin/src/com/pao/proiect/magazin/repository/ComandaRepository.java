package com.pao.proiect.magazin.repository;

import com.pao.proiect.magazin.model.*;
import com.pao.proiect.magazin.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ComandaRepository implements Repository<Comanda, Integer> {

    private final Connection connection;

    public ComandaRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Comanda comanda) {
        String sql = "INSERT INTO comanda (id, furnizor_id, data_comanda, receptionata) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, comanda.getId());
            ps.setInt(2, comanda.getFurnizor().getId());
            ps.setString(3, comanda.getDataComanda().toString());
            ps.setInt(4, comanda.isReceptionata() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    // salveaza itemele unei comenzi in tabela item_comanda
    public void saveItems(Comanda comanda) {
        String sql = "INSERT INTO item_comanda (comanda_id, produs_id, cantitate) VALUES (?, (SELECT id FROM produs WHERE cod_prefix = ? AND cod_numar = ?), ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (ItemComanda item : comanda.getItems()) {
                ps.setInt(1, comanda.getId());
                ps.setString(2, item.getProdus().getCodProdus().getPrefix());
                ps.setInt(3, item.getProdus().getCodProdus().getNumar());
                ps.setInt(4, item.getCantitate());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public Optional<Comanda> findById(Integer id) {
        String sql = "SELECT co.*, f.nume AS f_nume, f.email AS f_email, f.telefon AS f_telefon FROM comanda co JOIN furnizor f ON co.furnizor_id = f.id WHERE co.id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Comanda c = mapRow(rs);
                    c.getItems().clear();
                    loadItems(c);
                    return Optional.of(c);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Comanda> findAll() {
        String sql = "SELECT co.*, f.nume AS f_nume, f.email AS f_email, f.telefon AS f_telefon FROM comanda co JOIN furnizor f ON co.furnizor_id = f.id";
        List<Comanda> lista = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Comanda c = mapRow(rs);
                loadItems(c);
                lista.add(c);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return lista;
    }

    // returneaza comenzile unui furnizor
    public List<Comanda> findByFurnizorId(int furnizorId) {
        String sql = "SELECT co.*, f.nume AS f_nume, f.email AS f_email, f.telefon AS f_telefon FROM comanda co JOIN furnizor f ON co.furnizor_id = f.id WHERE co.furnizor_id = ?";
        List<Comanda> lista = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, furnizorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Comanda c = mapRow(rs);
                    loadItems(c);
                    lista.add(c);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void update(Comanda comanda) {
        String sql = "UPDATE comanda SET furnizor_id = ?, data_comanda = ?, receptionata = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, comanda.getFurnizor().getId());
            ps.setString(2, comanda.getDataComanda().toString());
            ps.setInt(3, comanda.isReceptionata() ? 1 : 0);
            ps.setInt(4, comanda.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer id) {
        // sterge intai itemele, apoi comanda
        String sqlItems = "DELETE FROM item_comanda WHERE comanda_id = ?";
        String sqlComanda = "DELETE FROM comanda WHERE id = ?";
        try (PreparedStatement ps1 = connection.prepareStatement(sqlItems)) {
            ps1.setInt(1, id);
            ps1.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        try (PreparedStatement ps2 = connection.prepareStatement(sqlComanda)) {
            ps2.setInt(1, id);
            ps2.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    // join query: comenzile unui furnizor cu totalul calculat din produse
    public List<String> comenziCuTotal() {
        String sql = "SELECT co.id, f.nume AS f_nume, co.data_comanda, co.receptionata, " +
                "COALESCE(SUM(ic.cantitate * p.pret), 0) AS total " +
                "FROM comanda co " +
                "JOIN furnizor f ON co.furnizor_id = f.id " +
                "LEFT JOIN item_comanda ic ON co.id = ic.comanda_id " +
                "LEFT JOIN produs p ON ic.produs_id = p.id " +
                "GROUP BY co.id, f.nume, co.data_comanda, co.receptionata " +
                "ORDER BY co.data_comanda DESC";
        List<String> rez = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String status = rs.getInt("receptionata") == 1 ? "receptionata" : "in asteptare";
                rez.add("comanda #" + rs.getInt("id") + " | furnizor: " + rs.getString("f_nume") +
                        " | data: " + rs.getString("data_comanda") + " | total: " +
                        String.format("%.2f", rs.getDouble("total")) + " lei | " + status);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return rez;
    }

    // incarca itemele pentru o comanda
    private void loadItems(Comanda comanda) {
        String sql = "SELECT ic.cantitate, p.*, c.nume AS cat_nume, c.descriere AS cat_descriere " +
                "FROM item_comanda ic " +
                "JOIN produs p ON ic.produs_id = p.id " +
                "JOIN categorie c ON p.categorie_id = c.id " +
                "WHERE ic.comanda_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, comanda.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Categorie cat = new Categorie(rs.getInt("categorie_id"), rs.getString("cat_nume"), rs.getString("cat_descriere"));
                    CodProdus cod = new CodProdus(rs.getString("cod_prefix"), rs.getInt("cod_numar"));
                    Produs produs;
                    if ("perisabil".equals(rs.getString("tip"))) {
                        String d = rs.getString("data_expirare");
                        produs = new ProdusPerisabil(cod, rs.getString("nume"), rs.getDouble("pret"), rs.getInt("stoc"), cat, d != null ? LocalDate.parse(d) : null);
                    } else {
                        produs = new ProdusNeperisabil(cod, rs.getString("nume"), rs.getDouble("pret"), rs.getInt("stoc"), cat, rs.getString("material"));
                    }
                    comanda.adaugaItem(new ItemComanda(produs, rs.getInt("cantitate")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    private Comanda mapRow(ResultSet rs) throws SQLException {
        Furnizor f = new Furnizor(rs.getInt("furnizor_id"), rs.getString("f_nume"), rs.getString("f_email"), rs.getString("f_telefon"));
        Comanda c = new Comanda(rs.getInt("id"), f, LocalDate.parse(rs.getString("data_comanda")));
        c.setReceptionata(rs.getInt("receptionata") == 1);
        return c;
    }
}
