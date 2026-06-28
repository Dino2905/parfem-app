package hr.algebra.utils;

import hr.algebra.model.Korisnik;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.BorderPane;

import java.io.IOException;

public class SceneManager {

    private static SceneManager instance;
    private BorderPane mainLayout;
    private Korisnik trenutniKorisnik;

    private SceneManager() {}

    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    public void setMainLayout(BorderPane mainLayout) {
        this.mainLayout = mainLayout;
    }

    public void setTrenutniKorisnik(Korisnik korisnik) {
        this.trenutniKorisnik = korisnik;
    }

    public Korisnik getTrenutniKorisnik() {
        return trenutniKorisnik;
    }

    public void prikaziSadrzaj(String fxmlPutanja) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlPutanja)
            );
            mainLayout.setCenter(loader.load());
        } catch (IOException e) {
            throw new RuntimeException("Greska pri ucitavanju: " + fxmlPutanja, e);
        }
    }
}