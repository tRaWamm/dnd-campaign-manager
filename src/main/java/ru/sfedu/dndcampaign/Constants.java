package ru.sfedu.dndcampaign;

public final class Constants {
    public static final String PROP_CONFIG_PROPERTIES = "ru.sfedu.dndcampaign.config.properties";
    public static final String PROP_CONFIG_YML = "ru.sfedu.dndcampaign.config.yml";
    public static final String PROP_CONFIG_XML = "ru.sfedu.dndcampaign.config.xml";

    public static final String DEFAULT_CONFIG_PROPERTIES = "config/environment.properties";
    public static final String DEFAULT_CONFIG_YML = "config/environment.yml";
    public static final String DEFAULT_CONFIG_XML = "config/environment.xml";

    public static final String DEFAULT_ACTOR = "system";
    public static final String DEFAULT_MONGO_URI = "mongodb://localhost:27017";
    public static final String DEFAULT_MONGO_DB = "dnd_campaign_history";
    public static final String DEFAULT_HISTORY_COLLECTION = "history";

    private Constants() {
    }
}