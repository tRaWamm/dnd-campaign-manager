package ru.sfedu.dndcampaign.utils;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import ru.sfedu.dndcampaign.Constants;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ConfigUtilTest {

    @After
    public void clearCustomProperties() {
        System.clearProperty(Constants.PROP_CONFIG_PROPERTIES);
        System.clearProperty(Constants.PROP_CONFIG_YML);
        System.clearProperty(Constants.PROP_CONFIG_XML);
    }

    @Test
    public void testLoadPropertiesDefaultPositive() throws IOException {
        PropertiesConfigUtil util = new PropertiesConfigUtil();
        Properties props = util.loadProperties();
        Assert.assertEquals("data", props.getProperty("data.dir"));
    }

    @Test
    public void testLoadPropertiesFromSystemPropertyPositive() throws IOException {
        File tempFile = File.createTempFile("custom-env-", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("data.dir=custom_data\n");
        }
        System.setProperty(Constants.PROP_CONFIG_PROPERTIES, tempFile.getAbsolutePath());

        PropertiesConfigUtil util = new PropertiesConfigUtil();
        Properties props = util.loadProperties();
        Assert.assertEquals("custom_data", props.getProperty("data.dir"));
    }

    @Test(expected = IOException.class)
    public void testLoadPropertiesInvalidPathNegative() throws IOException {
        System.setProperty(Constants.PROP_CONFIG_PROPERTIES, "non_existent_path_12345.properties");
        PropertiesConfigUtil util = new PropertiesConfigUtil();
        util.loadProperties();
    }

    @Test
    public void testLoadYamlDefaultPositive() throws IOException {
        YamlConfigUtil util = new YamlConfigUtil();
        Map<String, Object> yaml = util.loadYaml();
        Assert.assertEquals("data", yaml.get("dataDir"));
    }

    @Test(expected = IOException.class)
    public void testLoadYamlInvalidPathNegative() throws IOException {
        System.setProperty(Constants.PROP_CONFIG_YML, "non_existent_path_12345.yml");
        YamlConfigUtil util = new YamlConfigUtil();
        util.loadYaml();
    }

    @Test
    public void testLoadXmlDefaultPositive() throws Exception {
        XmlConfigUtil util = new XmlConfigUtil();
        Map<String, String> xml = util.loadXml();
        Assert.assertEquals("data", xml.get("dataDir"));
    }

    @Test(expected = Exception.class)
    public void testLoadXmlInvalidPathNegative() throws Exception {
        System.setProperty(Constants.PROP_CONFIG_XML, "non_existent_path_12345.xml");
        XmlConfigUtil util = new XmlConfigUtil();
        util.loadXml();
    }

    @Test
    public void testPlanetsList() {
        List<String> planets = List.of("Земля", "Сатурн", "Марс", "Венера").stream()
                .map(String::trim)
                .collect(Collectors.toList());
        System.out.println("Planets: " + planets);
        Assert.assertEquals(4, planets.size());
        Assert.assertEquals(List.of("Земля", "Сатурн", "Марс", "Венера"), planets);
    }

    @Test
    public void testMonthsMap() {
        List<String> monthsList = List.of(
                "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
                "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
        );
        Map<Integer, String> monthsMap = IntStream.rangeClosed(1, 12)
                .boxed()
                .collect(Collectors.toMap(num -> num, num -> monthsList.get(num - 1)));
        System.out.println("Months: " + monthsMap);
        Assert.assertEquals(12, monthsMap.size());
        Assert.assertEquals("Январь", monthsMap.get(1));
        Assert.assertEquals("Декабрь", monthsMap.get(12));
    }
}