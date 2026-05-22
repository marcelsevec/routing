package sk.sevec.task.routing.controller;

import sk.sevec.task.routing.dto.CountryRecord;
import sk.sevec.task.routing.service.CountryGraph;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RoutingControllerTests {

    @Autowired
    MockMvc mockMvc;

    @TestConfiguration
    static class TestGraphConfig {
        @Bean
        CountryGraph countryGraph() {
            return CountryGraph.from(List.of(
                    new CountryRecord("CZE", List.of("AUT", "DEU", "POL", "SVK")),
                    new CountryRecord("AUT", List.of("CZE", "DEU", "ITA", "SVK", "SVN")),
                    new CountryRecord("ITA", List.of("AUT", "FRA", "SVN", "CHE")),
                    new CountryRecord("DEU", List.of("CZE", "AUT", "FRA", "POL")),
                    new CountryRecord("POL", List.of("CZE", "DEU", "SVK")),
                    new CountryRecord("SVK", List.of("CZE", "AUT", "POL", "HUN")),
                    new CountryRecord("SVN", List.of("AUT", "ITA", "HUN")),
                    new CountryRecord("FRA", List.of("ITA", "DEU", "BEL", "ESP")),
                    new CountryRecord("CHE", List.of("ITA")),
                    new CountryRecord("HUN", List.of("AUT", "SVK", "SVN")),
                    new CountryRecord("BEL", List.of("FRA")),
                    new CountryRecord("ESP", List.of("FRA", "PRT")),
                    new CountryRecord("PRT", List.of("ESP")),
                    new CountryRecord("ISL", List.of())
            ));
        }
    }

    @Test
    void returnsRouteForExistingPath() throws Exception {
        mockMvc.perform(get("/routing/CZE/ITA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route").isArray())
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"))
                .andExpect(jsonPath("$.route[2]").value("ITA"));
    }

    @Test
    void returnsSingletonRouteWhenOriginEqualsDestination() throws Exception {
        mockMvc.perform(get("/routing/CZE/CZE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route.length()").value(1));
    }

    @Test
    void returnsBadRequestForUnreachableIsland() throws Exception {
        mockMvc.perform(get("/routing/CZE/ISL"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsBadRequestForUnknownCountry() throws Exception {
        mockMvc.perform(get("/routing/XYZ/CZE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void resolvesLongerRouteAcrossEurope() throws Exception {
        mockMvc.perform(get("/routing/PRT/ITA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("PRT"))
                .andExpect(jsonPath("$.route[1]").value("ESP"))
                .andExpect(jsonPath("$.route[2]").value("FRA"))
                .andExpect(jsonPath("$.route[3]").value("ITA"));
    }
}
