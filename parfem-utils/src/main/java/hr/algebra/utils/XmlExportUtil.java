package hr.algebra.utils;

import hr.algebra.model.MirisNota;
import hr.algebra.model.Parfem;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.util.List;

public class XmlExportUtil {

    private XmlExportUtil() {}

    public static void exportParfemi(List<Parfem> parfemi, String putanja) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("parfemi");
            doc.appendChild(root);

            for (Parfem p : parfemi) {
                Element parfemEl = doc.createElement("parfem");

                dodajElement(doc, parfemEl, "id", String.valueOf(p.getId()));
                dodajElement(doc, parfemEl, "naziv", p.getNaziv());
                dodajElement(doc, parfemEl, "godina",
                        p.getGodinaLansiranja() != null ?
                                String.valueOf(p.getGodinaLansiranja()) : "");
                dodajElement(doc, parfemEl, "koncentracija",
                        p.getKoncentracija() != null ?
                                p.getKoncentracija().name() : "");
                dodajElement(doc, parfemEl, "trajnost",
                        p.getTrajnostSati() != null ?
                                String.valueOf(p.getTrajnostSati()) : "");
                dodajElement(doc, parfemEl, "brend",
                        p.getBrend() != null ? p.getBrend().getNaziv() : "");
                dodajElement(doc, parfemEl, "parfumer",
                        p.getParfumer() != null ? p.getParfumer().toString() : "");
                dodajElement(doc, parfemEl, "kategorija",
                        p.getKategorija() != null ? p.getKategorija().getNaziv() : "");

                Element noteEl = doc.createElement("mirisne_note");
                if (p.getNote() != null) {
                    for (MirisNota nota : p.getNote()) {
                        Element notaEl = doc.createElement("nota");
                        dodajElement(doc, notaEl, "naziv", nota.getNaziv());
                        dodajElement(doc, notaEl, "tip", nota.getTip());
                        noteEl.appendChild(notaEl);
                    }
                }
                parfemEl.appendChild(noteEl);
                root.appendChild(parfemEl);
            }

            Transformer transformer = TransformerFactory.newInstance()
                    .newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(
                    "{http://xml.apache.org/xslt}indent-amount", "4"
            );
            transformer.transform(
                    new DOMSource(doc),
                    new StreamResult(new File(putanja))
            );

        } catch (Exception e) {
            throw new RuntimeException("Greska pri XML exportu!", e);
        }
    }

    private static void dodajElement(Document doc, Element parent,
                                     String naziv, String vrijednost) {
        Element el = doc.createElement(naziv);
        el.setTextContent(vrijednost != null ? vrijednost : "");
        parent.appendChild(el);
    }
}