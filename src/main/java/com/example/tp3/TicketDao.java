package com.example.tp3;

import java.util.List;
import java.util.Optional;

/**
 * DAO pour l'accès aux tickets.
 */
public interface TicketDao {

    List<SupportTicket> findAll();

    Optional<SupportTicket> findById(long id);

    SupportTicket insert(SupportTicket ticket);

    SupportTicket update(SupportTicket ticket);

    boolean delete(long id);

    List<SupportTicket> search(String query);
}
