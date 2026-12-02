package com.example.firstapp.controller;

import com.example.firstapp.dao.CategoriaDAO;
import com.example.firstapp.dao.NoticiaDAO;
import com.example.firstapp.model.Categoria;
import com.example.firstapp.model.Noticia;
import com.example.firstapp.util.Janela;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// Feed: só notícias PUBLICADAS, destaques no topo, mais recentes primeiro
public class FeedController {

    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private TextField txtBusca;

    @FXML private TableView<Noticia> table;
    @FXML private TableColumn<Noticia, String> colDestaque;
    @FXML private TableColumn<Noticia, String> colData;
    @FXML private TableColumn<Noticia, String> colTitulo;
    @FXML private TableColumn<Noticia, String> colCategoria;
    @FXML private TableColumn<Noticia, String> colResumo;

    private final NoticiaDAO dao = new NoticiaDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final ObservableList<Noticia> dados = FXCollections.observableArrayList();

    private static final Categoria TODAS = new Categoria(null, "Todas");

    public static String formatar(LocalDate data) {
        return data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    @FXML
    public void initialize() {
        // Combo de categorias com a opção "Todas" no início
        try {
            cbCategoria.getItems().add(TODAS);
            cbCategoria.getItems().addAll(categoriaDAO.listar());
            cbCategoria.setValue(TODAS);
        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }

        // Tabela
        colDestaque.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().isDestaque() ? "★" : ""));
        colData.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDataPublicacao() == null ? "" : formatar(c.getValue().getDataPublicacao())));
        colTitulo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTitulo()));
        colCategoria.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCategoriaNome()));
        colResumo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getResumo()));

        table.setItems(dados);
        // duplo clique abre a notícia completa
        table.setOnMouseClicked(e -> { if (e.getClickCount() == 2) onLer(); });

        onBuscar();
    }

    @FXML
    private void onBuscar() {
        try {
            Integer categoriaId = cbCategoria.getValue() == null ? null : cbCategoria.getValue().getId();
            String palavra = txtBusca.getText() == null ? "" : txtBusca.getText().trim();
            dados.setAll(dao.listarFeed(categoriaId, palavra));
        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    @FXML
    private void onLimpar() {
        cbCategoria.setValue(TODAS);
        txtBusca.clear();
        onBuscar();
    }

    @FXML
    private void onLer() {
        Noticia n = table.getSelectionModel().getSelectedItem();
        if (n == null) {
            showError("Atenção", "Selecione uma notícia para ler.");
            return;
        }
        DetalheNoticiaController c = Janela.abrir("DetalheNoticiaView.fxml", n.getTitulo());
        c.mostrar(n);
    }

    private void showError(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.showAndWait();
    }
}
