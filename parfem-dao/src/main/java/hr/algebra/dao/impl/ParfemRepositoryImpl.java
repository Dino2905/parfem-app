package hr.algebra.dao.impl;

import hr.algebra.dao.DatabaseConnection;
import hr.algebra.dao.Repository;
import hr.algebra.model.*;
import hr.algebra.model.enums.Koncentracija;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import java.util.HashSet;
import java.util.Set;

public class ParfemRepositoryImpl implements Repository<Parfem> {

    private final Connection conn =
            DatabaseConnection.getInstance().getConnection();

    @Override
    public List<Parfem> findAll() {
        List<Parfem> parfemi = new ArrayList<>();
        String sql = "SELECT p.*, " +
                "b.naziv as brend_naziv, b.zemlja as brend_zemlja, b.logo_path, " +
                "pf.ime, pf.prezime, pf.biografija, pf.fotografija_path, " +
                "k.naziv as kat_naziv " +
                "FROM parfem p " +
                "LEFT JOIN brend b ON p.brend_id = b.id " +
                "LEFT JOIN parfumer pf ON p.parfumer_id = pf.id " +
                "LEFT JOIN kategorija k ON p.kategorija_id = k.id " +
                "ORDER BY p.naziv";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Parfem parfem = mapParfem(rs);
                parfem.setNote(findNoteZaParfem(parfem.getId()));
                parfemi.add(parfem);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dohvatu parfema", e);
        }
        return parfemi;
    }

    @Override
    public Optional<Parfem> findById(Integer id) {
        String sql = "SELECT p.*, " +
                "b.naziv as brend_naziv, b.zemlja as brend_zemlja, b.logo_path, " +
                "pf.ime, pf.prezime, pf.biografija, pf.fotografija_path, " +
                "k.naziv as kat_naziv " +
                "FROM parfem p " +
                "LEFT JOIN brend b ON p.brend_id = b.id " +
                "LEFT JOIN parfumer pf ON p.parfumer_id = pf.id " +
                "LEFT JOIN kategorija k ON p.kategorija_id = k.id " +
                "WHERE p.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Parfem parfem = mapParfem(rs);
                parfem.setNote(findNoteZaParfem(parfem.getId()));
                return Optional.of(parfem);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dohvatu parfema", e);
        }
        return Optional.empty();
    }

    @Override
    public void save(Parfem p) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL dodaj_parfem(?, ?, ?, ?, ?, ?, ?, ?)")) {
            cs.setString(1, p.getNaziv());
            cs.setInt(2, p.getGodinaLansiranja());
            cs.setString(3, p.getKoncentracija().name());
            cs.setInt(4, p.getTrajnostSati());
            cs.setString(5, p.getFotografijaPath());
            setNullableInt(cs, 6, p.getBrend() != null ? p.getBrend().getId() : null);
            setNullableInt(cs, 7, p.getParfumer() != null ? p.getParfumer().getId() : null);
            setNullableInt(cs, 8, p.getKategorija() != null ? p.getKategorija().getId() : null);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri spremanju parfema", e);
        }
    }

    @Override
    public void update(Parfem p) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL azuriraj_parfem(?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            cs.setInt(1, p.getId());
            cs.setString(2, p.getNaziv());
            cs.setInt(3, p.getGodinaLansiranja());
            cs.setString(4, p.getKoncentracija().name());
            cs.setInt(5, p.getTrajnostSati());
            cs.setString(6, p.getFotografijaPath());
            setNullableInt(cs, 7, p.getBrend() != null ? p.getBrend().getId() : null);
            setNullableInt(cs, 8, p.getParfumer() != null ? p.getParfumer().getId() : null);
            setNullableInt(cs, 9, p.getKategorija() != null ? p.getKategorija().getId() : null);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri ažuriranju parfema", e);
        }
    }

    @Override
    public void delete(Integer id) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL obrisi_parfem(?)")) {
            cs.setInt(1, id);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri brisanju parfema", e);
        }
    }

    public void dodajNotuParfemu(Integer parfemId, Integer notaId) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL dodaj_notu_parfemu(?, ?)")) {
            cs.setInt(1, parfemId);
            cs.setInt(2, notaId);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dodavanju note parfemu", e);
        }
    }

    public void ukloniNotuParfemu(Integer parfemId, Integer notaId) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL ukloni_notu_parfemu(?, ?)")) {
            cs.setInt(1, parfemId);
            cs.setInt(2, notaId);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri uklanjanju note parfema", e);
        }
    }

    private Set<MirisNota> findNoteZaParfem(Integer parfemId) throws SQLException {
        Set<MirisNota> note = new HashSet<>();
        String sql = "SELECT mn.id, mn.naziv, mn.tip, mn.opis FROM mirisna_nota mn " +
                "JOIN parfem_nota pn ON mn.id = pn.nota_id " +
                "WHERE pn.parfem_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, parfemId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                note.add(new MirisNota(
                        rs.getInt("id"),
                        rs.getString("naziv"),
                        rs.getString("tip"),
                        rs.getString("opis")
                ));
            }
        }
        return note;
    }

    private Parfem mapParfem(ResultSet rs) throws SQLException {
        Brend brend = null;
        if (rs.getObject("brend_id") != null) {
            brend = new Brend(
                    rs.getInt("brend_id"),
                    rs.getString("brend_naziv"),
                    rs.getString("brend_zemlja"),
                    rs.getString("logo_path")
            );
        }

        Parfumer parfumer = null;
        if (rs.getObject("parfumer_id") != null) {
            parfumer = new Parfumer(
                    rs.getInt("parfumer_id"),
                    rs.getString("ime"),
                    rs.getString("prezime"),
                    rs.getString("biografija"),
                    rs.getString("fotografija_path")
            );
        }

        Kategorija kategorija = null;
        if (rs.getObject("kategorija_id") != null) {
            kategorija = new Kategorija(
                    rs.getInt("kategorija_id"),
                    rs.getString("kat_naziv")
            );
        }

        return new Parfem(
                rs.getInt("id"),
                rs.getString("naziv"),
                rs.getObject("godina_lansiranja") != null ? rs.getInt("godina_lansiranja") : null,
                Koncentracija.valueOf(rs.getString("koncentracija")),
                rs.getObject("trajnost_sati") != null ? rs.getInt("trajnost_sati") : null,
                rs.getString("fotografija_path"),
                brend,
                parfumer,
                kategorija
        );
    }

    private void setNullableInt(CallableStatement cs, int index, Integer value)
            throws SQLException {
        if (value != null) {
            cs.setInt(index, value);
        } else {
            cs.setNull(index, Types.INTEGER);
        }
    }
}