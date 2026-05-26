package com.dataflare.reporting.application;

import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ReportCsvExporter {

    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(ZoneOffset.UTC);

    public byte[] export(List<EventReportView> reports) {
        StringBuilder builder = new StringBuilder();
        builder.append("eventId,unitCode,unitName,equipmentCode,equipmentName,reasonCode,reasonName,occurredAt,burnedVolume,status,workflowStatus,submissionCount,attachmentCount,submittedAt,lastWorkflowActionAt,description\n");
        for (EventReportView report : reports) {
            builder.append(csv(report.eventId()));
            builder.append(',').append(csv(report.unitCode()));
            builder.append(',').append(csv(report.unitName()));
            builder.append(',').append(csv(report.equipmentCode()));
            builder.append(',').append(csv(report.equipmentName()));
            builder.append(',').append(csv(report.reasonCode()));
            builder.append(',').append(csv(report.reasonName()));
            builder.append(',').append(csv(formatInstant(report.occurredAt())));
            builder.append(',').append(csv(report.burnedVolume()));
            builder.append(',').append(csv(report.status()));
            builder.append(',').append(csv(report.workflowStatus()));
            builder.append(',').append(csv(report.submissionCount()));
            builder.append(',').append(csv(report.attachmentCount()));
            builder.append(',').append(csv(formatInstant(report.submittedAt())));
            builder.append(',').append(csv(formatInstant(report.lastWorkflowActionAt())));
            builder.append(',').append(csv(report.description()));
            builder.append('\n');
        }
        return builder.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String formatInstant(java.time.Instant instant) {
        return instant == null ? "" : TIMESTAMP_FORMATTER.format(instant);
    }

    private String csv(Object value) {
        String text = value == null ? "" : value.toString();
        String escaped = text.replace("\"", "\"\"");
        return '"' + escaped + '"';
    }
}