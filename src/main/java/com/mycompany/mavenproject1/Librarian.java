package com.mycompany.mavenproject1;

/**
 *
 * @author User
 */
public class Librarian {
    private int librarianId;
    private String username;
    private String password;
    private String name;
    private String phone;

    public Librarian(int librarianId, String librarian_username, String password, String name, String phone) {
        this.librarianId = librarianId;
        this.username = librarian_username;
        this.password = password;
        this.name = name;
        this.phone = phone;
    }

    public int getLibrarianId() {
        return librarianId;
    }

    public void setLibrarianId(int librarianId) {
        this.librarianId = librarianId;
    }

    public String getLibrarian_username() {
        return username;
    }

    public void setLibrarian_username(String librarian_username) {
        this.username = librarian_username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
    
}