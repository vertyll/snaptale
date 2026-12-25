package com.vertyll.snaptale.translation;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.apache.poi.ooxml.POIXMLException;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.vertyll.snaptale.common.InvalidRequestException;
import com.vertyll.snaptale.common.Language;
import com.vertyll.snaptale.common.MessageKeys;

final class TranslationSpreadsheet {

    static final String CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    static final String FILE_NAME = "translations.xlsx";

    private static final String SHEET_NAME = "translations";
    private static final int KEY_COLUMN = 0;
    private static final int KEY_COLUMN_WIDTH = 50 * 256;
    private static final int MESSAGE_COLUMN_WIDTH = 80 * 256;
    private static final List<String> HEADERS =
            Stream.concat(Stream.of("key"), Arrays.stream(Language.values()).map(Language::tag)).toList();

    private TranslationSpreadsheet() {
    }

    static byte[] write(List<TranslationEntity> translations) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(SHEET_NAME);
            writeHeader(workbook, sheet);
            for (TranslationEntity translation : translations) {
                Row row = sheet.createRow(sheet.getLastRowNum() + 1);
                row.createCell(KEY_COLUMN).setCellValue(translation.getKey());
                for (Language language : Language.values()) {
                    row.createCell(column(language)).setCellValue(translation.messages().in(language));
                }
            }
            workbook.write(output);
            return output.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void writeHeader(Workbook workbook, Sheet sheet) {
        Font bold = workbook.createFont();
        bold.setBold(true);
        CellStyle style = workbook.createCellStyle();
        style.setFont(bold);
        Row header = sheet.createRow(0);
        for (int column = 0; column < HEADERS.size(); column++) {
            header.createCell(column).setCellValue(HEADERS.get(column));
            header.getCell(column).setCellStyle(style);
            sheet.setColumnWidth(column, column == KEY_COLUMN ? KEY_COLUMN_WIDTH : MESSAGE_COLUMN_WIDTH);
        }
        sheet.createFreezePane(1, 1);
        sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, HEADERS.size() - 1));
    }

    static List<TranslationRow> read(InputStream input) {
        try (Workbook workbook = open(input)) {
            return rows(workbook.getSheetAt(0));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static List<TranslationRow> rows(Sheet sheet) {
        DataFormatter formatter = new DataFormatter();
        Row header = sheet.getRow(0);
        if (header == null || !HEADERS.equals(cells(header, formatter))) {
            throw new InvalidRequestException(
                MessageKeys.TRANSLATION_IMPORT_INVALID_HEADER,
                Map.of("expected", String.join(", ", HEADERS))
            );
        }
        List<TranslationRow> rows = new ArrayList<>();
        for (Row row : sheet) {
            List<String> cells = cells(row, formatter);
            if (row.getRowNum() > 0 && cells.stream().anyMatch(cell -> !cell.isEmpty())) {
                rows.add(toRow(row.getRowNum() + 1, cells));
            }
        }
        return rows;
    }

    private static Workbook open(InputStream input) {
        try {
            return new XSSFWorkbook(input);
        } catch (IOException | IllegalArgumentException | POIXMLException e) {
            throw new InvalidRequestException(MessageKeys.TRANSLATION_IMPORT_INVALID_FILE, e);
        }
    }

    private static int column(Language language) {
        return HEADERS.indexOf(language.tag());
    }

    private static List<String> cells(Row row, DataFormatter formatter) {
        return IntStream.range(0, HEADERS.size())
            .mapToObj(
                column -> formatter.formatCellValue(row.getCell(column, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK))
                    .strip()
            )
            .toList();
    }

    private static TranslationRow toRow(int rowNumber, List<String> cells) {
        return new TranslationRow(
            rowNumber,
            cells.get(KEY_COLUMN),
            new LocalizedText(cells.get(column(Language.PL)), cells.get(column(Language.EN)))
        );
    }
}
