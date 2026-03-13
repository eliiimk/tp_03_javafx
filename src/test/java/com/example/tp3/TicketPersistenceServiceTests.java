package com.example.tp3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TicketPersistenceServiceTests {

    @TempDir
    Path tempDir;

    private TicketPersistenceService service;

    @BeforeEach
    void setUp() {
        Path dbFile = tempDir.resolve("service.db");
        DatabaseManager manager = new DatabaseManager(dbFile.toString());
        SQLiteTicketDao dao = new SQLiteTicketDao(manager);
        service = new TicketPersistenceService(dao);
        service.loadAll();
    }

    @Test
    void createAddsTicketToObservableList() {
        SupportTicket ticket = new SupportTicket();
        ticket.setTitle("Service ticket");
        service.create(ticket);

        assertFalse(service.getTickets().isEmpty());
        assertEquals("Service ticket", service.getTickets().get(0).getTitle());
    }

    @Test
    void deleteRemovesFromList() {
        SupportTicket ticket = new SupportTicket();
        ticket.setTitle("To delete");
        service.create(ticket);
        assertFalse(service.getTickets().isEmpty());

        boolean deleted = service.delete(service.getTickets().get(0));
        assertTrue(deleted);
        assertTrue(service.getTickets().isEmpty());
    }

    @Test
    void searchUpdatesList() {
        SupportTicket t1 = new SupportTicket();
        t1.setTitle("Hello");
        service.create(t1);
        SupportTicket t2 = new SupportTicket();
        t2.setTitle("World");
        service.create(t2);

        service.search("hello");
        assertEquals(1, service.getTickets().size());
        assertEquals("Hello", service.getTickets().get(0).getTitle());
    }
}
