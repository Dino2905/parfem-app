package hr.algebra.controller;

import hr.algebra.dao.DatabaseConnection;
import hr.algebra.dao.impl.*;
import hr.algebra.model.Brend;
import hr.algebra.model.Kategorija;
import hr.algebra.model.MirisNota;
import hr.algebra.utils.ActionLogger;
import hr.algebra.utils.SceneManager;
import hr.algebra.utils.XmlExportUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import java.io.File;
import java.sql.CallableStatement;
import java.util.Optional;

import java.util.List;

public class AdminController {

    private static final String STYLE_RED = "-fx-text-fill: red;";
    private static final String STYLE_GREEN = "-fx-text-fill: green;";
    private static final String TIP_GORNJA = "GORNJA";
    private static final String TIP_SREDNJA = "SREDNJA";
    private static final String TIP_BAZNA = "BAZNA";
    private static final String KORISNIK_ADMIN = "admin";

    @FXML private Label lblStatus;

    private final ActionLogger logger = ActionLogger.getInstance();
    private final ParfemRepositoryImpl parfemRepo = new ParfemRepositoryImpl();
    private final BrendRepositoryImpl brendRepo = new BrendRepositoryImpl();
    private final KategorijaRepositoryImpl kategorijaRepo = new KategorijaRepositoryImpl();
    private final MirisNotaRepositoryImpl notaRepo = new MirisNotaRepositoryImpl();

    @FXML
    public void handleObrisiSve() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Potvrda brisanja");
        alert.setHeaderText("Brisanje svih podataka");
        alert.setContentText("Jeste li sigurni da zelite obrisati SVE podatke?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try (CallableStatement cs =
                         DatabaseConnection.getInstance()
                                 .getConnection()
                                 .prepareCall("CALL obrisi_sve_podatke()")) {
                cs.execute();
                logger.log(KORISNIK_ADMIN, "OBRISI_SVE", "Obrisani svi podaci");
                lblStatus.setStyle(STYLE_GREEN);
                lblStatus.setText("Svi podaci su obrisani!");
            } catch (Exception e) {
                lblStatus.setStyle(STYLE_RED);
                lblStatus.setText("Greska pri brisanju: " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleUcitajPodatke() {
        try {
            if (kategorijaRepo.findAll().isEmpty()) {
                kategorijaRepo.save(new Kategorija(null, "Muski"));
                kategorijaRepo.save(new Kategorija(null, "Zenski"));
                kategorijaRepo.save(new Kategorija(null, "Unisex"));
                kategorijaRepo.save(new Kategorija(null, "Nisni"));
            }

            if (notaRepo.findAll().isEmpty()) {
                notaRepo.save(new MirisNota(null, "Bergamot", TIP_GORNJA, "Svjez citrusni miris"));
                notaRepo.save(new MirisNota(null, "Limun", TIP_GORNJA, "Lagani citrus"));
                notaRepo.save(new MirisNota(null, "Ruza", TIP_SREDNJA, "Cvjetni miris ruze"));
                notaRepo.save(new MirisNota(null, "Jasmin", TIP_SREDNJA, "Intenzivni cvjetni miris"));
                notaRepo.save(new MirisNota(null, "Sandalovina", TIP_BAZNA, "Toplo drveni miris"));
                notaRepo.save(new MirisNota(null, "Mosus", TIP_BAZNA, "Zemljani duboki miris"));
                notaRepo.save(new MirisNota(null, "Vanilija", TIP_BAZNA, "Slatki topli miris"));
            }

            if (brendRepo.findAll().isEmpty()) {
                List<Brend> brendoviOnline =
                        hr.algebra.utils.JsonBrendParser.dohvatiBrendoveIzOnlineIzvora();

                if (!brendoviOnline.isEmpty()) {
                    brendoviOnline.forEach(brendRepo::save);
                    logger.log(KORISNIK_ADMIN, "UCITAJ_BRENDOVE",
                            "Ucitano " + brendoviOnline.size() + " brendova iz online izvora");
                } else {
                    // Fallback ako nema interneta
                    brendRepo.save(new Brend(null, "Chanel", "Francuska", ""));
                    brendRepo.save(new Brend(null, "Dior", "Francuska", ""));
                    brendRepo.save(new Brend(null, "Gucci", "Italija", ""));
                    brendRepo.save(new Brend(null, "Versace", "Italija", ""));
                    brendRepo.save(new Brend(null, "Calvin Klein", "SAD", ""));
                }
            }

            logger.log(KORISNIK_ADMIN, "UCITAJ_PODATKE", "Ucitani pocetni podaci");
            lblStatus.setStyle(STYLE_GREEN);
            lblStatus.setText("Pocetni podaci ucitani uspjesno!");
        } catch (Exception e) {
            lblStatus.setStyle(STYLE_RED);
            lblStatus.setText("Greska pri ucitavanju: " + e.getMessage());
        }
    }

    @FXML
    public void handleXmlBackup() {
        try {
            String putanja = "backup_parfemi.xml";
            XmlExportUtil.exportParfemi(parfemRepo.findAll(), putanja);
            logger.log(KORISNIK_ADMIN, "XML_BACKUP", "Backup spremljen");
            lblStatus.setStyle(STYLE_GREEN);
            lblStatus.setText("Backup spremljen: " + new File(putanja).getAbsolutePath());
        } catch (Exception e) {
            lblStatus.setStyle(STYLE_RED);
            lblStatus.setText("Greska pri backupu: " + e.getMessage());
        }
    }

    @FXML
    public void handleUpravljajParfemima() {
        SceneManager.getInstance().prikaziSadrzaj("/fxml/parfem.fxml");
    }

    @FXML
    public void handleUpravljajBrendovima() {
        SceneManager.getInstance().prikaziSadrzaj("/fxml/brend.fxml");
    }

    @FXML
    public void handleUpravljajNotama() {
        SceneManager.getInstance().prikaziSadrzaj("/fxml/nota.fxml");
    }

    @FXML
    public void handleUpravljajParfumerima() {
        SceneManager.getInstance().prikaziSadrzaj("/fxml/parfumer.fxml");
    }

    @FXML
    public void handleUpravljajKategorijama() {
        SceneManager.getInstance().prikaziSadrzaj("/fxml/kategorija.fxml");
    }
}