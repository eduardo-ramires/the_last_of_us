package com.example.firstapp.controller;

import com.example.firstapp.dao.UsuarioDAO;
import com.example.firstapp.model.Usuario;
import com.example.firstapp.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

// Qualquer usuário edita os próprios dados (perfil e ativo não mudam aqui)
public class MeusDadosController {

    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    @FXML private PasswordField txtConfirmar;

    private final UsuarioDAO dao = new UsuarioDAO();

    @FXML
    public void initialize() {
        txtNome.setText(Sessao.usuarioLogado.getNome());
        txtEmail.setText(Sessao.usuarioLogado.getEmail());
    }

    @FXML
    private void onSalvar() {
        try {
            String nome = txtNome.getText() == null ? "" : txtNome.getText().trim();
            String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
            String senha = txtSenha.getText() == null ? "" : txtSenha.getText();
            String confirmar = txtConfirmar.getText() == null ? "" : txtConfirmar.getText();

            if (nome.isEmpty()) throw new IllegalArgumentException("Nome é obrigatório.");
            if (email.isEmpty() || !email.contains("@")) throw new IllegalArgumentException("Informe um e-mail válido.");
            if (!senha.isEmpty() && senha.length() < 6) throw new IllegalArgumentException("Senha deve ter pelo menos 6 caracteres.");
            if (!senha.equals(confirmar)) throw new IllegalArgumentException("As senhas não conferem.");

            Usuario u = Sessao.usuarioLogado;
            Usuario novo = new Usuario(u.getId(), nome, email, null, u.getPerfil(), u.isAtivo());
            dao.atualizar(novo);
            if (!senha.isEmpty()) dao.alterarSenha(u.getId(), senha);

            u.setNome(nome);
            u.setEmail(email);
            txtSenha.clear(); txtConfirmar.clear();
            showInfo("Sucesso", "Dados atualizados com sucesso.");
        } catch (IllegalArgumentException e) {
            showError("Validação", e.getMessage());
        } catch (SQLIntegrityConstraintViolationException e) {
            showError("Atenção", "Já existe um usuário com este e-mail.");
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

    private void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.showAndWait();
    }
}
