package org.example.todolist.DAO;

import org.example.todolist.models.Usuario;

public interface UsuarioDAO {

    Usuario autenticar(String username, String password) throws Exception;
}