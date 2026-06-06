package hr.algebra.dao.impl;

import hr.algebra.dao.DatabaseConnection;
import hr.algebra.dao.Repository;
import hr.algebra.model.Kategorija;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class KategorijaRepositoryImpl implements Repository<Kategorija> {

    private final Connection conn =
            DatabaseConnection.getInstance().getConnection();

    @Override
    public List<Kategorija> findAll() {
        List<Kategorija> kategorije = new ArrayList<>();
        String sql = "SELECT * FROM kategorija ORDER BY naziv";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                kategorije.add(new Kategorija(
                        rs.getInt("id"),
                        rs.getString("naziv")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dohvatu kategorija", e);
        }
        return kategorije;
    }

    @Override
    public Optional<Kategorija> findById(Integer id) {
        String sql = "SELECT * FROM kategorija WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(new Kategorija(
                        rs.getInt("id"),
                        rs.getString("naziv")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dohvatu kategorije", e);
        }
        return Optional.empty();
    }

    @Override
    public void save(Kategorija k) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL dodaj_kategoriju(?)")) {
            cs.setString(1, k.getNaziv());
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri spremanju kategorije", e);
        }
    }

    @Override
    public void update(Kategorija k) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL azuriraj_kategoriju(?, ?)")) {
            cs.setInt(1, k.getId());
            cs.setString(2, k.getNaziv());
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri ažuriranju kategorije", e);
        }
    }

    @Override
    public void delete(Integer id) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL obrisi_kategoriju(?)")) {
            cs.setInt(1, id);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri brisanju kategorije", e);
        }
    }
}