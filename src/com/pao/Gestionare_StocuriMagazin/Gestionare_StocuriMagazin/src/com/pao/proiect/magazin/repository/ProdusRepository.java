package com.pao.proiect.magazin.repository;

import com.pao.proiect.magazin.model.*;
import com.pao.proiect.magazin.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProdusRepository implements Repository<Produs, Integer> {

    private final Connection connection;

    public ProdusRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Produs produs) {
        String sql = "INSERT INTO produs (cod_prefix, cod_numar, nume, pret, stoc, categorie_id, tip, data_expirare, material) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, produs.getCodProdus().getPrefix());
            ps.setInt(2, produs.getCodProdus().getNumar());
            ps.setString(3, produs.getNume());
            ps.setDouble(4, produs.getPret());
            ps.setInt(5, produs.getStoc());
            ps.setInt(6, produs.getCategorie().getId());
            if (produs instanceof ProdusPerisabil) {
                ps.setString(7, "perisabil");
                ps.setString(8, ((ProdusPerisabil) produs).getDataExpirare().toString());
                ps.setNull(9, Types.VARCHAR);
            } else {
                ps.setString(7, "neperisabil");
                ps.setNull(8, Types.DATE);
                ps.setString(9, ((ProdusNeperisabil) produs).getMaterial());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public Optional<Produs> findById(Integer id) {
        String sql = "SELECT p.*, c.nume AS cat_nume, c.descriere AS cat_descriere FROM produs p JOIN categorie c ON p.categorie_id = c.id WHERE p.id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<Produs> findByCod(String prefix, int numar) {
        String sql = "SELECT p.*, c.nume AS cat_nume, c.descriere AS cat_descriere FROM produs p JOIN categorie c ON p.categorie_id = c.id WHERE p.cod_prefix = ? AND p.cod_numar = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, prefix);
            ps.setInt(2, numar);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<Produs> findByNume(String nume) {
        String sql = "SELECT p.*, c.nume AS cat_nume, c.descriere AS cat_descriere FROM produs p JOIN categorie c ON p.categorie_id = c.id WHERE LOWER(p.nume) = LOWER(?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nume);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return Optional.empty();
    }

    public List<Produs> findByCategorie(String numeCategorie) {
        String sql = "SELECT p.*, c.nume AS cat_nume, c.descriere AS cat_descriere FROM produs p JOIN categorie c ON p.categorie_id = c.id WHERE LOWER(c.nume) = LOWER(?)";
        List<Produs> lista = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, numeCategorie);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public List<Produs> findAll() {
        String sql = "SELECT p.*, c.nume AS cat_nume, c.descriere AS cat_descriere FROM produs p JOIN categorie c ON p.categorie_id = c.id";
        List<Produs> lista = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return lista;
    }

    public List<Produs> findAllSortedByPret() {
        String sql = "SELECT p.*, c.nume AS cat_nume, c.descriere AS cat_descriere FROM produs p JOIN categorie c ON p.categorie_id = c.id ORDER BY p.pret ASC";
        List<Produs> lista = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void update(Produs produs) {
        String sql = "UPDATE produs SET nume = ?, pret = ?, stoc = ?, categorie_id = ?, data_expirare = ?, material = ? WHERE cod_prefix = ? AND cod_numar = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, produs.getNume());
            ps.setDouble(2, produs.getPret());
            ps.setInt(3, produs.getStoc());
            ps.setInt(4, produs.getCategorie().getId());
            if (produs instanceof ProdusPerisabil) {
                ps.setString(5, ((ProdusPerisabil) produs).getDataExpirare().toString());
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setNull(5, Types.DATE);
                ps.setString(6, ((ProdusNeperisabil) produs).getMaterial());
            }
            ps.setString(7, produs.getCodProdus().getPrefix());
            ps.setInt(8, produs.getCodProdus().getNumar());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM produs WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public void deleteByCod(String prefix, int numar) {
        String sql = "DELETE FROM produs WHERE cod_prefix = ? AND cod_numar = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, prefix);
            ps.setInt(2, numar);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public void updateStoc(String prefix, int numar, int stocNou) {
        String sql = "UPDATE produs SET stoc = ? WHERE cod_prefix = ? AND cod_numar = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, stocNou);
            ps.setString(2, prefix);
            ps.setInt(3, numar);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    // join query: top 5 produse dupa stoc cu categoria
    public List<String> top5ProduseCuCategorie() {
        String sql = "SELECT p.nume, p.stoc, c.nume AS cat_nume FROM produs p JOIN categorie c ON p.categorie_id = c.id ORDER BY p.stoc DESC LIMIT 5";
        List<String> rez = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rez.add(rs.getString("nume") + " | stoc: " + rs.getInt("stoc") + " | categorie: " + rs.getString("cat_nume"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return rez;
    }

    // join query: nr produse si stoc total per categorie
    public List<String> produsePeCategorieCount() {
        String sql = "SELECT c.nume AS cat_nume, COUNT(p.id) AS nr_produse, COALESCE(SUM(p.stoc),0) AS stoc_total FROM categorie c LEFT JOIN produs p ON c.id = p.categorie_id GROUP BY c.id, c.nume ORDER BY nr_produse DESC";
        List<String> rez = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rez.add("categorie: " + rs.getString("cat_nume") + " | nr produse: " + rs.getInt("nr_produse") + " | stoc total: " + rs.getInt("stoc_total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return rez;
    }

    private Produs mapRow(ResultSet rs) throws SQLException {
        Categorie cat = new Categorie(rs.getInt("categorie_id"), rs.getString("cat_nume"), rs.getString("cat_descriere"));
        CodProdus cod = new CodProdus(rs.getString("cod_prefix"), rs.getInt("cod_numar"));
        String tip = rs.getString("tip");
        if ("perisabil".equals(tip)) {
            String dataStr = rs.getString("data_expirare");
            LocalDate dataExp = dataStr != null ? LocalDate.parse(dataStr) : null;
            return new ProdusPerisabil(cod, rs.getString("nume"), rs.getDouble("pret"), rs.getInt("stoc"), cat, dataExp);
        } else {
            return new ProdusNeperisabil(cod, rs.getString("nume"), rs.getDouble("pret"), rs.getInt("stoc"), cat, rs.getString("material"));
        }
    }
}
