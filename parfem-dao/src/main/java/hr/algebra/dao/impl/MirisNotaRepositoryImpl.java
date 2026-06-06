package hr.algebra.dao.impl;

import hr.algebra.dao.DatabaseConnection;
import hr.algebra.dao.Repository;
import hr.algebra.model.MirisNota;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MirisNotaRepositoryImpl implements Repository<MirisNota> {

    private final Connection conn =
            DatabaseConnection.getInstance().getConnection();

    @Override
    public List<MirisNota> findAll() {
        List<MirisNota> note = new ArrayList<>();
        String sql = "SELECT * FROM mirisna_nota ORDER BY naziv";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                note.add(mapNota(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dohvatu mirisnih nota", e);
        }
        return note;
    }

    @Override
    public Optional<MirisNota> findById(Integer id) {
        String sql = "SELECT * FROM mirisna_nota WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapNota(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri dohvatu mirisne note", e);
        }
        return Optional.empty();
    }

    @Override
    public void save(MirisNota nota) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL dodaj_mirisnu_notu(?, ?, ?)")) {
            cs.setString(1, nota.getNaziv());
            cs.setString(2, nota.getTip());
            cs.setString(3, nota.getOpis());
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri spremanju mirisne note", e);
        }
    }

    @Override
    public void update(MirisNota nota) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL azuriraj_mirisnu_notu(?, ?, ?, ?)")) {
            cs.setInt(1, nota.getId());
            cs.setString(2, nota.getNaziv());
            cs.setString(3, nota.getTip());
            cs.setString(4, nota.getOpis());
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri ažuriranju mirisne note", e);
        }
    }

    @Override
    public void delete(Integer id) {
        try (CallableStatement cs = conn.prepareCall(
                "CALL obrisi_mirisnu_notu(?)")) {
            cs.setInt(1, id);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Greška pri brisanju mirisne note", e);
        }
    }

    private MirisNota mapNota(ResultSet rs) throws SQLException {
        return new MirisNota(
                rs.getInt("id"),
                rs.getString("naziv"),
                rs.getString("tip"),
                rs.getString("opis")
        );
    }
}