package com.ecommerce.vendor.excel;

import com.ecommerce.vendor.domain.OfferListingError;
import com.ecommerce.vendor.domain.OfferListingRow;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class OfferSheetParser {

    public static final List<String> COLUMNS =
            List.of("sku", "name", "description", "price", "quantity", "minStockQuantity");

    private static final int MAX_QUANTITY = 1_000_000;

    private final DataFormatter dataFormatter = new DataFormatter();

    public record ParseResult(List<OfferListingRow> rows, List<OfferListingError> errors) {
    }

    public ParseResult parse(InputStream xlsx) throws IOException {
        List<OfferListingRow> rows = new ArrayList<>();
        List<OfferListingError> errors = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(xlsx)) {
            Sheet sheet = workbook.getSheetAt(0);

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isBlank(row)) {
                    continue;
                }

                int rowNumber = rowIndex + 1;
                String sku = cell(row, 0);

                try {
                    rows.add(toListing(row, sku));
                } catch (IllegalArgumentException ex) {
                    errors.add(new OfferListingError(rowNumber, sku, ex.getMessage()));
                }
            }
        }

        return new ParseResult(rows, errors);
    }

    private OfferListingRow toListing(Row row, String sku) {
        require(sku, "sku is required");
        String name = cell(row, 1);
        require(name, "name is required");

        BigDecimal price = parsePrice(cell(row, 3));
        int quantity = parseCount(cell(row, 4), "quantity");
        int minStockQuantity = parseCount(cell(row, 5), "minStockQuantity");

        return new OfferListingRow(sku, name, cell(row, 2), price, quantity, minStockQuantity);
    }

    private BigDecimal parsePrice(String raw) {
        require(raw, "price is required");
        BigDecimal price;
        try {
            price = new BigDecimal(raw.replace(",", "").trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("price '%s' is not a number".formatted(raw));
        }
        if (price.signum() <= 0) {
            throw new IllegalArgumentException("price must be greater than zero");
        }
        return price;
    }

    private int parseCount(String raw, String field) {
        require(raw, field + " is required");
        int value;
        try {
            value = new BigDecimal(raw.trim()).intValueExact();
        } catch (ArithmeticException | NumberFormatException ex) {
            throw new IllegalArgumentException("%s '%s' is not a whole number".formatted(field, raw));
        }
        if (value < 0) {
            throw new IllegalArgumentException(field + " must not be negative");
        }
        if (value > MAX_QUANTITY) {
            throw new IllegalArgumentException(field + " must not exceed " + MAX_QUANTITY);
        }
        return value;
    }

    private static void require(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

    private String cell(Row row, int column) {
        Cell cell = row.getCell(column);
        if (cell == null) {
            return null;
        }
        String value = dataFormatter.formatCellValue(cell).trim();
        return value.isEmpty() ? null : value;
    }

    private boolean isBlank(Row row) {
        for (int column = 0; column < COLUMNS.size(); column++) {
            if (cell(row, column) != null) {
                return false;
            }
        }
        return true;
    }
}
