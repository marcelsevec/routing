package sk.sevec.task.routing.service;

import sk.sevec.task.routing.dto.CountryRecord;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CountryGraphTest {

    @Test
    void buildsAdjacencyFromRecords() {
        CountryGraph graph = CountryGraph.from(List.of(
                new CountryRecord("CZE", List.of("AUT", "DEU", "POL", "SVK")),
                new CountryRecord("AUT", List.of("CZE", "DEU", "HUN", "ITA", "LIE", "SVK", "SVN", "CHE")),
                new CountryRecord("ITA", List.of("AUT", "FRA", "SMR", "SVN", "CHE", "VAT"))
        ));

        assertThat(graph.size()).isEqualTo(3);
        assertThat(graph.contains("CZE")).isTrue();
        assertThat(graph.neighbours("CZE")).contains("AUT", "DEU", "POL", "SVK");
        assertThat(graph.neighbours("ITA")).contains("AUT");
    }

    @Test
    void countryWithoutBordersBecomesIsolatedNode() {
        CountryGraph graph = CountryGraph.from(List.of(
                new CountryRecord("ISL", List.of()),
                new CountryRecord("CZE", List.of("DEU"))
        ));

        assertThat(graph.contains("ISL")).isTrue();
        assertThat(graph.neighbours("ISL")).isEmpty();
    }

    @Test
    void nullBordersAreTreatedAsEmpty() {
        CountryGraph graph = CountryGraph.from(List.of(
                new CountryRecord("ATA", null)
        ));

        assertThat(graph.contains("ATA")).isTrue();
        assertThat(graph.neighbours("ATA")).isEmpty();
    }

    @Test
    void nullCollectionProducesEmptyGraph() {
        CountryGraph graph = CountryGraph.from(null);

        assertThat(graph.size()).isZero();
        assertThat(graph.contains("CZE")).isFalse();
        assertThat(graph.neighbours("CZE")).isEmpty();
    }

    @Test
    void emptyCollectionProducesEmptyGraph() {
        CountryGraph graph = CountryGraph.from(List.of());

        assertThat(graph.size()).isZero();
    }

    @Test
    void nullRecordsInsideCollectionAreSkipped() {
        // Arrays.asList allows nulls (List.of does not).
        CountryGraph graph = CountryGraph.from(Arrays.asList(
                new CountryRecord("CZE", List.of("DEU")),
                null,
                new CountryRecord("DEU", List.of("CZE"))
        ));

        assertThat(graph.size()).isEqualTo(2);
        assertThat(graph.contains("CZE")).isTrue();
        assertThat(graph.contains("DEU")).isTrue();
    }

    @Test
    void recordsWithNullCca3AreSkipped() {
        CountryGraph graph = CountryGraph.from(List.of(
                new CountryRecord(null, List.of("DEU")),
                new CountryRecord("CZE", List.of("DEU"))
        ));

        assertThat(graph.size()).isEqualTo(1);
        assertThat(graph.contains("CZE")).isTrue();
    }

    @Test
    void nullEntriesInBordersListAreFilteredOut() {
        CountryGraph graph = CountryGraph.from(List.of(
                new CountryRecord("CZE", Arrays.asList("AUT", null, "DEU", null))
        ));

        assertThat(graph.neighbours("CZE")).containsExactlyInAnyOrder("AUT", "DEU");
    }

    @Test
    void neighbourSetIsImmutable() {
        CountryGraph graph = CountryGraph.from(List.of(
                new CountryRecord("CZE", List.of("DEU"))
        ));

        assertThat(graph.neighbours("CZE")).containsExactly("DEU");
        org.junit.jupiter.api.Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> graph.neighbours("CZE").add("XXX")
        );
    }
}
