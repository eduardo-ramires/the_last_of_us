package com.example.firstapp.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

// Abre uma tela (FXML da pasta view) em uma janela nova e devolve o controller dela
public class Janela {

    public static <T> T abrir(String fxml, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(Janela.class.getResource("/com/example/firstapp/view/" + fxml));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(titulo);
            stage.show();
            return loader.getController();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
