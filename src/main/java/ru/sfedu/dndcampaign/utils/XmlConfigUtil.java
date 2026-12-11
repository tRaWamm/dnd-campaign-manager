package ru.sfedu.dndcampaign.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import ru.sfedu.dndcampaign.Constants;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class XmlConfigUtil {
    private static final Logger log = LogManager.getLogger(XmlConfigUtil.class);

    public Map<String, String> loadXml() throws Exception {
        String customPath = System.getProperty(Constants.PROP_CONFIG_XML);
        log.debug("loadXml[0]: property '{}' = '{}'", Constants.PROP_CONFIG_XML, customPath);

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        Document document;
        try {
            if (customPath != null && !customPath.isBlank()) {
                log.debug("Loading external XML file from path: {}", customPath);
                document = builder.parse(new File(customPath));
            } else {
                log.debug("Loading default XML resource from classpath: {}", Constants.DEFAULT_CONFIG_XML);
                try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(Constants.DEFAULT_CONFIG_XML)) {
                    if (inputStream == null) {
                        log.error("Default XML resource not found: {}", Constants.DEFAULT_CONFIG_XML);
                        throw new IOException("Default XML configuration not found: " + Constants.DEFAULT_CONFIG_XML);
                    }
                    document = builder.parse(inputStream);
                }
            }
        } catch (Exception ex) {
            log.error("Failed to load XML configuration: {}", ex.getMessage(), ex);
            throw ex;
        }

        Map<String, String> result = new HashMap<>();
        NodeList childNodes = document.getDocumentElement().getChildNodes();
        for (int i = 0; i < childNodes.getLength(); i++) {
            Node node = childNodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                result.put(node.getNodeName(), node.getTextContent().trim());
            }
        }

        log.info("Successfully loaded XML configuration with {} keys", result.size());
        return result;
    }
}