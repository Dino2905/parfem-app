package hr.algebra.utils;

import hr.algebra.model.Kategorija;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class RssCategoryParser {

    private RssCategoryParser() {}

    public enum RssTag {
        TITLE("title"),
        DESCRIPTION("description"),
        ITEM("item");

        private final String tagName;

        RssTag(String tagName) {
            this.tagName = tagName;
        }

        public String getTagName() {
            return tagName;
        }
    }

    public static List<Kategorija> parseKategorijeIzRss(String rssUrl) {
        List<Kategorija> kategorije = new ArrayList<>();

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
            InputStream is = new URL(rssUrl).openStream();
            Document doc = builder.parse(is);

            NodeList items = doc.getElementsByTagName(RssTag.ITEM.getTagName());

            for (int i = 0; i < items.getLength() && i < 5; i++) {
                Element item = (Element) items.item(i);
                NodeList titleNodes = item.getElementsByTagName(
                        RssTag.TITLE.getTagName()
                );
                if (titleNodes.getLength() > 0) {
                    String naziv = titleNodes.item(0).getTextContent().trim();
                    if (!naziv.isEmpty()) {
                        kategorije.add(new Kategorija(null, naziv));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("RSS parsing greska: " + e.getMessage());
        }

        return kategorije;
    }
}