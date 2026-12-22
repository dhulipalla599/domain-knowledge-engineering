package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.integration;

import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.service.WarehouseException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/** Reads sample-data/customers-DATE.csv and sales-DATE.csv from the classpath (no quoted fields). */
@Component
public class CsvSourceExtract implements SourceExtract {

    @Override
    public Optional<DailyExtract> read(LocalDate businessDate) {
        ClassPathResource customers = new ClassPathResource("sample-data/customers-" + businessDate + ".csv");
        ClassPathResource sales = new ClassPathResource("sample-data/sales-" + businessDate + ".csv");
        if (!customers.exists() || !sales.exists()) {
            return Optional.empty();
        }
        return Optional.of(new DailyExtract(
                parse(customers, 5, f -> new CustomerRow(f[0], f[1], f[2], f[3], f[4])),
                parse(sales, 4, f -> new SaleRow(f[0], f[1], LocalDate.parse(f[2]), new BigDecimal(f[3])))));
    }

    private <T> List<T> parse(ClassPathResource file, int columns, Function<String[], T> mapper) {
        try {
            return file.getContentAsString(StandardCharsets.UTF_8).lines().skip(1)
                    .filter(line -> !line.isBlank())
                    .map(line -> parseLine(file.getFilename(), line, columns, mapper))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private <T> T parseLine(String fileName, String line, int columns, Function<String[], T> mapper) {
        String[] fields = Arrays.stream(line.split(",", -1)).map(String::strip).toArray(String[]::new);
        try {
            if (fields.length == columns && Arrays.stream(fields).noneMatch(String::isEmpty)) {
                return mapper.apply(fields);
            }
        } catch (DateTimeException | NumberFormatException e) {
            // reported below together with missing and extra columns
        }
        throw new WarehouseException(HttpStatus.UNPROCESSABLE_ENTITY, "Malformed row in " + fileName + ": " + fields[0]);
    }
}
