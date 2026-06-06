package hr.algebra.dao.impl;

import hr.algebra.dao.DatabaseConnection;
import hr.algebra.dao.Repository;
import hr.algebra.model.Korisnik;
import hr.algebra.model.enums.Uloga;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class KorisnikRepositoryImpl implements Repository<Korisnik> {

    private final Connection conn =
            DatabaseConnection.getInstance().getConnection();

    @Override
    public List<Korisnik> findAll() {
        List<Korisnik> korisnici = new ArrayList<>();
        String sql = "SELECT * FROM korisnik ORDER BY korisnicko_ime";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                korisnici.add(mapKorisnik(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dohvatu korisnika", e);
        }
        return korisnici;
    }

    @Override
    public Optional<Korisnik> findById(Integer id) {
        String sql = "SELECT * FROM korisnik WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapKorisnik(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dohvatu korisnika", e);
        }
        return Optional.empty();
    }

    public Optional<Korisnik> findByKorisnickoIme(String korisnickoIme) {
        String sql = "SELECT * FROM korisnik WHERE korisnicko_ime = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, korisnickoIme);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapKorisnik(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dohvatu korisnika", e);
        }
        return Optional.empty();
    }

    @Override
    public void save(Korisnik k) {
        String sql = "INSERT INTO korisnik (korisnicko_ime, lozinka, uloga) " +
                "VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getKorisnickoIme());
            ps.setString(2, k.getLozinka());
            ps.setString(3, k.getUloga().name());
            ps.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri spremanju korisnika", e);
        }
    }

    @Override
    public void update(Korisnik k) {
        String sql = "UPDATE korisnik SET korisnicko_ime = ?, " +
                "lozinka = ?, uloga = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getKorisnickoIme());
            ps.setString(2, k.getLozinka());
            ps.setString(3, k.getUloga().name());
            ps.setInt(4, k.getId());
            ps.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri ažuriranju korisnika", e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM korisnik WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri brisanju korisnika", e);
        }
    }

    private Korisnik mapKorisnik(ResultSet rs) throws SQLException {
        return new Korisnik(
                rs.getInt("id"),
                rs.getString("korisnicko_ime"),
                rs.getString("lozinka"),
                Uloga.valueOf(rs.getString("uloga"))
        );
    }
}