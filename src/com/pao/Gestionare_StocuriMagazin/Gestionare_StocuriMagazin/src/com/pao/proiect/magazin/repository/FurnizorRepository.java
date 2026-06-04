package com.pao.proiect.magazin.repository;

import com.pao.proiect.magazin.model.Furnizor;
import com.pao.proiect.magazin.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FurnizorRepository implements Repository<Furnizor, Integer> {

    private final Connection connection;

    public FurnizorRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Furnizor furnizor) {
        String sql = "INSERT INTO furnizor (id, nume, email, telefon) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, furnizor.getId());
            ps.setString(2, furnizor.getNume());
            ps.setString(3, furnizor.getEmail());
            ps.setString(4, furnizor.getTelefon());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("eroare la salvarea furnizorului: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Furnizor> findById(Integer id) {
        String sql = "SELECT * FROM furnizor WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("eroare la cautarea furnizorului: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Furnizor> findAll() {
        String sql = "SELECT * FROM furnizor";
        List<Furnizor> lista = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("eroare la listarea furnizorilor: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void update(Furnizor furnizor) {
        String sql = "UPDATE furnizor SET nume = ?, email = ?, telefon = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, furnizor.getNume());
            ps.setString(2, furnizor.getEmail());
            ps.setString(3, furnizor.getTelefon());
            ps.setInt(4, furnizor.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("eroare la actualizarea furnizorului: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM furnizor WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("eroare la stergerea furnizorului: " + e.getMessage(), e);
        }
    }

    private Furnizor mapRow(ResultSet rs) throws SQLException {
        return new Furnizor(
                rs.getInt("id"),
                rs.getString("nume"),
                rs.getString("email"),
                rs.getString("telefon")
        );
    }
}
