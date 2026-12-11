package ru.sfedu.dndcampaign.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.dndcampaign.Constants;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class YamlConfigUtil {
    private static final Logger log = LogManager.getLogger(YamlConfigUtil.class);
    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());

    @SuppressWarnings("unchecked")
    public Map<String, Object> loadYaml() throws IOException {
        String customPath = System.getProperty(Constants.PROP_CONFIG_YML);
        log.debug("loadYaml[0]: property '{}' = '{}'", Constants.PROP_CONFIG_YML, customPath);

        Map<String, Object> configMap;
        try {
            if (customPath != null && !customPath.isBlank()) {
                log.debug("Loading external YAML file from path: {}", customPath);
                configMap = yamlMapper.readValue(new File(customPath), Map.class);
            } else {
                log.debug("Loading default YAML resource from classpath: {}", Constants.DEFAULT_CONFIG_YML);
                try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(Constants.DEFAULT_CONFIG_YML)) {
                    if (inputStream == null) {
                        log.error("Default YAML resource not found: {}", Constants.DEFAULT_CONFIG_YML);
                        throw new IOException("Default YAML configuration not found: " + Constants.DEFAULT_CONFIG_YML);
                    }
                    configMap = yamlMapper.readValue(inputStream, Map.class);
                }
            }
        } catch (IOException ex) {
            log.error("Failed to load YAML configuration: {}", ex.getMessage(), ex);
            throw ex;
        }

        log.info("Successfully loaded YAML configuration with {} keys", configMap.size());
        return configMap;
    }
}