package hr.algebra.utils;

import hr.algebra.model.Brend;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.List;

public class JsonBrendParser {

    private static final String API_URL =
            "https://restcountries.com/v3.1/region/europe?fields=name,region";

    private JsonBrendParser() {}

    public static List<Brend> dohvatiBrendoveIzOnlineIzvora() {
        List<Brend> brendovi = new ArrayList<>();

        try {
            HttpURLConnection conn = (HttpURLConnection)
                    new URL(API_URL).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();

            String json = sb.toString();

            // Parsiraj JSON ručno — izvuci "common" nazive
            String[] dijelovi = json.split("\"common\":\"");
            for (int i = 1; i < dijelovi.length && brendovi.size() < 5; i++) {
                String naziv = dijelovi[i].split("\"")[0];
                if (!naziv.isEmpty()) {
                    brendovi.add(new Brend(null, naziv, "Europa", ""));
                }
            }

        } catch (Exception e) {
            System.out.println("JSON parsing greska: " + e.getMessage());
        }

        return brendovi;
    }
}