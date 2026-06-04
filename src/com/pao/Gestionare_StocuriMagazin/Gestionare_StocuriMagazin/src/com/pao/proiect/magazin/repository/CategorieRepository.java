package com.pao.proiect.magazin.repository;

import com.pao.proiect.magazin.model.Categorie;
import com.pao.proiect.magazin.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategorieRepository implements Repository<Categorie, Integer> {

    private final Connection connection;

    public CategorieRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Categorie categorie) {
        String sql = "INSERT INTO categorie (id, nume, descriere) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, categorie.getId());
            ps.setString(2, categorie.getNume());
            ps.setString(3, categorie.getDescriere());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("eroare la salvarea categoriei: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Categorie> findById(Integer id) {
        String sql = "SELECT * FROM categorie WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("eroare la cautarea categoriei: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Categorie> findAll() {
        String sql = "SELECT * FROM categorie";
        List<Categorie> lista = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("eroare la listarea categoriilor: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void update(Categorie categorie) {
        String sql = "UPDATE categorie SET nume = ?, descriere = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, categorie.getNume());
            ps.setString(2, categorie.getDescriere());
            ps.setInt(3, categorie.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("eroare la actualizarea categoriei: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM categorie WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("eroare la stergerea categoriei: " + e.getMessage(), e);
        }
    }

    // mapeaza un rand din resultset la obiect categorie
    private Categorie mapRow(ResultSet rs) throws SQLException {
        return new Categorie(
                rs.getInt("id"),
                rs.getString("nume"),
                rs.getString("descriere")
        );
    }
}
