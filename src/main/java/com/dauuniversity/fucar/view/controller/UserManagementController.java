package com.dauuniversity.fucar.view.controller;

import com.dauuniversity.fucar.dao.repository.AccountRepository;
import com.dauuniversity.fucar.dao.repository.CustomerRepository;
import com.dauuniversity.fucar.entity.Account;
import com.dauuniversity.fucar.entity.Customer;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class UserManagementController {

    @FXML private TableView<Account> userTable;
    @FXML private TableColumn<Account, Integer> colSTT;
    @FXML private TableColumn<Account, Integer> colId;
    @FXML private TableColumn<Account, String> colUsername;
    @FXML private TableColumn<Account, String> colFullName;
    @FXML private TableColumn<Account, String> colEmail;
    @FXML private TableColumn<Account, String> colRole;

    private final AccountRepository accountRepo = new AccountRepository();
    private final CustomerRepository customerRepo = new CustomerRepository();

    @FXML private void initialize() {
        setupTable();
        loadUsers();
    }

    private void setupTable() {
        colSTT.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || getIndex() < 0 ? null : String.valueOf(getIndex() + 1));
            }
        });

        colId.setCellValueFactory(new PropertyValueFactory<>("accountID"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("accountName"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

        colFullName.setCellValueFactory(cell -> {
            Customer c = customerRepo.findByAccountID(cell.getValue().getAccountID());
            return new javafx.beans.property.SimpleStringProperty(c != null ? c.getCustomerName() : "N/A");
        });

        colEmail.setCellValueFactory(cell -> {
            Customer c = customerRepo.findByAccountID(cell.getValue().getAccountID());
            return new javafx.beans.property.SimpleStringProperty(c != null ? c.getEmail() : "N/A");
        });
    }

    private void loadUsers() {
        userTable.setItems(FXCollections.observableArrayList(accountRepo.findAll()));
    }

    @FXML private void addUser() { openForm(null); }

    @FXML private void editUser() {
        Account selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn người dùng để sửa!", Alert.AlertType.ERROR);
            return;
        }
        openForm(selected);
    }

    @FXML private void deleteUser() {
        Account selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn người dùng để xóa!", Alert.AlertType.ERROR);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Xóa người dùng: " + selected.getAccountName() + "?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                try {
                    accountRepo.delete(selected.getAccountID());
                    loadUsers();
                    showAlert("Thành công", "Xóa thành công!", Alert.AlertType.INFORMATION);
                } catch (Exception e) {
                    showAlert("Lỗi", "Không thể xóa: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            }
        });
    }

    @FXML private void refresh() {
        loadUsers();
        showAlert("Thành công", "Danh sách đã được làm mới!", Alert.AlertType.INFORMATION);
    }

    private void openForm(Account account) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/UserForm.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(account == null ? "Thêm người dùng" : "Sửa: " + account.getAccountName());

            UserFormController controller = loader.getController();
            controller.setAccount(account);
            controller.setParentController(this);

            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            loadUsers();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không mở được form: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    public void saveAccount(Account account) {
        try {
            if (account.getAccountID() == null) {
                accountRepo.save(account);
            } else {
                accountRepo.update(account);
            }
            loadUsers();
            showAlert("Thành công", "Lưu thành công!", Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không thể lưu: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String msg, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}