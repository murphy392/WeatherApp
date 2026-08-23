package com.example.weather.service;

import java.net.URI;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.example.weather.model.enums.StateCodes;
import com.example.weather.model.geo.location.Location;
import com.example.weather.model.geo.zip.ZipResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Service class for geographical data handling. Implements a call to the
 * OpenWeatherMap geo ZIP endpoint.
 */
@Service
public class GeoService {

    private static final Logger log = LoggerFactory.getLogger(GeoService.class);

    private final RestTemplate restTemplate;
    private final String geoBaseUrl;
    private final String apiKey;

    public GeoService(@Value("${weather.geo.base-url}") String geoBaseUrl,
            @Value("${weather.api.key}") String apiKey) {
        this.restTemplate = new RestTemplate();
        this.geoBaseUrl = geoBaseUrl;
        this.apiKey = apiKey;
        log.info("GeoService initialized with geoBaseUrl={}", this.geoBaseUrl);
    }

    /*
     * Calls: http://api.openweathermap.org/geo/1.0/zip?zip={zip code},{country code}&appid={API key}
     * Returns a mapped ZipResponse object or null if not found.
     */
    public ZipResponse getLocationByZip(String zip, String country) {
        if (zip == null || zip.trim().isEmpty()) {
            throw new IllegalArgumentException("zip must be provided");
        }

        String zipParam = zip + (country != null && !country.isBlank() ? "," + country : "");

        // Build and URL-encode the query parameter safely
        String encodedZip = java.net.URLEncoder.encode(zipParam, java.nio.charset.StandardCharsets.UTF_8);
        String uri = String.format("%s/zip?zip=%s&appid=%s", geoBaseUrl, encodedZip, apiKey);
        log.info("Requesting geo ZIP lookup: {}", uri);

        try {
            return restTemplate.getForObject(uri, ZipResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("No location found for zip={}, country={}", zip, country);
            return null;
        } catch (Exception e) {
            log.error("Error calling geo ZIP endpoint", e);
            throw e;
        }
    }

    // Backwards-compatible convenience method (preserves earlier int-based signature)
    public ZipResponse getLocationByZip(String zip) {

        if (zip == null || zip.trim().isEmpty()) {
            throw new IllegalArgumentException("zip must be provided");
        }

        String zipParam = zip;
        // String encodedZip = java.net.URLEncoder.encode(zipParam, java.nio.charset.StandardCharsets.UTF_8);
        String uri = String.format("%s/zip?zip=%s&appid=%s", geoBaseUrl, zipParam, apiKey);
        log.info("Requesting geo ZIP lookup: {}", uri);

        try {
            return restTemplate.getForObject(uri, ZipResponse.class);
        } catch (HttpClientErrorException e) {
            log.warn("No location found for zip={}", zip);
            return null;
        } catch (Exception e) {
            log.error("Error calling geo ZIP endpoint", e);
            throw e;
        }
    }

    private List<Location> fetchLocationsByQuery(String city, String state, String country) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append(city);
        if (state != null && !state.isBlank()) {
            // convert two-letter code to full name if possible
            StateCodes sc = StateCodes.fromCode(state);
            String stateForQuery = (sc != null) ? sc.getName() : state;
            log.debug("Converted state code '{}' to StateCodes: {}", state, sc);

            sb.append(",").append(stateForQuery);
        }
        if (country != null && !country.isBlank()) {
            sb.append(",").append(country);
        }
        String cityParam = sb.toString();
        // String encoded = URLEncoder.encode(cityParam, StandardCharsets.UTF_8).replace("+", "%20");
        // String uri = String.format("%s/direct?q=%s&limit=5&appid=%s", geoBaseUrl, encoded, apiKey);

        URI uri = UriComponentsBuilder
            .fromUriString(geoBaseUrl + "/direct")
            .queryParam("q", cityParam)
            .queryParam("limit", 5)
            .queryParam("appid", apiKey)
            .encode() // single correct encoding
                .build()
                .toUri();
        log.info("Requesting geo city lookup: {}", uri);

        // try {
        //     return restTemplate.getForObject(uri, LocationNameResponse[].class);
        // } catch (HttpClientErrorException.NotFound e) {
        //     log.warn("No location found for city={}, state={}, country={}", city, state, country);
        //     return null;
        // } catch (Exception e) {
        //     log.error("Error calling geo city endpoint", e);
        //     throw e;
        // }
        try {
            // get raw response so we can log it for debugging
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "WeatherApp/1.0 (+http://localhost)");
            headers.set("Accept", "application/json");
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<String> rawResp = restTemplate.exchange(uri, HttpMethod.GET, entity, String.class);
            log.debug("Upstream response status={}, headers={}, body={}", rawResp.getStatusCode(), rawResp.getHeaders(), rawResp.getBody());

            if (!rawResp.getStatusCode().is2xxSuccessful() || rawResp.getBody() == null) {
                log.warn("Upstream returned non-2xx or empty body for query='{}'", cityParam);
                return null;
            }

            ObjectMapper mapper = new ObjectMapper();
            Location[] arr = mapper.readValue(rawResp.getBody(), Location[].class);
            log.info("Parsed {} location(s) for query='{}'", (arr == null ? 0 : arr.length), cityParam);
            return List.of(arr);
        } catch (HttpClientErrorException e) {
            log.warn("Upstream error for query='{}' status={} body={}", cityParam, e.getStatusCode(), e.getResponseBodyAsString());
            return null;
        } catch (Exception e) {
            log.error("Error calling geo city endpoint", e);
            throw e;
        }
    }

    public List<Location> getLocationByCity(String city) throws Exception {
        // Implementation for city-based lookup can be added here
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("city must be provided");
        }

        List<Location> arr = fetchLocationsByQuery(city, null, null);
        if (arr == null || arr.isEmpty()) {
            log.warn("No Location found for city={}", city);
            return null;
        }
        return arr;
    }

    public List<Location> getLocationByCityState(String city, String state) throws Exception {
        // Implementation for city-based lookup can be added here
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("city must be provided");
        }

        List<Location> arr = fetchLocationsByQuery(city, state, null);
        if (arr == null || arr.isEmpty()) {
            log.warn("No Location found for city={}, state={}", city, state);
            return null;
        }
        return arr;
    }

    public List<Location> getLocationByCityStateCountry(String city, String state, String country) throws Exception {
        // Implementation for city-based lookup can be added here
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("city must be provided");
        }
        List<Location> arr = fetchLocationsByQuery(city, state, country);
        if (arr == null || arr.isEmpty()) {
            log.warn("No Location found for city={}, state={}, country={}", city, state, country);
            return null;
        }

        return arr;
    }
}
