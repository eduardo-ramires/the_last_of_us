package com.example.firstapp;

import com.example.firstapp.dao.UsuarioDAO;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Cria o administrador via código (admin@museu.com / admin123) se ainda não houver usuários
        try {
            new UsuarioDAO().criarAdminPadrao();
        } catch (SQLException e) {
            System.out.println("Não foi possível criar o admin padrão: " + e.getMessage());
        }

        FXMLLoader fxml = new FXMLLoader(
                HelloApplication.class.getResource("/com/example/firstapp/view/LoginView.fxml")
        );
        Scene scene = new Scene(fxml.load());
        stage.setTitle("Login");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
