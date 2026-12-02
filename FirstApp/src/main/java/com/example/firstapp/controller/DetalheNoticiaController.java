package com.example.firstapp.controller;

import com.example.firstapp.model.Noticia;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;

// Visualização completa de uma notícia do feed
public class DetalheNoticiaController {

    @FXML private Label lblTitulo;
    @FXML private Label lblInfo;
    @FXML private Label lblResumo;
    @FXML private ImageView imgCapa;
    @FXML private TextArea txtTexto;

    public void mostrar(Noticia n) {
        lblTitulo.setText((n.isDestaque() ? "★ " : "") + n.getTitulo());
        lblInfo.setText(n.getCategoriaNome() + "  |  Por " + n.getAutorNome() + "  |  " +
                (n.getDataPublicacao() == null ? "" : FeedController.formatar(n.getDataPublicacao())));
        lblResumo.setText(n.getResumo());
        txtTexto.setText(n.getTexto());

        // imagem de capa: só mostra se o arquivo existir
        if (n.getImagemCapa() != null && new File(n.getImagemCapa()).exists()) {
            imgCapa.setImage(new Image(new File(n.getImagemCapa()).toURI().toString()));
        } else {
            imgCapa.setVisible(false);
            imgCapa.setManaged(false);
        }
    }
}
