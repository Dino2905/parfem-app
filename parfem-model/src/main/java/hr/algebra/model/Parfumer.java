package hr.algebra.model;

import java.util.Objects;

public class Parfumer implements Comparable<Parfumer> {

    private Integer id;
    private String ime;
    private String prezime;
    private String biografija;
    private String fotografijaPath;

    public Parfumer() {}

    public Parfumer(Integer id, String ime, String prezime,
                    String biografija, String fotografijaPath) {
        this.id = id;
        this.ime = ime;
        this.prezime = prezime;
        this.biografija = biografija;
        this.fotografijaPath = fotografijaPath;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getIme() { return ime; }
    public void setIme(String ime) { this.ime = ime; }

    public String getPrezime() { return prezime; }
    public void setPrezime(String prezime) { this.prezime = prezime; }

    public String getBiografija() { return biografija; }
    public void setBiografija(String biografija) { this.biografija = biografija; }

    public String getFotografijaPath() { return fotografijaPath; }
    public void setFotografijaPath(String fotografijaPath) {
        this.fotografijaPath = fotografijaPath;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Parfumer p)) return false;
        return Objects.equals(id, p.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return ime + " " + prezime; }

    @Override
    public int compareTo(Parfumer o) {
        return this.prezime.compareTo(o.prezime);
    }
}