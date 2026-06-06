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
        try {
            hr.algebra.dao.impl.ParfemRepositoryImpl parfemRepo =
                    new hr.algebra.dao.impl.ParfemRepositoryImpl();
            java.util.List<hr.algebra.model.Parfem> sviParfemi = parfemRepo.findAll();

            if (sviParfemi.isEmpty()) {
                lblStatus.setText("Nema parfema za export!");
                return;
            }

            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Spremi XML export");
            fileChooser.setInitialFileName("parfemi_export.xml");
            fileChooser.getExtensionFilters().add(
                    new javafx.stage.FileChooser.ExtensionFilter("XML datoteke", "*.xml")
            );

            javafx.stage.Stage stage = (javafx.stage.Stage) lblStatus.getScene().getWindow();
            java.io.File file = fileChooser.showSaveDialog(stage);

            if (file != null) {
                hr.algebra.utils.XmlExportUtil.exportParfemi(
                        sviParfemi, file.getAbsolutePath()
                );
                hr.algebra.utils.ActionLogger.getInstance().log(
                        "korisnik", "XML_EXPORT",
                        "Exportirani parfemi u: " + file.getAbsolutePath()
                );
                lblStatus.setText("XML export uspjesan: " + file.getAbsolutePath());
            }
        } catch (Exception e) {
            lblStatus.setText("Greska pri XML exportu: " + e.getMessage());
        }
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