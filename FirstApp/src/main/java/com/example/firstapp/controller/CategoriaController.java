package com.example.firstapp.controller;

import com.example.firstapp.dao.CategoriaDAO;
import com.example.firstapp.model.Categoria;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class CategoriaController {

    @FXML private TextField txtId;
    @FXML private TextField txtNome;

    @FXML private TableView<Categoria> table;
    @FXML private TableColumn<Categoria, Number> colId;
    @FXML private TableColumn<Categoria, String> colNome;

    private final CategoriaDAO dao = new CategoriaDAO();
    private final ObservableList<Categoria> dados = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()));
        colNome.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNome()));

        table.setItems(dados);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> preencherFormulario(sel));

        recarregarTabela();
    }

    private void preencherFormulario(Categoria c) {
        if (c == null) {
            txtId.clear(); txtNome.clear();
            return;
        }
        txtId.setText(String.valueOf(c.getId()));
        txtNome.setText(c.getNome());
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
            if (nome.isEmpty()) throw new IllegalArgumentException("Nome é obrigatório.");
            if (nome.length() > 50) throw new IllegalArgumentException("Nome deve ter no máximo 50 caracteres.");

            String idStr = txtId.getText();
            Categoria c = new Categoria(
                    (idStr == null || idStr.trim().isEmpty()) ? null : Integer.parseInt(idStr),
                    nome
            );

            if (c.getId() == null) dao.inserir(c); else dao.atualizar(c);

            recarregarTabela();
            onNovo();
            showInfo("Sucesso", "Categoria salva com sucesso.");
        } catch (IllegalArgumentException e) {
            showError("Validação", e.getMessage());
        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    @FXML
    private void onExcluir() {
        try {
            if (txtId.getText() == null || txtId.getText().trim().isEmpty()) {
                showError("Atenção", "Selecione uma categoria para excluir.");
                return;
            }
            int id = Integer.parseInt(txtId.getText());

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Excluir a categoria selecionada?", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText("Confirmação");
            confirm.showAndWait();

            if (confirm.getResult() == ButtonType.YES) {
                dao.excluir(id);
                recarregarTabela();
                onNovo();
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            showError("Atenção", "Não é possível excluir: existem notícias nesta categoria.");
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
