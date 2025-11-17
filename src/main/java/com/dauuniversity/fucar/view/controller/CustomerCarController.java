// File: src/main/java/com/dauuniversity/fucar/view/controller/CustomerCarController.java
package com.dauuniversity.fucar.view.controller;

import com.dauuniversity.fucar.dao.repository.CustomerRepository;
import com.dauuniversity.fucar.entity.Account;
import com.dauuniversity.fucar.entity.Car;
import com.dauuniversity.fucar.entity.CarProducer;
import com.dauuniversity.fucar.entity.Customer;
import com.dauuniversity.fucar.service.impl.CarServiceImpl;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CustomerCarController {

    @FXML private TableView<Car> carTable;
    @FXML private TableColumn<Car, Integer> colId;
    @FXML private TableColumn<Car, String> colName;
    @FXML private TableColumn<Car, String> colBrand;
    @FXML private TableColumn<Car, String> colColor;
    @FXML private TableColumn<Car, Double> colPrice;
    @FXML private TableColumn<Car, Integer> colYear;
    @FXML private TableColumn<Car, String> colStatus;
    @FXML private TableColumn<Car, Integer> colSeats;
    @FXML private TableColumn<Car, String> colDescription;

    // Thông tin khách hàng
    @FXML private Label lblCustomerID;
    @FXML private Label lblCustomerName;
    @FXML private Label lblCustomerEmail;
    @FXML private Label lblCustomerPhone;
    @FXML private Label lblCustomerIdentityCard;
    @FXML private Label lblCustomerBirthday;
    @FXML private Label lblCustomerLicenseNumber;
    @FXML private Label lblCustomerLicenseDate;

    private final CarServiceImpl carService = new CarServiceImpl();
    private final CustomerRepository customerRepo = new CustomerRepository();
    private final ObservableList<Car> carList = FXCollections.observableArrayList();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Integer accountID;

    public void setLoggedInAccount(Account account) {
        this.accountID = account.getAccountID();
        loadCustomerInfo();
        loadCars();
    }

    @FXML
    private void initialize() {
        setupTable();
    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("carID"));
        colName.setCellValueFactory(new PropertyValueFactory<>("carName"));
        colBrand.setCellValueFactory(cellData -> {
            CarProducer p = cellData.getValue().getProducer();
            return new SimpleStringProperty(p != null ? p.getProducerName() : "N/A");
        });
        colYear.setCellValueFactory(new PropertyValueFactory<>("carModelYear"));
        colColor.setCellValueFactory(new PropertyValueFactory<>("color"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("rentPrice"));
        colSeats.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        carTable.setItems(carList);
    }

    private void loadCustomerInfo() {
        if (accountID == null) {
            clearCustomerInfo();
            return;
        }

        Customer customer = customerRepo.findByAccountID(accountID);
        if (customer != null) {
            lblCustomerID.setText("ID: " + customer.getCustomerID());
            lblCustomerName.setText("Họ tên: " + customer.getCustomerName());
            lblCustomerPhone.setText("SĐT: " + nullToStr(customer.getMobile()));
            lblCustomerEmail.setText("Email: " + nullToStr(customer.getEmail()));
            lblCustomerIdentityCard.setText("CCCD: " + nullToStr(customer.getIdentityCard()));
            lblCustomerBirthday.setText("Ngày sinh: " + dateToStr(customer.getBirthday()));
            lblCustomerLicenseNumber.setText("GPLX: " + nullToStr(customer.getLicenceNumber()));
            lblCustomerLicenseDate.setText("Ngày cấp: " + dateToStr(customer.getLicenceDate()));
        } else {
            clearCustomerInfo();
            lblCustomerName.setText("Họ tên: Chưa đăng ký thông tin khách hàng");
        }
    }

    private void clearCustomerInfo() {
        lblCustomerID.setText("ID: ...");
        lblCustomerName.setText("Họ tên: ...");
        lblCustomerEmail.setText("Email: ...");
        lblCustomerPhone.setText("SĐT: ...");
        lblCustomerIdentityCard.setText("CCCD: ...");
        lblCustomerBirthday.setText("Ngày sinh: ...");
        lblCustomerLicenseNumber.setText("GPLX: ...");
        lblCustomerLicenseDate.setText("Ngày cấp: ...");
    }

    public void loadCars() {
        List<Car> cars = carService.getAllCars();
        carList.clear();
        carList.addAll(cars);
    }

    @FXML
    private void logout() {
        try {
            Stage current = (Stage) carTable.getScene().getWindow();
            current.close();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            Stage loginStage = new Stage();
            loginStage.setScene(new Scene(loader.load()));
            loginStage.setTitle("ĐĂNG NHẬP HỆ THỐNG");
            loginStage.setResizable(false);
            loginStage.show();
        } catch (IOException e) {
            showAlert("Lỗi", "Không thể quay về đăng nhập!");
        }
    }

    @FXML
    private void openRentHistory() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/RentHistory.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Lịch sử thuê xe của bạn");
            stage.setResizable(false);

            RentHistoryController controller = loader.getController();
            controller.setAccountID(this.accountID);

            stage.show();
        } catch (IOException e) {
            showAlert("Lỗi", "Không mở được lịch sử thuê xe!");
            e.printStackTrace();
        }
    }

    @FXML
    private void rentCar(ActionEvent event) {
        Car selectedCar = carTable.getSelectionModel().getSelectedItem();
        if (selectedCar == null) {
            showAlert("Lỗi", "Vui lòng chọn một xe để thuê!");
            return;
        }

        if (!"Available".equals(selectedCar.getStatus())) {
            showAlert("Lỗi", "Xe này đã được thuê hoặc không khả dụng!");
            return;
        }

        openRentCarForm(selectedCar);
    }

    private void openRentCarForm(Car car) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/RentCarForm.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Thuê xe: " + car.getCarName());
            stage.initModality(Modality.APPLICATION_MODAL);

            RentCarFormController controller = loader.getController();
            controller.setCarAndCustomer(car, accountID);
            controller.setParentController(this);

            stage.showAndWait();
            loadCars();
        } catch (IOException e) {
            showAlert("Lỗi", "Không thể mở form thuê xe!");
            e.printStackTrace();
        }
    }

    @FXML
    private void refresh(ActionEvent event) {
        loadCars();
        showAlert("Thành công", "Danh sách xe đã được làm mới!");
    }

    // HÀM HIỂN THỊ THÔNG BÁO CHUẨN – CHỈ DÙNG CÁI NÀY LÀ ĐỦ!
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Nếu muốn có lỗi đỏ thì dùng thêm cái này (tùy chọn)
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Lỗi");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String nullToStr(String s) {
        return s != null && !s.trim().isEmpty() ? s : "Chưa có";
    }

    private String dateToStr(LocalDate date) {
        return date != null ? date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "Chưa có";
    }
}