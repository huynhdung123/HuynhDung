// File: src/main/java/com/dauuniversity/fucar/view/controller/LoginController.java
package com.dauuniversity.fucar.view.controller;

import com.dauuniversity.fucar.dao.repository.AccountRepository;
import com.dauuniversity.fucar.entity.Account;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;

    private final AccountRepository accountRepo = new AccountRepository();

    @FXML
    private void login(ActionEvent event) {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Lỗi", "Vui lòng nhập tên đăng nhập và mật khẩu!");
            return;
        }

        Account account = accountRepo.findByUsernameAndPassword(username, password);

        if (account == null) {
            showError("Lỗi", "Sai tên đăng nhập hoặc mật khẩu!");
            return;
        }

        try {
            Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            String role = account.getRole();

            if ("Admin".equalsIgnoreCase(role)) {
                // MỞ DASHBOARD ADMIN – CÓ NÚT BÁO CÁO THỐNG KÊ!!!
                Parent root = FXMLLoader.load(getClass().getResource("/fxml/AdminDashboard.fxml"));
                Scene scene = new Scene(root);
                currentStage.setScene(scene);
                currentStage.setTitle("FU Car - Admin Dashboard");
                currentStage.centerOnScreen();
                currentStage.show();
            } 
            else if ("Customer".equalsIgnoreCase(role)) {
                // Giữ nguyên như cũ cho khách hàng
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CustomerCarView.fxml"));
                Parent root = loader.load();
                
                CustomerCarController controller = loader.getController();
                controller.setLoggedInAccount(account);

                currentStage.setScene(new Scene(root));
                currentStage.setTitle("FU Car - Khách hàng");
                currentStage.centerOnScreen();
                currentStage.show();
            }

        } catch (IOException e) {
            e.printStackTrace();
            showError("Lỗi", "Không thể mở giao diện: " + e.getMessage());
        }
    }

    private void showError(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}