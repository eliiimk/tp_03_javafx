package com.example.tp3;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Permet d'exporter une liste de tickets au format CSV.
 */
public class TicketExporter {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public void exportCsv(List<SupportTicket> tickets, Path outputFile) throws IOException {
        Files.createDirectories(outputFile.getParent());
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(outputFile))) {
            writer.println("id,title,description,status,createdAt");
            for (SupportTicket ticket : tickets) {
                writer.println(toCsvLine(ticket));
            }
        }
    }

    private String toCsvLine(SupportTicket ticket) {
        // Escape double quotes and wrap in quotes to avoid breaking CSV
        return quote(ticket.getId()) + "," +
                quote(ticket.getTitle()) + "," +
                quote(ticket.getDescription()) + "," +
                quote(ticket.getStatus().name()) + "," +
                quote(ticket.getCreatedAt() == null ? "" : DATE_FORMATTER.format(ticket.getCreatedAt()));
    }

    private String quote(Object value) {
        if (value == null) {
            return "";
        }
        String text = value.toString().replace("\"", "\"\"");
        return "\"" + text + "\"";
    }
}
