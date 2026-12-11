package ru.sfedu.dndcampaign.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.dndcampaign.Constants;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class PropertiesConfigUtil {
    private static final Logger log = LogManager.getLogger(PropertiesConfigUtil.class);

    public Properties loadProperties() throws IOException {
        String customPath = System.getProperty(Constants.PROP_CONFIG_PROPERTIES);
        log.debug("loadProperties[0]: property '{}' = '{}'", Constants.PROP_CONFIG_PROPERTIES, customPath);

        Properties properties = new Properties();
        try (InputStream inputStream = resolveInputStream(customPath, Constants.DEFAULT_CONFIG_PROPERTIES)) {
            if (inputStream == null) {
                log.error("Properties configuration stream is null");
                throw new IOException("Properties configuration not found");
            }
            properties.load(inputStream);
        } catch (IOException ex) {
            log.error("Failed to load properties configuration: {}", ex.getMessage(), ex);
            throw ex;
        }

        log.info("Successfully loaded {} properties entries", properties.size());
        return properties;
    }

    private InputStream resolveInputStream(String customPath, String defaultResource) throws IOException {
        if (customPath != null && !customPath.isBlank()) {
            log.debug("Loading external properties file from path: {}", customPath);
            return new FileInputStream(customPath);
        }
        log.debug("Loading default properties resource from classpath: {}", defaultResource);
        return getClass().getClassLoader().getResourceAsStream(defaultResource);
    }
}