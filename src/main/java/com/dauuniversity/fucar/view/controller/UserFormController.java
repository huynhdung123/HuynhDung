package com.dauuniversity.fucar.view.controller;

import com.dauuniversity.fucar.entity.Account;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class UserFormController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cbRole;

    private Account account;
    private UserManagementController parentController;

    @FXML private void initialize() {
        cbRole.getItems().addAll("Admin", "Customer");
    }

    public void setAccount(Account account) {
        this.account = account;
        if (account != null) {
            txtUsername.setText(account.getAccountName());
            cbRole.setValue(account.getRole());
            txtPassword.setPromptText("Để trống nếu không đổi");
        } else {
            txtUsername.clear();
            txtPassword.clear();
            cbRole.setValue(null);
        }
    }

    public void setParentController(UserManagementController parent) {
        this.parentController = parent;
    }

    @FXML private void save() {
        if (txtUsername.getText().trim().isEmpty()) {
            showAlert("Lỗi", "Vui lòng nhập tên đăng nhập!", Alert.AlertType.ERROR);
            return;
        }

        if (account == null) account = new Account();
        account.setAccountName(txtUsername.getText().trim());
        account.setRole(cbRole.getValue());

        if (!txtPassword.getText().isEmpty()) {
            account.setPassword(txtPassword.getText());
        }

        if (parentController != null) {
            parentController.saveAccount(account);
        }
        close();
    }

    @FXML private void cancel() { close(); }

    private void close() {
        Stage stage = (Stage) txtUsername.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String msg, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}