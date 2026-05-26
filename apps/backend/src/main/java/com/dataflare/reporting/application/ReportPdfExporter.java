package com.dataflare.reporting.application;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Component;

@Component
public class ReportPdfExporter {

    private static final float MARGIN = 50f;
    private static final float LEADING = 14f;
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(ZoneOffset.UTC);

    public byte[] export(List<EventReportView> reports) {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfCursor cursor = newPage(document);
            cursor = writeLine(document, cursor, "DataFlare Event Report", true);
            cursor = writeLine(document, cursor, "Generated rows: " + reports.size(), false);
            cursor = writeLine(document, cursor, "", false);

            for (EventReportView report : reports) {
                cursor = writeLine(document, cursor,
                    "Event " + report.eventId() + " | " + report.unitCode() + " | " + report.equipmentCode(), true);
                cursor = writeLine(document, cursor,
                    "Status " + report.status() + " | Workflow " + safe(report.workflowStatus())
                        + " | Burned Volume " + report.burnedVolume(), false);
                cursor = writeLine(document, cursor,
                    "Occurred At " + format(report.occurredAt()) + " | Submitted At " + format(report.submittedAt()), false);
                cursor = writeLine(document, cursor,
                    "Reason " + report.reasonCode() + " | Attachments " + report.attachmentCount()
                        + " | Submission Count " + report.submissionCount(), false);
                cursor = writeLine(document, cursor,
                    "Description: " + safe(report.description()), false);
                cursor = writeLine(document, cursor, "", false);
            }

            if (cursor.stream != null) {
                cursor.stream.close();
            }
            document.save(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to generate PDF export.", exception);
        }
    }

    private PdfCursor writeLine(PDDocument document, PdfCursor cursor, String text, boolean bold) throws IOException {
        PdfCursor effectiveCursor = cursor;
        if (effectiveCursor.y <= MARGIN) {
            effectiveCursor.stream.close();
            effectiveCursor = newPage(document);
        }

        effectiveCursor.stream.beginText();
        effectiveCursor.stream.setFont(bold ? PDType1Font.HELVETICA_BOLD : PDType1Font.HELVETICA, bold ? 12f : 10f);
        effectiveCursor.stream.newLineAtOffset(MARGIN, effectiveCursor.y);
        effectiveCursor.stream.showText(truncate(text));
        effectiveCursor.stream.endText();

        return new PdfCursor(effectiveCursor.stream, effectiveCursor.page, effectiveCursor.y - LEADING);
    }

    private PdfCursor newPage(PDDocument document) throws IOException {
        PDPage page = new PDPage(PDRectangle.A4);
        document.addPage(page);
        PDPageContentStream stream = new PDPageContentStream(document, page);
        return new PdfCursor(stream, page, page.getMediaBox().getHeight() - MARGIN);
    }

    private String format(java.time.Instant instant) {
        return instant == null ? "-" : TIMESTAMP_FORMATTER.format(instant);
    }

    private String safe(Object value) {
        return value == null ? "-" : truncate(value.toString());
    }

    private String truncate(String value) {
        if (value == null) {
            return "-";
        }
        String sanitized = value.replace('\n', ' ').replace('\r', ' ');
        return sanitized.length() > 110 ? sanitized.substring(0, 107) + "..." : sanitized;
    }

    private record PdfCursor(PDPageContentStream stream, PDPage page, float y) {
    }
}