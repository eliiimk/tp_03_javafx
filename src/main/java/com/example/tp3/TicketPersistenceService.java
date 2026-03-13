package com.example.tp3;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.Objects;

/**
 * Couche service qui expose des données en ObservableList pour la vue JavaFX.
 */
public class TicketPersistenceService {

    private final TicketDao ticketDao;
    private final ObservableList<SupportTicket> tickets;

    public TicketPersistenceService(TicketDao ticketDao) {
        this.ticketDao = ticketDao;
        this.tickets = FXCollections.observableArrayList();
    }

    public ObservableList<SupportTicket> getTickets() {
        return tickets;
    }

    public void loadAll() {
        List<SupportTicket> all = ticketDao.findAll();
        tickets.setAll(all);
    }

    public SupportTicket create(SupportTicket newTicket) {
        validate(newTicket);
        SupportTicket inserted = ticketDao.insert(newTicket);
        tickets.add(inserted);
        return inserted;
    }

    public SupportTicket update(SupportTicket ticket) {
        Objects.requireNonNull(ticket.getId(), "Le ticket doit avoir un id pour être modifié");
        validate(ticket);
        SupportTicket updated = ticketDao.update(ticket);
        int idx = findIndexById(updated.getId());
        if (idx >= 0) {
            tickets.set(idx, updated);
        }
        return updated;
    }

    public boolean delete(SupportTicket ticket) {
        if (ticket.getId() == null) {
            return false;
        }
        boolean deleted = ticketDao.delete(ticket.getId());
        if (deleted) {
            tickets.removeIf(t -> Objects.equals(t.getId(), ticket.getId()));
        }
        return deleted;
    }

    public void search(String query) {
        List<SupportTicket> found = ticketDao.search(query);
        tickets.setAll(found);
    }

    private int findIndexById(Long id) {
        for (int i = 0; i < tickets.size(); i++) {
            SupportTicket t = tickets.get(i);
            if (Objects.equals(t.getId(), id)) {
                return i;
            }
        }
        return -1;
    }

    private void validate(SupportTicket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket ne peut pas être null");
        }
        if (ticket.getTitle() == null || ticket.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre est obligatoire");
        }
        if (ticket.getStatus() == null) {
            ticket.setStatus(SupportTicket.Status.OPEN);
        }
    }
}
