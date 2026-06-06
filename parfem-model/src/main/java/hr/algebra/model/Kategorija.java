package hr.algebra.model;

import java.util.Objects;

public class Kategorija implements Comparable<Kategorija> {

    private Integer id;
    private String naziv;

    public Kategorija() {}

    public Kategorija(Integer id, String naziv) {
        this.id = id;
        this.naziv = naziv;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNaziv() { return naziv; }
    public void setNaziv(String naziv) { this.naziv = naziv; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Kategorija k)) return false;
        return Objects.equals(id, k.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return naziv; }

    @Override
    public int compareTo(Kategorija o) {
        return this.naziv.compareTo(o.naziv);
    }
}