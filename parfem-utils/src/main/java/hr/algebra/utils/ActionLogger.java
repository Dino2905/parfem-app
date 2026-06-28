package hr.algebra.utils;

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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ActionLogger {

    private static ActionLogger instance;
    private static final String LOG_PATH = "akcije_log.xml";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Document doc;
    private Element root;

    private ActionLogger() {
        try {
            File file = new File(LOG_PATH);
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);

            DocumentBuilder builder = factory.newDocumentBuilder();

            if (file.exists()) {
                doc = builder.parse(file);
                root = doc.getDocumentElement();
            } else {
                doc = builder.newDocument();
                root = doc.createElement("akcije");
                doc.appendChild(root);
            }
        } catch (Exception e) {
            throw new RuntimeException("Greska pri inicijalizaciji loggera!", e);
        }
    }

    public static ActionLogger getInstance() {
        if (instance == null) {
            instance = new ActionLogger();
        }
        return instance;
    }

    public void log(String korisnik, String akcija, String detalji) {
        try {
            Element akcijaEl = doc.createElement("akcija");

            Element vrijemeEl = doc.createElement("vrijeme");
            vrijemeEl.setTextContent(
                    LocalDateTime.now(java.time.ZoneId.of("Europe/Zagreb")).format(FORMATTER)
            );

            Element korisnikEl = doc.createElement("korisnik");
            korisnikEl.setTextContent(korisnik);

            Element akcijaNameEl = doc.createElement("naziv");
            akcijaNameEl.setTextContent(akcija);

            Element detaljiEl = doc.createElement("detalji");
            detaljiEl.setTextContent(detalji);

            akcijaEl.appendChild(vrijemeEl);
            akcijaEl.appendChild(korisnikEl);
            akcijaEl.appendChild(akcijaNameEl);
            akcijaEl.appendChild(detaljiEl);
            root.appendChild(akcijaEl);

            spremiLog();
        } catch (Exception e) {
            throw new RuntimeException("Greska pri loggiranju akcije!", e);
        }
    }

    private void spremiLog() {
        try {

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            transformerFactory.setAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_DTD, "");
            transformerFactory.setAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
            Transformer transformer = transformerFactory.newTransformer();

            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(
                    "{http://xml.apache.org/xslt}indent-amount", "4"
            );
            transformer.transform(
                    new DOMSource(doc),
                    new StreamResult(new File(LOG_PATH))
            );
        } catch (Exception e) {
            throw new RuntimeException("Greska pri spremanju loga!", e);
        }
    }
}