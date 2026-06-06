package hr.algebra.dao.impl;

import hr.algebra.dao.DatabaseConnection;
import hr.algebra.dao.Repository;
import hr.algebra.model.Brend;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BrendRepositoryImpl implements Repository<Brend> {

    private final Connection conn =
            DatabaseConnection.getInstance().getConnection();

    @Override
    public List<Brend> findAll() {
        List<Brend> brendovi = new ArrayList<>();
        String sql = "SELECT * FROM brend ORDER BY naziv";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                brendovi.add(mapBrend(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dohvatu brendova", e);
        }
        return brendovi;
    }

    @Override
    public Optional<Brend> findById(Integer id) {
        String sql = "SELECT * FROM brend WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapBrend(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dohvatu brenda", e);
        }
        return Optional.empty();
    }

    @Override
    public void save(Brend brend) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL dodaj_brend(?, ?, ?)")) {
            cs.setString(1, brend.getNaziv());
            cs.setString(2, brend.getZemlja());
            cs.setString(3, brend.getLogoPath());
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri spremanju brenda", e);
        }
    }

    @Override
    public void update(Brend brend) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL azuriraj_brend(?, ?, ?, ?)")) {
            cs.setInt(1, brend.getId());
            cs.setString(2, brend.getNaziv());
            cs.setString(3, brend.getZemlja());
            cs.setString(4, brend.getLogoPath());
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri ažuriranju brenda", e);
        }
    }

    @Override
    public void delete(Integer id) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL obrisi_brend(?)")) {
            cs.setInt(1, id);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri brisanju brenda", e);
        }
    }

    private Brend mapBrend(ResultSet rs) throws SQLException {
        return new Brend(
                rs.getInt("id"),
                rs.getString("naziv"),
                rs.getString("zemlja"),
                rs.getString("logo_path")
        );
    }
}