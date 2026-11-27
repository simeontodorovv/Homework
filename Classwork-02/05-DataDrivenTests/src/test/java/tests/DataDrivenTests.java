package tests;

import data.RequestRow;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class DataDrivenTests {

    @Test
    void sampleTest() {
        List<RequestRow> rows = List.of(
                new RequestRow("Laptop not booting", "High", "Open"),
                new RequestRow("Need new mouse", "Low", "Open"),
                new RequestRow("Server is down", "Critical", "In Progress"),
                new RequestRow("VPN access", "Medium", "Resolved"),
                new RequestRow("Printer jam", "High", "Closed"));

    List<RequestRow> result = rows.stream()
            .filter(x -> Objects.equals(x.priority(), "High"))
            .sorted(Comparator.comparing(RequestRow::title))
            .toList();
        System.out.println(result);

    Boolean result2 = rows.stream()
            .filter(x -> Objects.equals(x.priority(), "High"))
            .findFirst()
            .isPresent();

    RequestRow firstRow = rows.stream()
            .filter(x -> Objects.equals(x.priority(), "High"))
            .findFirst()
            .get();

        System.out.println(firstRow);
    List<String> titles = rows.stream()
            .map(RequestRow::title)
            .toList();

        System.out.println(titles);
    }
}
