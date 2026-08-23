package com.example.weather.controller;

import java.util.List;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.weather.model.geo.location.Location;
import com.example.weather.model.geo.zip.ZipResponse;
import com.example.weather.service.GeoService;
import com.example.weather.service.WeatherService;

/*TODO: check all services to ensure proper responses, logging and error handling
 *TODO: Fix how the city,state,country endpoint is handled, so I can use each one as needed.
 *TODO: clean up how the hourly forecast is handled
*/


@RestController
@RequestMapping("/weather")
public class WeatherController {

    private final GeoService geoService;
    private final WeatherService weatherService;

    private static final Logger log = LoggerFactory.getLogger(WeatherController.class);
    private static final Logger weatherControllerLog = LoggerFactory.getLogger(WeatherController.class);

    public WeatherController(GeoService geoService, WeatherService weatherService) {
        this.geoService = geoService;
        this.weatherService = weatherService;
    }

    @GetMapping("/direct/{location}")
    public ResponseEntity<List<Location>> getCityWeatherByPath(@PathVariable("location") String location) throws Exception {
        String[] locationParts = location.split(",");
        String city = locationParts[0].trim();
        String state = locationParts.length > 1 ? locationParts[1].trim() : null;
        String country = locationParts.length > 2 ? locationParts[2].trim() : null;

        if (city == null || city.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        List<Location> resp; 
        if ((state == null || state.isBlank()) && (country == null || country.isBlank())) {
            resp = geoService.getLocationByCity(city);
        } else if (country == null || country.isBlank()) {
            resp = geoService.getLocationByCityState(city, state);
        } else {
            resp = geoService.getLocationByCityStateCountry(city, state, country);
        }

        log.debug("In WeatherController.getCityWeatherByPath - location: {}", location);
        if (resp == null || resp.isEmpty()) {
            log.debug("geoService returned null for location={}", location);
            return ResponseEntity.notFound().build();
        }
        String latLon = resp.size() > 0 ? 
            String.format("lat=%s, lon=%s", resp.get(0).getLat(), resp.get(0).getLon()) : "no coordinates";
        log.debug("Found lat/lon coordinates: {}", latLon);

        return ResponseEntity.ok(resp);
    }


    //Get Weather based on entered zip code
    @GetMapping("/zip/{zip}")
    public ResponseEntity<ZipResponse> getZipWeather(@PathVariable String zip, @RequestParam(required = false) String country) {
        ZipResponse resp = geoService.getLocationByZip(zip, country);
        log.error("In WeatherController.getZipWeather - zip: " + zip + ", country: " + country);
        if (resp == null) {
            return ResponseEntity.notFound().build();
        }
        log.info("Found location for zip {}: {}, {}", zip, resp.getName(), resp.getCountry());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/hourly")
    public ResponseEntity<JSONObject> getHourlyForecast(@RequestParam String lat, @RequestParam String lon) {
        //how should this method return?
        //what should the URI builder be?
        //parameters to add lat, long, & api key


        return ResponseEntity.ok(new JSONObject());
    }

}
