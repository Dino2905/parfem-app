package hr.algebra.utils;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;

public class ConfigReader {

    private static ConfigReader instance;

    private String dbUrl;
    private String dbUsername;
    private String dbPassword;
    private double windowWidth;
    private double windowHeight;

    private ConfigReader() {
        try {
            InputStream is = getClass().getResourceAsStream("/config.xml");
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();

            Element database = (Element) doc.getElementsByTagName("database").item(0);
            dbUrl = database.getElementsByTagName("url").item(0).getTextContent();
            dbUsername = database.getElementsByTagName("username").item(0).getTextContent();
            dbPassword = database.getElementsByTagName("password").item(0).getTextContent();

            Element window = (Element) doc.getElementsByTagName("window").item(0);
            windowWidth = Double.parseDouble(
                    window.getElementsByTagName("width").item(0).getTextContent()
            );
            windowHeight = Double.parseDouble(
                    window.getElementsByTagName("height").item(0).getTextContent()
            );

        } catch (Exception e) {
            throw new RuntimeException("Greska pri citanju config.xml!", e);
        }
    }

    public static ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
        }
        return instance;
    }

    public String getDbUrl() { return dbUrl; }
    public String getDbUsername() { return dbUsername; }
    public String getDbPassword() { return dbPassword; }
    public double getWindowWidth() { return windowWidth; }
    public double getWindowHeight() { return windowHeight; }
}