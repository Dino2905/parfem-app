package hr.algebra.controller;

import hr.algebra.dao.impl.KorisnikRepositoryImpl;
import hr.algebra.model.Korisnik;
import hr.algebra.model.enums.Uloga;
import hr.algebra.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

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
            lblGreska.setText("Unesite korisnicko ime i lozinku!");
            return;
        }

        Optional<Korisnik> korisnik =
                korisnikRepo.findByKorisnickoIme(korisnickoIme);

        if (korisnik.isEmpty() ||
                !korisnik.get().getLozinka().equals(lozinka)) {
            lblGreska.setText("Pogresno korisnicko ime ili lozinka!");
            return;
        }

        hr.algebra.utils.ActionLogger.getInstance().log(
                korisnickoIme, "PRIJAVA", "Korisnik se prijavio"
        );

        SceneManager.getInstance().setTrenutniKorisnik(korisnik.get());

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/main.fxml")
            );
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) txtKorisnickoIme.getScene().getWindow();
            stage.setTitle("Parfem App");
            stage.setScene(scene);
            stage.setMaximized(true);
            stage.show();
        } catch (Exception e) {
            lblGreska.setText("Greska pri otvaranju aplikacije!");
        }
    }

    @FXML
    public void handleRegistracija() {
        String korisnickoIme = txtKorisnickoIme.getText().trim();
        String lozinka = txtLozinka.getText().trim();

        if (korisnickoIme.isEmpty() || lozinka.isEmpty()) {
            lblGreska.setText("Unesite korisnicko ime i lozinku!");
            return;
        }

        Optional<Korisnik> postojeci =
                korisnikRepo.findByKorisnickoIme(korisnickoIme);

        if (postojeci.isPresent()) {
            lblGreska.setText("Korisnicko ime vec postoji!");
            return;
        }

        Korisnik noviKorisnik = new Korisnik(
                null, korisnickoIme, lozinka, Uloga.KORISNIK
        );
        korisnikRepo.save(noviKorisnik);

        hr.algebra.utils.ActionLogger.getInstance().log(
                korisnickoIme, "REGISTRACIJA", "Novi korisnik registriran"
        );

        lblGreska.setStyle("-fx-text-fill: green;");
        lblGreska.setText("Registracija uspjesna! Mozete se prijaviti.");
    }
}