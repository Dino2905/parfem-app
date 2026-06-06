package hr.algebra.model;

import hr.algebra.model.enums.Uloga;
import java.util.Objects;

public class Korisnik implements Comparable<Korisnik> {

    private Integer id;
    private String korisnickoIme;
    private String lozinka;
    private Uloga uloga;

    public Korisnik() {}

    public Korisnik(Integer id, String korisnickoIme,
                    String lozinka, Uloga uloga) {
        this.id = id;
        this.korisnickoIme = korisnickoIme;
        this.lozinka = lozinka;
        this.uloga = uloga;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getKorisnickoIme() { return korisnickoIme; }
    public void setKorisnickoIme(String k) { this.korisnickoIme = k; }

    public String getLozinka() { return lozinka; }
    public void setLozinka(String lozinka) { this.lozinka = lozinka; }

    public Uloga getUloga() { return uloga; }
    public void setUloga(Uloga uloga) { this.uloga = uloga; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Korisnik k)) return false;
        return Objects.equals(id, k.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return korisnickoIme + " (" + uloga + ")"; }

    @Override
    public int compareTo(Korisnik o) {
        return this.korisnickoIme.compareTo(o.korisnickoIme);
    }
}