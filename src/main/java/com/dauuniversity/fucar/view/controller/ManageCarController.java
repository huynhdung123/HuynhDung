// File: src/main/java/com/dauuniversity/fucar/view/controller/ManageCarController.java
package com.dauuniversity.fucar.view.controller;

import com.dauuniversity.fucar.dao.repository.CarProducerRepository;
import com.dauuniversity.fucar.dao.repository.CarRepository;
import com.dauuniversity.fucar.dao.repository.RentRepository;
import com.dauuniversity.fucar.entity.Car;
import com.dauuniversity.fucar.entity.CarProducer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class ManageCarController implements Initializable {

    @FXML private TableView<Car> carTable;
    @FXML private TableColumn<Car, Integer> colSTT;
    @FXML private TableColumn<Car, Integer> colId;
    @FXML private TableColumn<Car, String> colName;
    @FXML private TableColumn<Car, String> colBrand;
    @FXML private TableColumn<Car, Integer> colYear;
    @FXML private TableColumn<Car, Double> colPrice;
    @FXML private TableColumn<Car, String> colColor;
    @FXML private TableColumn<Car, String> colStatus;
    @FXML private TableColumn<Car, Integer> colCapacity;
    @FXML private TableColumn<Car, String> colDescription;
    @FXML private TableColumn<Car, LocalDate> colImportDate;

    private final CarRepository carRepo = new CarRepository();
    private final CarProducerRepository producerRepo = new CarProducerRepository();
    private final RentRepository rentRepo = new RentRepository(); // ĐÃ CÓ
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        loadCars();
    }

    private void setupColumns() {
        // STT
        colSTT.setCellFactory(column -> new TableCell<Car, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || getIndex() < 0 ? null : String.valueOf(getIndex() + 1));
            }
        });

        colId.setCellValueFactory(new PropertyValueFactory<>("carID"));
        colName.setCellValueFactory(new PropertyValueFactory<>("carName"));

        colBrand.setCellValueFactory(cellData -> {
            CarProducer p = cellData.getValue().getProducer();
            return new SimpleStringProperty(p != null ? p.getProducerName() : "N/A");
        });

        colYear.setCellValueFactory(new PropertyValueFactory<>("carModelYear"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("rentPrice"));
        colColor.setCellValueFactory(new PropertyValueFactory<>("color"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colCapacity.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colImportDate.setCellValueFactory(new PropertyValueFactory<>("importDate"));

        colImportDate.setCellFactory(column -> new TableCell<Car, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setText(empty || date == null ? null : dateFormatter.format(date));
            }
        });

        colId.setVisible(false);
    }

    public void loadCars() {
        try {
            carTable.setItems(FXCollections.observableArrayList(carRepo.findAll()));
        } catch (Exception e) {
            showError("Lỗi tải dữ liệu", "Không thể kết nối CSDL: " + e.getMessage());
            e.printStackTrace();
        }
    }


    @FXML private void addCar(ActionEvent event) { openForm(null); }

    @FXML private void editCar(ActionEvent event) {
        Car selected = carTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Chọn xe", "Vui lòng chọn xe để sửa!");
            return;
        }
        openForm(selected);
    }

    @FXML
    private void deleteCar(ActionEvent event) {
        Car selected = carTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Lỗi", "Vui lòng chọn xe để xóa!");
            return;
        }

        boolean isRented = rentRepo.existsByCarID(selected.getCarID());

        if (isRented) {
            selected.setStatus("Deleted");
            carRepo.update(selected);
            showInfo("Xe đã được đánh dấu xóa (đang có hợp đồng thuê)!");
        } else {
            carRepo.delete(selected.getCarID());
            showInfo("Xóa xe thành công!");
        }
        loadCars();
    }

    @FXML private void refresh(ActionEvent event) {
        loadCars();
        showInfo("Danh sách xe đã được làm mới!");
    }

    private void openForm(Car car) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CarForm.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(car == null ? "Thêm xe mới" : "Sửa xe: " + car.getCarName());

            CarFormController controller = loader.getController();
            controller.setCar(car);
            controller.setParentController(this);

            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            loadCars();
        } catch (IOException e) {
            showError("Lỗi", "Không mở được form: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void saveCar(Car car) {
        try {
            if (car.getCarID() == null) {
                carRepo.save(car);
            } else {
                carRepo.update(car);
            }
            loadCars();
            showInfo("Lưu xe thành công!");
        } catch (Exception e) {
            showError("Lỗi lưu", "Không thể lưu xe: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ================== HÀM HIỂN THỊ THÔNG BÁO (CHỈ DÙNG 2 HÀM NÀY) ==================
    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Thông báo");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}