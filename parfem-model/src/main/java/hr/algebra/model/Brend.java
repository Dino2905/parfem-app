package hr.algebra.model;

import java.util.Objects;

public class Brend implements Comparable<Brend> {

    private Integer id;
    private String naziv;
    private String zemlja;
    private String logoPath;

    public Brend() {}

    public Brend(Integer id, String naziv, String zemlja, String logoPath) {
        this.id = id;
        this.naziv = naziv;
        this.zemlja = zemlja;
        this.logoPath = logoPath;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNaziv() { return naziv; }
    public void setNaziv(String naziv) { this.naziv = naziv; }

    public String getZemlja() { return zemlja; }
    public void setZemlja(String zemlja) { this.zemlja = zemlja; }

    public String getLogoPath() { return logoPath; }
    public void setLogoPath(String logoPath) { this.logoPath = logoPath; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Brend b)) return false;
        return Objects.equals(id, b.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return naziv + " (" + zemlja + ")"; }

    @Override
    public int compareTo(Brend o) {
        return this.naziv.compareTo(o.naziv);
    }
}