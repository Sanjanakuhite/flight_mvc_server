package com.example.travelmcp.service;

import com.example.travelmcp.config.RapidApiProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Service
public class RapidApiFlightService {

    private final RestTemplate restTemplate;
    private final RapidApiProperties properties;

    public RapidApiFlightService(RapidApiProperties properties) {
        this.restTemplate = new RestTemplate();
        this.properties = properties;
    }

    public Object autocomplete(Map<String, Object> args) {
        Map<String, Object> params = new LinkedHashMap<>();
        copyIfPresent(args, params, "query", "query");
        copyIfPresent(args, params, "locale", "locale");
        copyIfPresent(args, params, "market", "market");
        copyIfPresent(args, params, "countryCode", "countryCode");
        copyIfPresent(args, params, "country_code", "country_code");
        return callGet(properties.getAutocompletePath(), params);
    }

    public Object searchOneWay(Map<String, Object> args) {
        Map<String, Object> params = new LinkedHashMap<>();

        copyIfPresent(args, params, "fromId", "fromId");
        copyIfPresent(args, params, "toId", "toId");
        copyIfPresent(args, params, "departDate", "departDate");
        copyIfPresent(args, params, "returnDate", "returnDate");
        copyIfPresent(args, params, "adults", "adults");
        copyIfPresent(args, params, "children", "children");
        copyIfPresent(args, params, "infants", "infants");
        copyIfPresent(args, params, "cabinClass", "cabinClass");
        copyIfPresent(args, params, "currencyCode", "currencyCode");
        copyIfPresent(args, params, "currency_code", "currency_code");
        copyIfPresent(args, params, "market", "market");
        copyIfPresent(args, params, "locale", "locale");
        copyIfPresent(args, params, "sortBy", "sortBy");
        copyIfPresent(args, params, "pageNo", "pageNo");
        copyIfPresent(args, params, "stops", "stops");
        copyIfPresent(args, params, "allowNearbyAirports", "allowNearbyAirports");

        Object extraParamsObj = args.get("extraParams");
        if (extraParamsObj instanceof Map<?, ?> extraParams) {
            extraParams.forEach((key, value) -> {
                if (key != null && value != null) {
                    params.put(String.valueOf(key), value);
                }
            });
        }

        return callGet(properties.getSearchOneWayPath(), params);
    }

    private Object callGet(String path, Map<String, Object> queryParams) {
        try {
            URI uri = buildUri(path, queryParams);

            RequestEntity<Void> request = RequestEntity.method(HttpMethod.GET, uri)
                    .header("x-rapidapi-key", properties.getKey())
                    .header("x-rapidapi-host", properties.getHost())
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .build();

            ResponseEntity<Object> response = restTemplate.exchange(request, Object.class);
            return response.getBody();
        } catch (RestClientException ex) {
            throw new IllegalStateException("RapidAPI call failed: " + ex.getMessage(), ex);
        }
    }

    private URI buildUri(String path, Map<String, Object> queryParams) {
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        queryParams.forEach((key, value) -> {
            if (value != null && !String.valueOf(value).isBlank()) {
                map.add(key, String.valueOf(value));
            }
        });

        return UriComponentsBuilder.fromHttpUrl(properties.getBaseUrl())
                .path(path)
                .queryParams(map)
                .build(true)
                .toUri();
    }

    private static void copyIfPresent(Map<String, Object> source, Map<String, Object> target, String sourceKey, String targetKey) {
        Object value = source.get(sourceKey);
        if (Objects.nonNull(value)) {
            target.put(targetKey, value);
        }
    }
}