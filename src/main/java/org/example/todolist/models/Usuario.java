package org.example.todolist.models;

public class Usuario {
    private String id;
    private String user;
    private String password;

    public Usuario() {
        // Constructor vacío para Firebase
    }

    public Usuario(String id, String user, String password) {
        this.id = id;
        this.user = user;
        this.password = password;
    }

    //GETTERS
    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    public String getId() {
        return id;
    }

    //SETTERS
    public void setUser(String user) {
        this.user = user;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setId(String id) {
        this.id = id;
    }



}
