package com.example.tp3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TicketDaoTests {

    @TempDir
    Path tempDir;

    private SQLiteTicketDao dao;

    @BeforeEach
    void setUp() {
        Path dbFile = tempDir.resolve("test.db");
        DatabaseManager manager = new DatabaseManager(dbFile.toString());
        dao = new SQLiteTicketDao(manager);
    }

    @Test
    void insertAndFindById() {
        SupportTicket ticket = new SupportTicket();
        ticket.setTitle("Test ticket");
        ticket.setDescription("Description");
        ticket.setStatus(SupportTicket.Status.OPEN);

        SupportTicket created = dao.insert(ticket);
        assertNotNull(created.getId());

        SupportTicket loaded = dao.findById(created.getId()).orElseThrow();
        assertEquals("Test ticket", loaded.getTitle());
        assertEquals(SupportTicket.Status.OPEN, loaded.getStatus());
    }

    @Test
    void updateChangesFields() {
        SupportTicket ticket = new SupportTicket();
        ticket.setTitle("Initial");
        SupportTicket created = dao.insert(ticket);

        created.setTitle("Updated");
        created.setStatus(SupportTicket.Status.CLOSED);
        dao.update(created);

        SupportTicket updated = dao.findById(created.getId()).orElseThrow();
        assertEquals("Updated", updated.getTitle());
        assertEquals(SupportTicket.Status.CLOSED, updated.getStatus());
    }

    @Test
    void deleteRemovesTicket() {
        SupportTicket ticket = new SupportTicket();
        ticket.setTitle("To delete");
        SupportTicket created = dao.insert(ticket);

        boolean deleted = dao.delete(created.getId());
        assertTrue(deleted);
        assertTrue(dao.findById(created.getId()).isEmpty());
    }

    @Test
    void searchFindsMatchingTickets() {
        SupportTicket t1 = new SupportTicket();
        t1.setTitle("Alpha");
        dao.insert(t1);
        SupportTicket t2 = new SupportTicket();
        t2.setTitle("Bravo");
        dao.insert(t2);

        List<SupportTicket> found = dao.search("alph");
        assertEquals(1, found.size());
        assertTrue(found.get(0).getTitle().toLowerCase().contains("alph"));
    }
}
