package tela_main_controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtSenha;

    @FXML
    private Label lblMensagem;

    @FXML
    private void handleLogin() {
        String usuario = txtUsuario.getText();
        String senha = txtSenha.getText();

        // Validação simples
        if (usuario.isEmpty() || senha.isEmpty()) {
            lblMensagem.setText("Por favor, preencha todos os campos.");
            return;
        }

        // Autenticação simples para teste
        if (autenticar(usuario, senha)) {
            try {
                // Fecha a tela de login
                Stage stage = (Stage) txtUsuario.getScene().getWindow();
                stage.close();

                // Abre a tela principal
                Parent root = FXMLLoader.load(getClass().getResource("/telas/view/MainLayout.fxml"));
                Scene scene = new Scene(root);
                Stage mainStage = new Stage();
                mainStage.setTitle("Salão Beleza Única - Sistema de Gestão");
                mainStage.setScene(scene);
                mainStage.setMaximized(true);
                mainStage.show();

            } catch (IOException e) {
                e.printStackTrace();
                mostrarErro("Erro ao carregar o sistema: " + e.getMessage());
            }
        } else {
            lblMensagem.setText("Usuário ou senha inválidos.");
        }
    }

    @FXML
    private void abrirCadastroCliente() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/telas/view/TelaCadastroCliente.fxml"));
            Scene scene = new Scene(root);
            Stage stage = new Stage();
            stage.setTitle("Cadastro de Cliente");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao abrir cadastro: " + e.getMessage());
        }
    }

    private boolean autenticar(String usuario, String senha) {
        // Implementação simples para teste
        // USUÁRIO: admin, SENHA: 123
        return "admin".equals(usuario) && "123".equals(senha);
    }

    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}