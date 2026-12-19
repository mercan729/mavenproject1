
package com.mycompany.mavenproject1;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientRepository {

    private final Connect db;

    public ClientRepository(Connect db) {
        this.db = db;
    }
    public boolean register(Client client) throws SQLException {

        String sql = """
            insert into Clients
            (client_username, password, name, phone, email, address) values (?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, client.getUsername());
            ps.setString(2, client.getPassword());
            ps.setString(3, client.getName());
            ps.setString(4, client.getPhone());
            ps.setString(5, client.getEmail());
            ps.setString(6, client.getAddress());

            return ps.executeUpdate() == 1;
        }
    }
    public List<Client> loadAll() throws SQLException {
        String sql = """
            select clientId, client_username, password, name, phone, email, address from Clients order by name asc """;
        List<Client> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapClient(rs));
            }
        }
        return result;
    }

    public Client Clogin(String username, String password)
            throws SQLException {
        String sql = """
            select clientId, client_username, password, name, phone, email, address from Clients where client_username = ? and password = ? """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapClient(rs);
                }
            }
        }

        return null;
    }
    
    public boolean usernameExists(String username) throws SQLException {
    String sql = "select count(*) from clients where client_username = ?";
    try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
        ps.setString(1, username);
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }
    }
    private Client mapClient(ResultSet rs) throws SQLException {
        return new Client(
            rs.getInt("clientId"),
            rs.getString("client_username"),
            rs.getString("password"),
            rs.getString("name"),
            rs.getString("phone"),
            rs.getString("email"),
            rs.getString("address")
        );
    }
}