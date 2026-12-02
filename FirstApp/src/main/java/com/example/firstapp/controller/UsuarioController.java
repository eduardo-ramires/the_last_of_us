package com.example.firstapp.controller;

import com.example.firstapp.dao.UsuarioDAO;
import com.example.firstapp.model.Usuario;
import com.example.firstapp.util.Sessao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

// Tela do ADMIN: cadastra usuários, define perfil e ativa/desativa
public class UsuarioController {

    @FXML private TextField txtId;
    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    @FXML private ComboBox<String> cbPerfil;   // ADMIN / EDITOR / LEITOR
    @FXML private CheckBox chkAtivo;

    @FXML private TableView<Usuario> table;
    @FXML private TableColumn<Usuario, Number> colId;
    @FXML private TableColumn<Usuario, String> colNome;
    @FXML private TableColumn<Usuario, String> colEmail;
    @FXML private TableColumn<Usuario, String> colPerfil;
    @FXML private TableColumn<Usuario, String> colAtivo;

    private final UsuarioDAO dao = new UsuarioDAO();
    private final ObservableList<Usuario> dados = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cbPerfil.setItems(FXCollections.observableArrayList("ADMIN", "EDITOR", "LEITOR"));

        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()));
        colNome.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNome()));
        colEmail.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEmail()));
        colPerfil.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPerfil()));
        colAtivo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().isAtivo() ? "Sim" : "Não"));

        table.setItems(dados);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> preencherFormulario(sel));

        recarregarTabela();
        onNovo();
    }

    private void preencherFormulario(Usuario u) {
        txtSenha.clear();
        if (u == null) {
            txtId.clear(); txtNome.clear(); txtEmail.clear();
            cbPerfil.setValue("LEITOR");
            chkAtivo.setSelected(true);
            return;
        }
        txtId.setText(String.valueOf(u.getId()));
        txtNome.setText(u.getNome());
        txtEmail.setText(u.getEmail());
        cbPerfil.setValue(u.getPerfil());
        chkAtivo.setSelected(u.isAtivo());
    }

    @FXML
    private void onNovo() {
        table.getSelectionModel().clearSelection();
        preencherFormulario(null);
    }

    @FXML
    private void onSalvar() {
        try {
            String nome = txtNome.getText() == null ? "" : txtNome.getText().trim();
            String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
            String senha = txtSenha.getText() == null ? "" : txtSenha.getText();
            String perfil = cbPerfil.getValue();

            String idStr = txtId.getText();
            Integer id = (idStr == null || idStr.trim().isEmpty()) ? null : Integer.parseInt(idStr);

            validar(nome, email, senha, perfil, id == null);

            // o admin não pode desativar a si mesmo (senão ninguém mais entra)
            if (id != null && id.equals(Sessao.usuarioLogado.getId()) && !chkAtivo.isSelected())
                throw new IllegalArgumentException("Você não pode desativar o seu próprio usuário.");

            Usuario u = new Usuario(id, nome, email, null, perfil, chkAtivo.isSelected());

            if (u.getId() == null) {
                dao.inserir(u, senha);
            } else {
                dao.atualizar(u);
                if (!senha.isEmpty()) dao.alterarSenha(u.getId(), senha); // só troca se digitou
            }

            recarregarTabela();
            onNovo();
            showInfo("Sucesso", "Usuário salvo com sucesso.");
        } catch (IllegalArgumentException e) {
            showError("Validação", e.getMessage());
        } catch (SQLIntegrityConstraintViolationException e) {
            showError("Atenção", "Já existe um usuário com este e-mail.");
        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    private void recarregarTabela() {
        try {
            dados.setAll(dao.listar());
        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    private void validar(String nome, String email, String senha, String perfil, boolean novo) {
        if (nome.isEmpty()) throw new IllegalArgumentException("Nome é obrigatório.");
        if (email.isEmpty() || !email.contains("@")) throw new IllegalArgumentException("Informe um e-mail válido.");
        if (perfil == null) throw new IllegalArgumentException("Perfil é obrigatório.");
        if (novo && senha.isEmpty()) throw new IllegalArgumentException("Senha é obrigatória para novo usuário.");
        if (!senha.isEmpty() && senha.length() < 6) throw new IllegalArgumentException("Senha deve ter pelo menos 6 caracteres.");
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
