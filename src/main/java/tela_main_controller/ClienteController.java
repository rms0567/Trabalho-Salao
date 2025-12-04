package tela_main_controller;

import dao.DAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.Cliente;

public class ClienteController {
    
    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    @FXML private PasswordField txtConfirmarSenha;
    @FXML private TextField txtTelefone;
    @FXML private DatePicker dataNascimento;
    @FXML private ComboBox<String> comboTipoCabelo;
    @FXML private ComboBox<String> comboCorCabelo;
    @FXML private TextArea txtObservacoes;
    
    @FXML
    public void initialize() {
        // Configurar comboboxes
        comboTipoCabelo.getItems().addAll(
            "Liso", "Ondulado", "Cacheado", "Crespo", "Químico"
        );
        
        comboCorCabelo.getItems().addAll(
            "Loiro", "Moreno", "Ruivo", "Preto", "Castanho", "Grisalho", "Colorido"
        );
    }
    
    @FXML
    private void cadastrarCliente() {
        try {
            // Validações
            if (!validarCampos()) {
                return;
            }
            
            // Criar novo cliente
            Cliente novoCliente = new Cliente(
                txtNome.getText(),
                txtEmail.getText(),
                txtSenha.getText(),
                txtTelefone.getText()
            );
            
            // Campos opcionais
            if (dataNascimento.getValue() != null) {
                novoCliente.setDataNascimento(dataNascimento.getValue());
            }
            if (comboTipoCabelo.getValue() != null) {
                novoCliente.setTipoCabelo(comboTipoCabelo.getValue());
            }
            if (comboCorCabelo.getValue() != null) {
                novoCliente.setCorCabelo(comboCorCabelo.getValue());
            }
            if (txtObservacoes.getText() != null && !txtObservacoes.getText().trim().isEmpty()) {
                novoCliente.setObservacoes(txtObservacoes.getText());
            }
            
            // Salvar no banco
            new DAO<>(Cliente.class).incluirTransacional(novoCliente);
            
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Cadastro Realizado");
            alerta.setHeaderText("Sucesso!");
            alerta.setContentText("Cliente cadastrado com sucesso!");
            alerta.showAndWait();
            
            limparCampos();
            
        } catch (Exception e) {
            e.printStackTrace();
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Erro");
            alerta.setHeaderText("Erro ao cadastrar cliente");
            alerta.setContentText("Erro: " + e.getMessage());
            alerta.showAndWait();
        }
    }
    
    // Métodos para cadastro com redes sociais (apenas demonstrativos)
    @FXML
    private void cadastrarComGoogle() {
        mostrarInfoCadastroSocial("Google");
    }
    
    @FXML
    private void cadastrarComFacebook() {
        mostrarInfoCadastroSocial("Facebook");
    }
    
    @FXML
    private void cadastrarComInstagram() {
        mostrarInfoCadastroSocial("Instagram");
    }
    
    private void mostrarInfoCadastroSocial(String redeSocial) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Cadastro com " + redeSocial);
        alerta.setHeaderText("Funcionalidade em desenvolvimento");
        alerta.setContentText("O cadastro com " + redeSocial + " estará disponível em breve!");
        alerta.showAndWait();
        
        // Preenche alguns campos automaticamente para demonstração
        if (txtNome.getText().isEmpty()) {
            txtNome.setText("Usuário " + redeSocial);
        }
        if (txtEmail.getText().isEmpty()) {
            txtEmail.setText("usuario@" + redeSocial.toLowerCase() + ".com");
        }
    }
    
    private boolean validarCampos() {
        if (txtNome.getText().trim().isEmpty()) {
            mostrarErro("Nome é obrigatório");
            return false;
        }
        if (txtEmail.getText().trim().isEmpty()) {
            mostrarErro("Email é obrigatório");
            return false;
        }
        if (txtSenha.getText().trim().isEmpty()) {
            mostrarErro("Senha é obrigatória");
            return false;
        }
        if (!txtSenha.getText().equals(txtConfirmarSenha.getText())) {
            mostrarErro("Senhas não conferem");
            return false;
        }
        return true;
    }
    
    private void mostrarErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Erro de Validação");
        alerta.setHeaderText(mensagem);
        alerta.showAndWait();
    }
    
    @FXML
    private void limparCampos() {
        txtNome.clear();
        txtEmail.clear();
        txtSenha.clear();
        txtConfirmarSenha.clear();
        txtTelefone.clear();
        dataNascimento.setValue(null);
        comboTipoCabelo.setValue(null);
        comboCorCabelo.setValue(null);
        txtObservacoes.clear();
    }
}