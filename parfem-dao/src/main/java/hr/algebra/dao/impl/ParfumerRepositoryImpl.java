package hr.algebra.dao.impl;

import hr.algebra.dao.DatabaseConnection;
import hr.algebra.dao.Repository;
import hr.algebra.model.Parfumer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ParfumerRepositoryImpl implements Repository<Parfumer> {

    private final Connection conn =
            DatabaseConnection.getInstance().getConnection();

    @Override
    public List<Parfumer> findAll() {
        List<Parfumer> parfumeri = new ArrayList<>();
        String sql = "SELECT * FROM parfumer ORDER BY prezime";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                parfumeri.add(mapParfumer(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dohvatu parfumera", e);
        }
        return parfumeri;
    }

    @Override
    public Optional<Parfumer> findById(Integer id) {
        String sql = "SELECT * FROM parfumer WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapParfumer(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dohvatu parfumera", e);
        }
        return Optional.empty();
    }

    @Override
    public void save(Parfumer p) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL dodaj_parfumera(?, ?, ?, ?)")) {
            cs.setString(1, p.getIme());
            cs.setString(2, p.getPrezime());
            cs.setString(3, p.getBiografija());
            cs.setString(4, p.getFotografijaPath());
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri spremanju parfumera", e);
        }
    }

    @Override
    public void update(Parfumer p) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL azuriraj_parfumera(?, ?, ?, ?, ?)")) {
            cs.setInt(1, p.getId());
            cs.setString(2, p.getIme());
            cs.setString(3, p.getPrezime());
            cs.setString(4, p.getBiografija());
            cs.setString(5, p.getFotografijaPath());
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri ažuriranju parfumera", e);
        }
    }

    @Override
    public void delete(Integer id) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL obrisi_parfumera(?)")) {
            cs.setInt(1, id);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri brisanju parfumera", e);
        }
    }

    private Parfumer mapParfumer(ResultSet rs) throws SQLException {
        return new Parfumer(
                rs.getInt("id"),
                rs.getString("ime"),
                rs.getString("prezime"),
                rs.getString("biografija"),
                rs.getString("fotografija_path")
        );
    }
}