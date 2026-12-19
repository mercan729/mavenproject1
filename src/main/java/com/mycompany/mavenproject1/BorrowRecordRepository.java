package com.mycompany.mavenproject1;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BorrowRecordRepository {
    private final Connect db;
    public BorrowRecordRepository(Connect db) {
        this.db = db;
    }
    public boolean createRequest(int clientId, String title, String author, String isbn, String pickupDate, String notes)
            throws SQLException {
        String sql = """
            insert into BorrowRecords (clientId, requestedTitle, requestedAuthor, requestedIsbn,pickupDate, notes, status) values (?, ?, ?, ?, ?, ?, 'Requested')
            """;
        try (Connection connection = db.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            ps.setString(2, title);
            ps.setString(3, author);
            ps.setString(4, isbn.isBlank() ? null : isbn);
            ps.setString(5, pickupDate);
            ps.setString(6, notes);
            return ps.executeUpdate() == 1;
        }
    }

    public void addSampleRecordsIfNeeded(int clientId) throws SQLException {
        String checkSql = """
            select count(*) from BorrowRecords
            where clientId = ? and notes = 'PROFILE_SAMPLE'
            """;
        try (Connection connection = db.getConnection();
             PreparedStatement check = connection.prepareStatement(checkSql)) {
            check.setInt(1, clientId);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return;
                }
            }
        }

        String insertSql = """
            insert into BorrowRecords
            (clientId, requestedTitle, requestedAuthor, requestedIsbn,
             pickupDate, borrowDate, returnDate, notes, status)
            values (?, ?, ?, ?, ?, ?, ?, 'PROFILE_SAMPLE', ?)
            """;

        Object[][] samples = {
            {"The Great Gatsby", "F. Scott Fitzgerald", "9780743273565",
                "2026-12-20", "2026-12-20", null, "Borrowed"},
            {"Pride and Prejudice", "Jane Austen", "9780141439518",
                "2026-12-18", "2026-12-18", null, "Borrowed"},
            {"1984", "George Orwell", "9780451524935",
                "2026-11-10", "2026-11-10", "2026-11-24", "Returned"},
            {"Animal Farm", "George Orwell", "9780451526342",
                "2026-10-05", "2026-10-05", "2026-10-19", "Returned"},
            {"The Little Prince", "Antoine de Saint-Exupery", "9780156012195",
                "2027-01-10", null, null, "Requested"}
        };

        String insert = insertSql;
        try (Connection connection = db.getConnection();
             PreparedStatement ps = connection.prepareStatement(insert)) {
            for (Object[] sample : samples) {
                ps.setInt(1, clientId);
                ps.setString(2, (String) sample[0]);
                ps.setString(3, (String) sample[1]);
                ps.setString(4, (String) sample[2]);
                ps.setString(5, (String) sample[3]);
                ps.setString(6, (String) sample[4]);
                ps.setString(7, (String) sample[5]);
                ps.setString(8, (String) sample[6]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public boolean deleteByClient(int recordId, int clientId) throws SQLException {
        String sql = "delete from BorrowRecords where recordId = ? and clientId = ?";
        try (Connection connection = db.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, recordId);
            ps.setInt(2, clientId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean updateRequestedByClient(int recordId, int clientId,
            String title, String author, String isbn, String pickupDate, String notes)
            throws SQLException {
        String sql = """
            update BorrowRecords
            set requestedTitle = ?, requestedAuthor = ?, requestedIsbn = ?,
                pickupDate = ?, notes = ?
            where recordId = ? and clientId = ? and status = 'Requested'
            """;
        try (Connection connection = db.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, isbn.isBlank() ? null : isbn);
            ps.setString(4, pickupDate);
            ps.setString(5, notes);
            ps.setInt(6, recordId);
            ps.setInt(7, clientId);
            return ps.executeUpdate() == 1;
        }
    }


    public Object[] findRequestedById(int recordId, int clientId) throws SQLException {
        String sql = """
            select recordId, requestedTitle, requestedAuthor, requestedIsbn,
                   pickupDate, notes
            from BorrowRecords
            where recordId = ? and clientId = ? and status = 'Requested'
            """;
        try (Connection connection = db.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, recordId);
            ps.setInt(2, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Object[] {
                    rs.getInt("recordId"),
                    rs.getString("requestedTitle"),
                    rs.getString("requestedAuthor"),
                    rs.getString("requestedIsbn"),
                    rs.getString("pickupDate"),
                    rs.getString("notes")
                };
            }
        }
    }

    public List<Object[]> findByClient(int clientId) throws SQLException {
        String sql = """
            select recordId, requestedTitle, requestedAuthor, requestedIsbn, pickupDate, status from BorrowRecords
            where clientId = ? order by recordId desc
            """;
        List<Object[]> rows = new ArrayList<>();
        try (Connection connection = db.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[] {
                        rs.getInt("recordId"),
                        rs.getString("requestedTitle"),
                        rs.getString("requestedAuthor"),
                        rs.getString("requestedIsbn"),
                        rs.getString("pickupDate"),
                        rs.getString("status")
                    });
                }
            }
        }
        return rows;
    }
}
