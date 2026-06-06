package hr.algebra.controller;

import hr.algebra.dao.impl.*;
import hr.algebra.utils.ActionLogger;
import hr.algebra.utils.XmlExportUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import java.io.File;
import java.util.Optional;

public class AdminController {

    @FXML private Label lblStatus;

    private final ActionLogger logger = ActionLogger.getInstance();
    private final ParfemRepositoryImpl parfemRepo = new ParfemRepositoryImpl();
    private final BrendRepositoryImpl brendRepo = new BrendRepositoryImpl();
    private final KategorijaRepositoryImpl kategorijaRepo = new KategorijaRepositoryImpl();
    private final MirisNotaRepositoryImpl notaRepo = new MirisNotaRepositoryImpl();
    private final ParfumerRepositoryImpl parfumerRepo = new ParfumerRepositoryImpl();

    @FXML
    public void handleObrisiSve() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Potvrda brisanja");
        alert.setHeaderText("Brisanje svih podataka");
        alert.setContentText("Jeste li sigurni da zelite obrisati SVE podatke?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                java.sql.Connection conn =
                        hr.algebra.dao.DatabaseConnection.getInstance().getConnection();
                java.sql.CallableStatement cs =
                        conn.prepareCall("CALL obrisi_sve_podatke()");
                cs.execute();
                logger.log("admin", "OBRISI_SVE", "Obrisani svi podaci iz baze");
                lblStatus.setStyle("-fx-text-fill: green;");
                lblStatus.setText("Svi podaci su obrisani!");
            } catch (Exception e) {
                lblStatus.setStyle("-fx-text-fill: red;");
                lblStatus.setText("Greska pri brisanju: " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleUcitajPodatke() {
        try {
            // Dodaj pocetne kategorije
            if (kategorijaRepo.findAll().isEmpty()) {
                kategorijaRepo.save(new hr.algebra.model.Kategorija(null, "Muski"));
                kategorijaRepo.save(new hr.algebra.model.Kategorija(null, "Zenski"));
                kategorijaRepo.save(new hr.algebra.model.Kategorija(null, "Unisex"));
                kategorijaRepo.save(new hr.algebra.model.Kategorija(null, "Nisni"));
            }

            // Dodaj pocetne mirisne note
            if (notaRepo.findAll().isEmpty()) {
                notaRepo.save(new hr.algebra.model.MirisNota(null, "Bergamot", "GORNJA", "Svjez citrusni miris"));
                notaRepo.save(new hr.algebra.model.MirisNota(null, "Limun", "GORNJA", "Lagani citrus"));
                notaRepo.save(new hr.algebra.model.MirisNota(null, "Ruza", "SREDNJA", "Cvjetni miris ruze"));
                notaRepo.save(new hr.algebra.model.MirisNota(null, "Jasmin", "SREDNJA", "Intenzivni cvjetni miris"));
                notaRepo.save(new hr.algebra.model.MirisNota(null, "Sandalovina", "BAZNA", "Toplo drveni miris"));
                notaRepo.save(new hr.algebra.model.MirisNota(null, "Mosus", "BAZNA", "Zemljani duboki miris"));
                notaRepo.save(new hr.algebra.model.MirisNota(null, "Vanilija", "BAZNA", "Slatki topli miris"));
            }

            // Dodaj pocetne brendove
            if (brendRepo.findAll().isEmpty()) {
                brendRepo.save(new hr.algebra.model.Brend(null, "Chanel", "Francuska", ""));
                brendRepo.save(new hr.algebra.model.Brend(null, "Dior", "Francuska", ""));
                brendRepo.save(new hr.algebra.model.Brend(null, "Gucci", "Italija", ""));
                brendRepo.save(new hr.algebra.model.Brend(null, "Versace", "Italija", ""));
                brendRepo.save(new hr.algebra.model.Brend(null, "Calvin Klein", "SAD", ""));
            }

            logger.log("admin", "UCITAJ_PODATKE", "Ucitani pocetni podaci");
            lblStatus.setStyle("-fx-text-fill: green;");
            lblStatus.setText("Pocetni podaci ucitani uspjesno!");
        } catch (Exception e) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Greska pri ucitavanju: " + e.getMessage());
        }
    }

    @FXML
    public void handleXmlBackup() {
        try {
            String putanja = "backup_parfemi.xml";
            XmlExportUtil.exportParfemi(parfemRepo.findAll(), putanja);
            logger.log("admin", "XML_BACKUP", "Backup spremljen u: " + putanja);
            lblStatus.setStyle("-fx-text-fill: green;");
            lblStatus.setText("Backup spremljen: " + new File(putanja).getAbsolutePath());
        } catch (Exception e) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Greska pri backupu: " + e.getMessage());
        }
    }

    @FXML
    public void handleUpravljajParfemima() {
        otvoriFormu("/fxml/parfem.fxml", "Upravljanje parfemima");
    }

    @FXML
    public void handleUpravljajBrendovima() {
        otvoriFormu("/fxml/brend.fxml", "Upravljanje brendovima");
    }

    @FXML
    public void handleUpravljajNotama() {
        otvoriFormu("/fxml/nota.fxml", "Upravljanje mirisnim notama");
    }

    @FXML
    public void handleUpravljajParfumerima() {
        otvoriFormu("/fxml/parfumer.fxml", "Upravljanje parfumerima");
    }

    @FXML
    public void handleUpravljajKategorijama() {
        otvoriFormu("/fxml/kategorija.fxml", "Upravljanje kategorijama");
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
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Greska pri otvaranju forme: " + e.getMessage());
        }
    }
}