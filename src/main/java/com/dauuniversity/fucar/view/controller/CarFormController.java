// File: src/main/java/com/dauuniversity/fucar/view/controller/CarFormController.java
package com.dauuniversity.fucar.view.controller;

import com.dauuniversity.fucar.dao.repository.CarProducerRepository;
import com.dauuniversity.fucar.entity.Car;
import com.dauuniversity.fucar.entity.CarProducer;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

import java.time.LocalDate;
import java.util.List;

public class CarFormController {

    // ĐÃ XÓA txtBrand
    @FXML private TextField txtName, txtModelYear, txtPrice, txtColor, txtCapacity, txtDescription;
    @FXML private DatePicker dpImportDate;
    @FXML private ComboBox<CarProducer> cbProducer;

    private Car car;
    private ManageCarController parentController;
    private final CarProducerRepository producerRepo = new CarProducerRepository();

    public void setCar(Car car) {
        this.car = car;
        if (car != null) {
            txtName.setText(car.getCarName());
            txtModelYear.setText(String.valueOf(car.getCarModelYear()));
            txtPrice.setText(String.valueOf(car.getRentPrice()));
            txtColor.setText(car.getColor());
            txtCapacity.setText(String.valueOf(car.getCapacity()));
            txtDescription.setText(car.getDescription());
            dpImportDate.setValue(car.getImportDate());
        }
    }

    public void setParentController(ManageCarController parent) {
        this.parentController = parent;
    }

    @FXML
    private void initialize() {
        List<CarProducer> producers = producerRepo.findAll();
        cbProducer.setItems(FXCollections.observableArrayList(producers));

        cbProducer.setCellFactory(lv -> new ListCell<CarProducer>() {
            @Override
            protected void updateItem(CarProducer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getProducerName());
            }
        });

        cbProducer.setButtonCell(new ListCell<CarProducer>() {
            @Override
            protected void updateItem(CarProducer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getProducerName());
            }
        });
        
        if (car != null && car.getProducerID() != null) {
            cbProducer.getSelectionModel().select(
                producers.stream()
                    .filter(p -> p.getProducerID().equals(car.getProducerID()))
                    .findFirst()
                    .orElse(null)
            );
        }
    }

    @FXML
    private void save(ActionEvent event) {
        try {
            String name = txtName.getText().trim();
            String modelYearStr = txtModelYear.getText().trim();
            String priceStr = txtPrice.getText().trim();
            String color = txtColor.getText().trim();
            String capacityStr = txtCapacity.getText().trim();
            String description = txtDescription.getText().trim();
            LocalDate importDate = dpImportDate.getValue();
            CarProducer producer = cbProducer.getValue();

            if (name.isEmpty() || modelYearStr.isEmpty() || priceStr.isEmpty() || importDate == null || producer == null) {
                showAlert("Lỗi", "Vui lòng nhập đầy đủ: Tên, Năm, Giá, Ngày nhập, Nhà sản xuất!");
                return;
            }

            int modelYear = Integer.parseInt(modelYearStr);
            double price = Double.parseDouble(priceStr);
            int capacity = capacityStr.isEmpty() ? 5 : Integer.parseInt(capacityStr);

            if (car == null) {
                car = new Car();
                car.setStatus("Available");
            }

            car.setCarName(name);
            car.setCarModelYear(modelYear);
            car.setRentPrice(price);
            car.setColor(color.isEmpty() ? "Trắng" : color);
            car.setCapacity(capacity);
            car.setDescription(description.isEmpty() ? "Không có mô tả" : description);
            car.setImportDate(importDate);
            car.setProducerID(producer.getProducerID());

            if (parentController != null) {
                parentController.saveCar(car);
            }

            closeStage(event);

        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Năm, giá, số chỗ phải là số hợp lệ!");
        } catch (Exception e) {
            showAlert("Lỗi", "Lưu thất bại: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML private void cancel(ActionEvent event) { closeStage(event); }

    private void closeStage(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}