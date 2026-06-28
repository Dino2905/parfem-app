package hr.algebra.controller;

import hr.algebra.model.enums.Uloga;
import hr.algebra.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private BorderPane mainLayout;
    @FXML private Label lblKorisnik;
    @FXML private Label lblStatus;
    @FXML private Button btnAdmin;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        SceneManager.getInstance().setMainLayout(mainLayout);

        var korisnik = SceneManager.getInstance().getTrenutniKorisnik();
        if (korisnik != null) {
            lblKorisnik.setText("Prijavljeni: " + korisnik.getKorisnickoIme());

            if (korisnik.getUloga() == Uloga.KORISNIK) {
                btnAdmin.setVisible(false);
                btnAdmin.setManaged(false);
            }
        }

        SceneManager.getInstance().prikaziSadrzaj("/fxml/parfem.fxml");
    }

    @FXML
    public void handleParfemi() {
        SceneManager.getInstance().prikaziSadrzaj("/fxml/parfem.fxml");
        lblStatus.setText("Parfemi");
    }

    @FXML
    public void handleBrendovi() {
        SceneManager.getInstance().prikaziSadrzaj("/fxml/brend.fxml");
        lblStatus.setText("Brendovi");
    }

    @FXML
    public void handleNote() {
        SceneManager.getInstance().prikaziSadrzaj("/fxml/nota.fxml");
        lblStatus.setText("Mirisne note");
    }

    @FXML
    public void handleParfumeri() {
        SceneManager.getInstance().prikaziSadrzaj("/fxml/parfumer.fxml");
        lblStatus.setText("Parfumeri");
    }

    @FXML
    public void handleKategorije() {
        SceneManager.getInstance().prikaziSadrzaj("/fxml/kategorija.fxml");
        lblStatus.setText("Kategorije");
    }

    @FXML
    public void handleAdmin() {
        SceneManager.getInstance().prikaziSadrzaj("/fxml/admin.fxml");
        lblStatus.setText("Admin sucelje");
    }

    @FXML
    public void handleOdjava() {
        try {
            SceneManager.getInstance().setTrenutniKorisnik(null);
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/login.fxml")
            );
            Scene scene = new Scene(loader.load(), 400, 300);
            Stage stage = (Stage) mainLayout.getScene().getWindow();
            stage.setTitle("Parfem App - Login");
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            lblStatus.setText("Greska pri odjavi!");
        }
    }
}