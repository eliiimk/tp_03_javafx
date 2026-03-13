package com.example.tp3;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implémentation SQLite de {@link TicketDao}.
 */
public class SQLiteTicketDao implements TicketDao {

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final DatabaseManager databaseManager;

    public SQLiteTicketDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public List<SupportTicket> findAll() {
        String sql = "SELECT id, title, description, status, created_at FROM ticket ORDER BY id";
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<SupportTicket> tickets = new ArrayList<>();
            while (rs.next()) {
                tickets.add(mapRowToTicket(rs));
            }
            return tickets;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de la lecture des tickets", e);
        }
    }

    @Override
    public Optional<SupportTicket> findById(long id) {
        String sql = "SELECT id, title, description, status, created_at FROM ticket WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToTicket(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de la lecture du ticket avec id=" + id, e);
        }
    }

    @Override
    public SupportTicket insert(SupportTicket ticket) {
        String sql = "INSERT INTO ticket (title, description, status, created_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ticket.getTitle());
            ps.setString(2, ticket.getDescription());
            ps.setString(3, ticket.getStatus().name());
            ps.setString(4, toString(ticket.getCreatedAt()));
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Insertion échouée, aucune ligne affectée");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    ticket.setId(keys.getLong(1));
                }
            }
            return ticket;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de l'insertion du ticket", e);
        }
    }

    @Override
    public SupportTicket update(SupportTicket ticket) {
        if (ticket.getId() == null) {
            throw new IllegalArgumentException("Ticket must have an id to be updated");
        }
        String sql = "UPDATE ticket SET title = ?, description = ?, status = ? WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ticket.getTitle());
            ps.setString(2, ticket.getDescription());
            ps.setString(3, ticket.getStatus().name());
            ps.setLong(4, ticket.getId());
            ps.executeUpdate();
            return ticket;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de la mise à jour du ticket", e);
        }
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM ticket WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de la suppression du ticket", e);
        }
    }

    @Override
    public List<SupportTicket> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String like = "%" + query.toLowerCase().trim() + "%";
        String sql = "SELECT id, title, description, status, created_at FROM ticket " +
                "WHERE lower(title) LIKE ? OR lower(description) LIKE ? " +
                "ORDER BY id";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                List<SupportTicket> tickets = new ArrayList<>();
                while (rs.next()) {
                    tickets.add(mapRowToTicket(rs));
                }
                return tickets;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de la recherche de tickets", e);
        }
    }

    private SupportTicket mapRowToTicket(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String title = rs.getString("title");
        String description = rs.getString("description");
        String status = rs.getString("status");
        String createdAt = rs.getString("created_at");
        return new SupportTicket(id, title, description, SupportTicket.Status.valueOf(status), fromString(createdAt));
    }

    private LocalDateTime fromString(String value) {
        if (value == null) {
            return LocalDateTime.now();
        }
        return LocalDateTime.parse(value, DATETIME_FORMATTER);
    }

    private String toString(LocalDateTime value) {
        if (value == null) {
            value = LocalDateTime.now();
        }
        return value.format(DATETIME_FORMATTER);
    }
}
