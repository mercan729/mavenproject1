
package com.mycompany.mavenproject1;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LibrarianRepository {
    private final Connect db;
    public LibrarianRepository(Connect db) {
        this.db = db;
    }
    public boolean register(Librarian librarian) throws SQLException {

        String sql = """
            insert into Librarians (librarian_username, password, name, phone) values (?, ?, ?, ?)
            """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, librarian.getLibrarian_username());
            ps.setString(2, librarian.getPassword());
            ps.setString(3, librarian.getName());
            ps.setString(4, librarian.getPhone());

            return ps.executeUpdate() == 1;
        }
    }

    public boolean ifusernameExists(String username) throws SQLException {
        String sql = """
            select 1 from Librarians where librarian_username = ? """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Librarian Llogin(String username, String password)
            throws SQLException {

        String sql = """
            select librarianId, librarian_username, password, name, phone from Librarians
            where librarian_username = ? and password = ?
            """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Librarian(
                        rs.getInt("librarianId"),
                        rs.getString("librarian_username"),
                        rs.getString("password"),
                        rs.getString("name"),
                        rs.getString("phone")
                    );
                }
            }
        }
        return null;
    }

    public List<Librarian> loadAll() throws SQLException {
        String sql = """
            select librarianId, librarian_username, password, name, phone
            from Librarians order by name asc """;

        List<Librarian> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Librarian(
                    rs.getInt("librarianId"),
                    rs.getString("librarian_username"),
                    rs.getString("password"),
                    rs.getString("name"),
                    rs.getString("phone")
                ));
            }
        }
        return result;
    }
}
