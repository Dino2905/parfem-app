package hr.algebra.model;

import hr.algebra.model.enums.Koncentracija;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import java.util.HashSet;
import java.util.Set;

public class Parfem implements Comparable<Parfem> {

    private Integer id;
    private String naziv;
    private Integer godinaLansiranja;
    private Koncentracija koncentracija;
    private Integer trajnostSati;
    private String fotografijaPath;
    private Brend brend;
    private Parfumer parfumer;
    private Kategorija kategorija;
    private Set<MirisNota> note = new HashSet<>();

    public Parfem() {}

    public Parfem(Integer id, String naziv, Integer godinaLansiranja,
                  Koncentracija koncentracija, Integer trajnostSati,
                  String fotografijaPath, Brend brend,
                  Parfumer parfumer, Kategorija kategorija) {
        this.id = id;
        this.naziv = naziv;
        this.godinaLansiranja = godinaLansiranja;
        this.koncentracija = koncentracija;
        this.trajnostSati = trajnostSati;
        this.fotografijaPath = fotografijaPath;
        this.brend = brend;
        this.parfumer = parfumer;
        this.kategorija = kategorija;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNaziv() { return naziv; }
    public void setNaziv(String naziv) { this.naziv = naziv; }

    public Integer getGodinaLansiranja() { return godinaLansiranja; }
    public void setGodinaLansiranja(Integer g) { this.godinaLansiranja = g; }

    public Koncentracija getKoncentracija() { return koncentracija; }
    public void setKoncentracija(Koncentracija k) { this.koncentracija = k; }

    public Integer getTrajnostSati() { return trajnostSati; }
    public void setTrajnostSati(Integer t) { this.trajnostSati = t; }

    public String getFotografijaPath() { return fotografijaPath; }
    public void setFotografijaPath(String f) { this.fotografijaPath = f; }

    public Brend getBrend() { return brend; }
    public void setBrend(Brend brend) { this.brend = brend; }

    public Parfumer getParfumer() { return parfumer; }
    public void setParfumer(Parfumer parfumer) { this.parfumer = parfumer; }

    public Kategorija getKategorija() { return kategorija; }
    public void setKategorija(Kategorija k) { this.kategorija = k; }

    public Set<MirisNota> getNote() { return note; }
    public void setNote(Set<MirisNota> note) { this.note = note; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Parfem p)) return false;
        return Objects.equals(id, p.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return naziv + " (" + koncentracija + ")"; }

    @Override
    public int compareTo(Parfem o) {
        return this.naziv.compareTo(o.naziv);
    }
}