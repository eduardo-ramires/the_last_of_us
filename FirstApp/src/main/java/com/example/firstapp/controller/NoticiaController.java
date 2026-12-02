package com.example.firstapp.controller;

import com.example.firstapp.dao.CategoriaDAO;
import com.example.firstapp.dao.NoticiaDAO;
import com.example.firstapp.model.Categoria;
import com.example.firstapp.model.Noticia;
import com.example.firstapp.util.Sessao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;

// Tela do EDITOR/ADMIN: cadastra, edita e publica notícias
public class NoticiaController {

    @FXML private TextField txtId;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtResumo;
    @FXML private TextArea txtTexto;
    @FXML private TextField txtImagem;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private ComboBox<String> cbSituacao;   // RASCUNHO / PUBLICADA / ARQUIVADA
    @FXML private DatePicker dpData;
    @FXML private CheckBox chkDestaque;

    @FXML private TableView<Noticia> table;
    @FXML private TableColumn<Noticia, Number> colId;
    @FXML private TableColumn<Noticia, String> colTitulo;
    @FXML private TableColumn<Noticia, String> colCategoria;
    @FXML private TableColumn<Noticia, String> colAutor;
    @FXML private TableColumn<Noticia, String> colSituacao;
    @FXML private TableColumn<Noticia, String> colData;
    @FXML private TableColumn<Noticia, String> colDestaque;

    private final NoticiaDAO dao = new NoticiaDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final ObservableList<Noticia> dados = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Combos
        cbSituacao.setItems(FXCollections.observableArrayList("RASCUNHO", "PUBLICADA", "ARQUIVADA"));
        try {
            cbCategoria.setItems(FXCollections.observableArrayList(categoriaDAO.listar()));
        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }

        // Tabela
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()));
        colTitulo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTitulo()));
        colCategoria.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCategoriaNome()));
        colAutor.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getAutorNome()));
        colSituacao.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getSituacao()));
        colData.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDataPublicacao() == null ? "" : FeedController.formatar(c.getValue().getDataPublicacao())));
        colDestaque.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().isDestaque() ? "★" : ""));

        table.setItems(dados);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> preencherFormulario(sel));

        recarregarTabela();
        onNovo();
    }

    private void preencherFormulario(Noticia n) {
        if (n == null) {
            txtId.clear(); txtTitulo.clear(); txtResumo.clear(); txtTexto.clear(); txtImagem.clear();
            cbCategoria.setValue(null);
            cbSituacao.setValue("RASCUNHO");
            dpData.setValue(null);
            chkDestaque.setSelected(false);
            return;
        }
        txtId.setText(String.valueOf(n.getId()));
        txtTitulo.setText(n.getTitulo());
        txtResumo.setText(n.getResumo());
        txtTexto.setText(n.getTexto());
        txtImagem.setText(n.getImagemCapa());
        // seleciona a categoria da notícia no combo (pelo id)
        cbCategoria.setValue(null);
        for (Categoria c : cbCategoria.getItems()) {
            if (c.getId().equals(n.getCategoriaId())) cbCategoria.setValue(c);
        }
        cbSituacao.setValue(n.getSituacao());
        dpData.setValue(n.getDataPublicacao());
        chkDestaque.setSelected(n.isDestaque());
    }

    @FXML
    private void onEscolherImagem() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Escolher imagem de capa");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File arquivo = fc.showOpenDialog(txtImagem.getScene().getWindow());
        if (arquivo != null) txtImagem.setText(arquivo.getAbsolutePath());
    }

    @FXML
    private void onNovo() {
        table.getSelectionModel().clearSelection();
        preencherFormulario(null);
    }

    @FXML
    private void onSalvar() {
        try {
            String titulo = txtTitulo.getText() == null ? "" : txtTitulo.getText().trim();
            String resumo = txtResumo.getText() == null ? "" : txtResumo.getText().trim();
            String texto = txtTexto.getText() == null ? "" : txtTexto.getText().trim();
            String imagem = txtImagem.getText() == null ? "" : txtImagem.getText().trim();
            Categoria categoria = cbCategoria.getValue();
            String situacao = cbSituacao.getValue();

            validar(titulo, resumo, texto, categoria, situacao);

            // ao publicar sem data, usa a data de hoje
            if (situacao.equals("PUBLICADA") && dpData.getValue() == null) dpData.setValue(LocalDate.now());

            Noticia n = new Noticia();
            String idStr = txtId.getText();
            n.setId((idStr == null || idStr.trim().isEmpty()) ? null : Integer.parseInt(idStr));
            n.setTitulo(titulo);
            n.setResumo(resumo);
            n.setTexto(texto);
            n.setImagemCapa(imagem.isEmpty() ? null : imagem);
            n.setCategoriaId(categoria.getId());
            n.setAutorId(Sessao.usuarioLogado.getId()); // autor = quem está logado (só no cadastro)
            n.setDataPublicacao(dpData.getValue());
            n.setSituacao(situacao);
            n.setDestaque(chkDestaque.isSelected());

            if (n.getId() == null) dao.inserir(n); else dao.atualizar(n);

            recarregarTabela();
            onNovo();
            showInfo("Sucesso", "Notícia salva com sucesso.");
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
                showError("Atenção", "Selecione uma notícia para excluir.");
                return;
            }
            int id = Integer.parseInt(txtId.getText());

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Excluir a notícia selecionada?", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText("Confirmação");
            confirm.showAndWait();

            if (confirm.getResult() == ButtonType.YES) {
                dao.excluir(id);
                recarregarTabela();
                onNovo();
            }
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

    private void validar(String titulo, String resumo, String texto, Categoria categoria, String situacao) {
        if (titulo.isEmpty()) throw new IllegalArgumentException("Título é obrigatório.");
        if (titulo.length() > 150) throw new IllegalArgumentException("Título deve ter no máximo 150 caracteres.");
        if (resumo.isEmpty()) throw new IllegalArgumentException("Resumo é obrigatório.");
        if (resumo.length() > 255) throw new IllegalArgumentException("Resumo deve ter no máximo 255 caracteres.");
        if (texto.isEmpty()) throw new IllegalArgumentException("Texto é obrigatório.");
        if (categoria == null) throw new IllegalArgumentException("Categoria é obrigatória.");
        if (situacao == null) throw new IllegalArgumentException("Situação é obrigatória.");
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
