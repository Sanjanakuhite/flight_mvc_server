package com.example.travelmcp.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "rapidapi")
public class RapidApiProperties {

    @NotBlank
    private String key;

    @NotBlank
    private String host;

    @NotBlank
    private String baseUrl = "https://flights-scraper-real-time.p.rapidapi.com";

    private String autocompletePath = "/flights/auto-complete";
    private String searchOneWayPath = "/flights/search-oneway";

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getAutocompletePath() {
        return autocompletePath;
    }

    public void setAutocompletePath(String autocompletePath) {
        this.autocompletePath = autocompletePath;
    }

    public String getSearchOneWayPath() {
        return searchOneWayPath;
    }

    public void setSearchOneWayPath(String searchOneWayPath) {
        this.searchOneWayPath = searchOneWayPath;
    }
}
