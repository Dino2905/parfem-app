package hr.algebra.utils;

import hr.algebra.model.MirisNota;
import hr.algebra.model.Parfem;
import hr.algebra.model.enums.Koncentracija;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class ParfemUtils {

    private ParfemUtils() {}

    // Predicate - filter po koncentraciji
    public static Predicate<Parfem> imaKoncentraciju(Koncentracija koncentracija) {
        return parfem -> parfem.getKoncentracija() == koncentracija;
    }

    // Predicate - filter po brendu
    public static Predicate<Parfem> imaBrend(String nazivBrend) {
        return parfem -> parfem.getBrend() != null &&
                parfem.getBrend().getNaziv()
                        .toLowerCase()
                        .contains(nazivBrend.toLowerCase());
    }

    // Predicate - filter po kategoriji
    public static Predicate<Parfem> imaKategoriju(String nazivKategorija) {
        return parfem -> parfem.getKategorija() != null &&
                parfem.getKategorija().getNaziv()
                        .toLowerCase()
                        .contains(nazivKategorija.toLowerCase());
    }

    // Function - dohvati naziv brenda
    public static Function<Parfem, String> dohvatiNazivBrend() {
        return parfem -> Optional.ofNullable(parfem.getBrend())
                .map(b -> b.getNaziv())
                .orElse("Nepoznat brend");
    }

    // Consumer - ispisi parfem u konzolu
    public static Consumer<Parfem> ispisParfem() {
        return parfem -> System.out.println(
                parfem.getNaziv() + " - " + parfem.getKoncentracija()
        );
    }

    // Filtriraj parfeme po predikatu
    public static List<Parfem> filtriraj(
            List<Parfem> parfemi, Predicate<Parfem> predicate) {
        return parfemi.stream()
                .filter(predicate)
                .sorted()
                .collect(Collectors.toList());
    }

    // Grupiraj parfeme po brendu
    public static Map<String, List<Parfem>> grupirajPoBrend(
            List<Parfem> parfemi) {
        return parfemi.stream()
                .collect(Collectors.groupingBy(
                        p -> Optional.ofNullable(p.getBrend())
                                .map(b -> b.getNaziv())
                                .orElse("Nepoznat")
                ));
    }

    // Grupiraj parfeme po koncentraciji
    public static Map<Koncentracija, List<Parfem>> grupirajPoKoncentracija(
            List<Parfem> parfemi) {
        return parfemi.stream()
                .filter(p -> p.getKoncentracija() != null)
                .collect(Collectors.groupingBy(Parfem::getKoncentracija));
    }

    // Dohvati distinct note iz liste parfema
    public static List<MirisNota> dohvatiSveNote(List<Parfem> parfemi) {
        return parfemi.stream()
                .filter(p -> p.getNote() != null)
                .flatMap(p -> p.getNote().stream())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // Pronadi najstariji parfem
    public static Optional<Parfem> najstarijiParfem(List<Parfem> parfemi) {
        return parfemi.stream()
                .filter(p -> p.getGodinaLansiranja() != null)
                .min(Comparator.comparingInt(Parfem::getGodinaLansiranja));
    }

    // Pronadi najnoviji parfem
    public static Optional<Parfem> najnovijiParfem(List<Parfem> parfemi) {
        return parfemi.stream()
                .filter(p -> p.getGodinaLansiranja() != null)
                .max(Comparator.comparingInt(Parfem::getGodinaLansiranja));
    }

    // Provjeri ima li parfema s odredenom notom
    public static boolean imaParfemasSNotom(
            List<Parfem> parfemi, String nazivNota) {
        return parfemi.stream()
                .filter(p -> p.getNote() != null)
                .anyMatch(p -> p.getNote().stream()
                        .anyMatch(n -> n.getNaziv()
                                .equalsIgnoreCase(nazivNota)));
    }

    // Dohvati nazive svih parfema kao listu
    public static List<String> dohvatiNazive(List<Parfem> parfemi) {
        return parfemi.stream()
                .map(Parfem::getNaziv)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // Prosjecna trajnost parfema
    public static OptionalDouble prosjecnaTrajnost(List<Parfem> parfemi) {
        return parfemi.stream()
                .filter(p -> p.getTrajnostSati() != null)
                .mapToInt(Parfem::getTrajnostSati)
                .average();
    }

    // Skip i limit - stranicenje
    public static List<Parfem> stranica(
            List<Parfem> parfemi, int stranica, int velicina) {
        return parfemi.stream()
                .skip((long) stranica * velicina)
                .limit(velicina)
                .collect(Collectors.toList());
    }
}