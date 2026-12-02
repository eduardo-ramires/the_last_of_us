package com.example.firstapp.controller;

import com.example.firstapp.model.Usuario;
import com.example.firstapp.util.Janela;
import com.example.firstapp.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Window;

import java.util.ArrayList;

public class MenuController {

    @FXML private Label lblUsuario;
    @FXML private Button btnNoticias;
    @FXML private Button btnCategorias;
    @FXML private Button btnUsuarios;

    @FXML
    public void initialize() {
        Usuario u = Sessao.usuarioLogado;
        lblUsuario.setText("Olá, " + u.getNome() + " (" + u.getPerfil() + ")");

        // Permissões por perfil:
        // ADMIN  -> tudo
        // EDITOR -> notícias + feed + meus dados
        // LEITOR -> feed + meus dados
        boolean admin = u.getPerfil().equals("ADMIN");
        boolean editor = u.getPerfil().equals("EDITOR");

        mostrar(btnNoticias, admin || editor);
        mostrar(btnCategorias, admin);
        mostrar(btnUsuarios, admin);
    }

    private void mostrar(Button b, boolean visivel) {
        b.setVisible(visivel);
        b.setManaged(visivel); // não deixa espaço vazio quando escondido
    }

    @FXML private void onFeed()       { Janela.abrir("FeedView.fxml", "Feed de Notícias"); }
    @FXML private void onNoticias()   { Janela.abrir("NoticiaView.fxml", "Cadastro de Notícias"); }
    @FXML private void onCategorias() { Janela.abrir("CategoriaView.fxml", "Cadastro de Categorias"); }
    @FXML private void onUsuarios()   { Janela.abrir("UsuarioView.fxml", "Cadastro de Usuários"); }
    @FXML private void onMeusDados()  { Janela.abrir("MeusDadosView.fxml", "Meus Dados"); }

    @FXML
    private void onSair() {
        Sessao.usuarioLogado = null;
        // fecha todas as janelas abertas e volta para o login
        for (Window w : new ArrayList<>(Window.getWindows())) w.hide();
        Janela.abrir("LoginView.fxml", "Login");
    }
}
