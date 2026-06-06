package hr.algebra.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainController {

    @FXML private Label lblStatus;

    @FXML
    public void handlePregledParfema() {
        otvoriFormu("/fxml/parfem.fxml", "Pregled parfema");
    }

    @FXML
    public void handleDodajParfem() {
        otvoriFormu("/fxml/parfem.fxml", "Dodaj parfem");
    }

    @FXML
    public void handleXmlExport() {
        // TODO - implementirati XML export
        lblStatus.setText("XML export u tijeku...");
    }

    @FXML
    public void handlePregledBrendova() {
        otvoriFormu("/fxml/brend.fxml", "Pregled brendova");
    }

    @FXML
    public void handleDodajBrend() {
        otvoriFormu("/fxml/brend.fxml", "Dodaj brend");
    }

    @FXML
    public void handlePregledNota() {
        otvoriFormu("/fxml/nota.fxml", "Pregled mirisnih nota");
    }

    @FXML
    public void handleDodajNotu() {
        otvoriFormu("/fxml/nota.fxml", "Dodaj mirisnu notu");
    }

    @FXML
    public void handlePregledParfumera() {
        otvoriFormu("/fxml/parfumer.fxml", "Pregled parfumera");
    }

    @FXML
    public void handleDodajParfumera() {
        otvoriFormu("/fxml/parfumer.fxml", "Dodaj parfumera");
    }

    @FXML
    public void handlePregledKategorija() {
        otvoriFormu("/fxml/kategorija.fxml", "Pregled kategorija");
    }

    @FXML
    public void handleDodajKategoriju() {
        otvoriFormu("/fxml/kategorija.fxml", "Dodaj kategoriju");
    }

    private void otvoriFormu(String putanja, String naslov) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource(putanja)
            );
            javafx.scene.Scene scene = new javafx.scene.Scene(loader.load());
            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle(naslov);
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            lblStatus.setText("Greška: " + e.getMessage());
        }
    }
}