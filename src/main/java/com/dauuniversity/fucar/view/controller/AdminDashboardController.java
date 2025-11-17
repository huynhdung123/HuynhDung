package com.dauuniversity.fucar.view.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminDashboardController {

    @FXML private void openCustomerManagement() throws IOException { loadWindow("/fxml/UserManagement.fxml", "Quản lý khách hàng"); }
    @FXML private void openCarManagement() throws IOException { loadWindow("/fxml/ManageCar.fxml", "Quản lý xe"); }
    @FXML private void openRentalManagement() throws IOException { loadWindow("/fxml/RentalManagement.fxml", "Quản lý hợp đồng"); }
    @FXML private void openReportStatistic() throws IOException { loadWindow("/fxml/ReportStatistic.fxml", "Báo cáo thống kê"); }

    @FXML
    private void logout() {
        try {
            Stage current = (Stage) javafx.stage.Window.getWindows().stream()
                    .filter(Stage.class::isInstance).map(Stage.class::cast)
                    .filter(Stage::isShowing).findFirst().orElse(null);
            if (current != null) current.close();

            Parent root = FXMLLoader.load(getClass().getResource("/fxml/Login.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Đăng nhập FUCar");
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadWindow(String fxml, String title) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxml));
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();
    }
}