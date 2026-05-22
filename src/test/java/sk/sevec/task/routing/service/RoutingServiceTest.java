package sk.sevec.task.routing.service;

import sk.sevec.task.routing.dto.CountryRecord;
import sk.sevec.task.routing.exception.NoLandRouteException;
import sk.sevec.task.routing.exception.UnknownCountryException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RoutingServiceTest {

    private static RoutingService serviceFrom(List<CountryRecord> records) {
        return new RoutingService(CountryGraph.from(records));
    }

    @Test
    void returnsRouteThroughIntermediateNeighbour() {
        RoutingService service = serviceFrom(List.of(
                new CountryRecord("CZE", List.of("AUT")),
                new CountryRecord("AUT", List.of("CZE", "ITA")),
                new CountryRecord("ITA", List.of("AUT"))
        ));

        assertThat(service.findShortestRoute("CZE", "ITA"))
                .containsExactly("CZE", "AUT", "ITA");
    }

    @Test
    void returnsSingletonRouteWhenOriginEqualsDestination() {
        RoutingService service = serviceFrom(List.of(
                new CountryRecord("CZE", List.of("AUT"))
        ));

        assertThat(service.findShortestRoute("CZE", "CZE")).containsExactly("CZE");
    }

    @Test
    void choosesShortestPathWhenMultipleExist() {
        // Long path: A -> B -> C -> D, Short path: A -> E -> D
        RoutingService service = serviceFrom(List.of(
                new CountryRecord("AAA", List.of("BBB", "EEE")),
                new CountryRecord("BBB", List.of("AAA", "CCC")),
                new CountryRecord("CCC", List.of("BBB", "DDD")),
                new CountryRecord("DDD", List.of("CCC", "EEE")),
                new CountryRecord("EEE", List.of("AAA", "DDD"))
        ));

        assertThat(service.findShortestRoute("AAA", "DDD"))
                .containsExactly("AAA", "EEE", "DDD");
    }

    @Test
    void throwsNoLandRouteForIsolatedDestination() {
        RoutingService service = serviceFrom(List.of(
                new CountryRecord("CZE", List.of("AUT")),
                new CountryRecord("AUT", List.of("CZE")),
                new CountryRecord("ISL", List.of())
        ));

        assertThatThrownBy(() -> service.findShortestRoute("CZE", "ISL"))
                .isInstanceOf(NoLandRouteException.class)
                .hasMessageContaining("CZE")
                .hasMessageContaining("ISL");
    }

    @Test
    void throwsUnknownCountryForMissingOrigin() {
        RoutingService service = serviceFrom(List.of(
                new CountryRecord("CZE", List.of("AUT")),
                new CountryRecord("AUT", List.of("CZE"))
        ));

        assertThatThrownBy(() -> service.findShortestRoute("XYZ", "CZE"))
                .isInstanceOf(UnknownCountryException.class);
    }

    @Test
    void throwsUnknownCountryForMissingDestination() {
        RoutingService service = serviceFrom(List.of(
                new CountryRecord("CZE", List.of("AUT")),
                new CountryRecord("AUT", List.of("CZE"))
        ));

        assertThatThrownBy(() -> service.findShortestRoute("CZE", "XYZ"))
                .isInstanceOf(UnknownCountryException.class);
    }

    @Test
    void inputIsNormalizedToUpperCase() {
        RoutingService service = serviceFrom(List.of(
                new CountryRecord("CZE", List.of("AUT")),
                new CountryRecord("AUT", List.of("CZE", "ITA")),
                new CountryRecord("ITA", List.of("AUT"))
        ));

        assertThat(service.findShortestRoute("cze", "ita"))
                .containsExactly("CZE", "AUT", "ITA");
    }

    @Test
    void picksOptimalMeetingWhenMultipleCandidatesShareALevel() {
        // Topology designed to expose a bidirectional-BFS bug where the first
        // meeting found is not the shortest. Two candidate meeting nodes appear
        // in the same forward-expansion level but have different backward depths.
        //
        //     A -- B -- C -- D
        //     |              |
        //     X -- Y -- Z -- D     (longer alt branch)
        //
        // Shortest A -> D is 3 hops via B,C. A naive bidirectional BFS that
        // returns the first intersection might pick the wrong meeting node.
        RoutingService service = serviceFrom(List.of(
                new CountryRecord("AAA", List.of("BBB", "XXX")),
                new CountryRecord("BBB", List.of("AAA", "CCC")),
                new CountryRecord("CCC", List.of("BBB", "DDD")),
                new CountryRecord("DDD", List.of("CCC", "ZZZ")),
                new CountryRecord("XXX", List.of("AAA", "YYY")),
                new CountryRecord("YYY", List.of("XXX", "ZZZ")),
                new CountryRecord("ZZZ", List.of("YYY", "DDD"))
        ));

        List<String> route = service.findShortestRoute("AAA", "DDD");

        // Both paths have length 4 (A,B,C,D) and (A,X,Y,Z,D) length 5. Shortest = 4.
        assertThat(route).hasSize(4);
        assertThat(route.get(0)).isEqualTo("AAA");
        assertThat(route.get(route.size() - 1)).isEqualTo("DDD");
    }

    @Test
    void resolvesLongerRealisticRoute() {
        // PRT -> ESP -> FRA -> ITA
        RoutingService service = serviceFrom(List.of(
                new CountryRecord("PRT", List.of("ESP")),
                new CountryRecord("ESP", List.of("PRT", "FRA", "AND")),
                new CountryRecord("FRA", List.of("ESP", "ITA", "DEU", "BEL")),
                new CountryRecord("ITA", List.of("FRA", "AUT", "CHE")),
                new CountryRecord("AND", List.of("ESP", "FRA")),
                new CountryRecord("DEU", List.of("FRA")),
                new CountryRecord("BEL", List.of("FRA")),
                new CountryRecord("AUT", List.of("ITA")),
                new CountryRecord("CHE", List.of("ITA"))
        ));

        assertThat(service.findShortestRoute("PRT", "ITA"))
                .containsExactly("PRT", "ESP", "FRA", "ITA");
    }
}
