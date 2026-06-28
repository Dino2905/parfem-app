package hr.algebra.utils;

import hr.algebra.model.Brend;
import hr.algebra.model.MirisNota;
import hr.algebra.model.Parfem;
import hr.algebra.model.enums.Koncentracija;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class JsonBrendParser {

    private static final String RSS_URL =
            "https://www.fragrantica.com/rss/recent-perfumes.xml";

    private JsonBrendParser() {}

    public static List<Brend> dohvatiBrendoveIzOnlineIzvora() {
        List<Brend> brendovi = new ArrayList<>();

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(
                    "http://apache.org/xml/features/disallow-doctype-decl", false
            );
            factory.setFeature(
                    "http://xml.org/sax/features/external-general-entities", false
            );
            factory.setFeature(
                    "http://xml.org/sax/features/external-parameter-entities", false
            );

            DocumentBuilder builder = factory.newDocumentBuilder();
            InputStream is = new URL(RSS_URL).openStream();
            Document doc = builder.parse(is);

            NodeList items = doc.getElementsByTagName("item");

            for (int i = 0; i < items.getLength() && brendovi.size() < 5; i++) {
                Element item = (Element) items.item(i);
                NodeList titleNodes = item.getElementsByTagName("title");
                if (titleNodes.getLength() > 0) {
                    String title = titleNodes.item(0).getTextContent().trim();
                    // Format je "Naziv parfema by Brend"
                    if (title.contains(" by ")) {
                        String brend = title.split(" by ")[1].trim();
                        // Provjeri nije li duplikat
                        boolean postoji = brendovi.stream()
                                .anyMatch(b -> b.getNaziv().equals(brend));
                        if (!postoji && !brend.isEmpty()) {
                            brendovi.add(new Brend(null, brend, "", ""));
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("RSS parsing greska: " + e.getMessage());
        }

        return brendovi;
    }
}