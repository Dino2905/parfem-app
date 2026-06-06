package hr.algebra.model;

import java.util.Objects;

public class MirisNota implements Comparable<MirisNota> {

    private Integer id;
    private String naziv;
    private String tip;
    private String opis;

    public MirisNota() {}

    public MirisNota(Integer id, String naziv, String tip, String opis) {
        this.id = id;
        this.naziv = naziv;
        this.tip = tip;
        this.opis = opis;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNaziv() { return naziv; }
    public void setNaziv(String naziv) { this.naziv = naziv; }

    public String getTip() { return tip; }
    public void setTip(String tip) { this.tip = tip; }

    public String getOpis() { return opis; }
    public void setOpis(String opis) { this.opis = opis; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MirisNota m)) return false;
        return Objects.equals(id, m.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return naziv + " [" + tip + "]"; }

    @Override
    public int compareTo(MirisNota o) {
        return this.naziv.compareTo(o.naziv);
    }
}