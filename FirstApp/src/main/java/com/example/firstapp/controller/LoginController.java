package com.example.firstapp.controller;

import com.example.firstapp.dao.UsuarioDAO;
import com.example.firstapp.model.Usuario;
import com.example.firstapp.util.Janela;
import com.example.firstapp.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

public class LoginController {

    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;

    private final UsuarioDAO dao = new UsuarioDAO();

    @FXML
    private void onEntrar() {
        try {
            String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
            String senha = txtSenha.getText() == null ? "" : txtSenha.getText();

            if (email.isEmpty() || senha.isEmpty()) {
                showError("Validação", "Informe e-mail e senha.");
                return;
            }

            Usuario u = dao.login(email, senha);
            if (u == null) {
                showError("Login", "E-mail ou senha inválidos.");
                return;
            }
            if (!u.isAtivo()) {
                showError("Login", "Usuário desativado. Procure o administrador.");
                return;
            }

            Sessao.usuarioLogado = u;
            Janela.abrir("MenuView.fxml", "Museu Treze de Maio - Notícias");
            ((Stage) txtEmail.getScene().getWindow()).close(); // fecha o login
        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    private void showError(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.showAndWait();
    }
}
