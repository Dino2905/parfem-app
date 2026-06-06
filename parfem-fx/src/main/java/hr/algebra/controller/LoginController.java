package hr.algebra.controller;

import hr.algebra.dao.impl.KorisnikRepositoryImpl;
import hr.algebra.model.Korisnik;
import hr.algebra.model.enums.Uloga;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class LoginController {

    @FXML private TextField txtKorisnickoIme;
    @FXML private PasswordField txtLozinka;
    @FXML private Label lblGreska;

    private final KorisnikRepositoryImpl korisnikRepo =
            new KorisnikRepositoryImpl();

    @FXML
    public void handlePrijava() {
        String korisnickoIme = txtKorisnickoIme.getText().trim();
        String lozinka = txtLozinka.getText().trim();

        if (korisnickoIme.isEmpty() || lozinka.isEmpty()) {
            lblGreska.setText("Unesite korisničko ime i lozinku!");
            return;
        }

        Optional<Korisnik> korisnik =
                korisnikRepo.findByKorisnickoIme(korisnickoIme);

        if (korisnik.isEmpty() ||
                !korisnik.get().getLozinka().equals(lozinka)) {
            lblGreska.setText("Pogrešno korisničko ime ili lozinka!");
            return;
        }

        hr.algebra.utils.ActionLogger.getInstance().log(
                korisnik.get().getKorisnickoIme(),
                "PRIJAVA",
                "Korisnik se prijavio u aplikaciju"
        );

        try {
            if (korisnik.get().getUloga() == Uloga.ADMINISTRATOR) {
                otvoriFxml("/fxml/admin.fxml", "Admin sučelje");
            } else {
                otvoriFxml("/fxml/main.fxml", "Parfem App");
            }
            zatvoriLogin();
        } catch (IOException e) {
            lblGreska.setText("Greška pri otvaranju aplikacije!");
        }
    }

    @FXML
    public void handleRegistracija() {
        String korisnickoIme = txtKorisnickoIme.getText().trim();
        String lozinka = txtLozinka.getText().trim();

        if (korisnickoIme.isEmpty() || lozinka.isEmpty()) {
            lblGreska.setText("Unesite korisničko ime i lozinku!");
            return;
        }

        Optional<Korisnik> postojeci =
                korisnikRepo.findByKorisnickoIme(korisnickoIme);

        if (postojeci.isPresent()) {
            lblGreska.setText("Korisničko ime već postoji!");
            return;
        }

        Korisnik noviKorisnik = new Korisnik(
                null, korisnickoIme, lozinka, Uloga.KORISNIK
        );
        korisnikRepo.save(noviKorisnik);
        lblGreska.setStyle("-fx-text-fill: green;");
        lblGreska.setText("Registracija uspješna! Možete se prijaviti.");

        hr.algebra.utils.ActionLogger.getInstance().log(
                korisnickoIme,
                "REGISTRACIJA",
                "Novi korisnik registriran"
        );

    }

    private void otvoriFxml(String putanja, String naslov)
            throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(putanja)
        );
        Scene scene = new Scene(loader.load());
        Stage stage = new Stage();
        stage.setTitle(naslov);
        stage.setScene(scene);
        stage.show();
    }

    private void zatvoriLogin() {
        Stage stage = (Stage) txtKorisnickoIme.getScene().getWindow();
        stage.close();
    }
}