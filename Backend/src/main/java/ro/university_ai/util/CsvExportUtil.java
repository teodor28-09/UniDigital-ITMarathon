package ro.university_ai.util;

import jakarta.servlet.http.HttpServletResponse;
import lombok.experimental.UtilityClass;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.lang3.StringUtils;
import ro.university_ai.exception.CsvExportException;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@UtilityClass
public class CsvExportUtil {

    public static <T> void exportToCsv(HttpServletResponse response, List<T> dtos, String fileName) {
        if (dtos == null || dtos.isEmpty()) return;

        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

        try (OutputStreamWriter writer = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8);
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT)) {

            Field[] fields = dtos.getFirst().getClass().getDeclaredFields();

            csvPrinter.printRecord(
                    Arrays.stream(fields)
                            .map(Field::getName)
                            .map(CsvExportUtil::toDisplayName)
                            .toList()
            );

            for (T dto : dtos) {
                csvPrinter.printRecord(
                        Arrays.stream(fields)
                                .map(field -> readFieldValue(field, dto))
                                .toList()
                );
            }
        } catch (IOException e) {
            throw new CsvExportException("Error exporting CSV", e);
        }
    }

    private static String readFieldValue(Field field, Object dto) {
        try {
            field.setAccessible(true);
            Object value = field.get(dto);
            return value != null ? value.toString() : "";
        } catch (IllegalAccessException e) {
            throw new CsvExportException("Error accessing CSV field", e);
        }
    }

    private static String toDisplayName(String fieldName) {
        return StringUtils.capitalize(
                StringUtils.join(
                        StringUtils.splitByCharacterTypeCamelCase(fieldName),
                        ' '
                )
        );
    }
}

