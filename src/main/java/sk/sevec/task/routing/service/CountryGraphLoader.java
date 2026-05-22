package sk.sevec.task.routing.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import sk.sevec.task.routing.config.CountryDataProperties;
import sk.sevec.task.routing.dto.CountryRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

@Configuration
@Profile("!test")
public class CountryGraphLoader {

    private static final Logger log = LoggerFactory.getLogger(CountryGraphLoader.class);

    @Bean
    public CountryGraph countryGraph(RestClient countriesRestClient,
                                     CountryDataProperties properties,
                                     ObjectMapper objectMapper) throws Exception {
        log.info("Loading country data from {}", properties.url());


        String body = countriesRestClient.get()
                .uri(properties.url())
                .retrieve()
                .body(String.class);

        Objects.requireNonNull(body, "Country data response was empty");

        List<CountryRecord> records = objectMapper.readValue(
                body,
                new TypeReference<List<CountryRecord>>() {});

        CountryGraph graph = CountryGraph.from(records);
        log.info("Loaded {} countries into routing graph", graph.size());
        return graph;
    }
}
