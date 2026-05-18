package com.gamestore.controller;

import com.gamestore.dao.UserDao;
import com.gamestore.model.SystemUser;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.SceneManager;
import com.gamestore.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.format.DateTimeFormatter;

public class AdminUsersController {

    @FXML private TableView<SystemUser>              usersTable;
    @FXML private TableColumn<SystemUser, Integer>   idCol;
    @FXML private TableColumn<SystemUser, String>    nameCol;
    @FXML private TableColumn<SystemUser, String>    emailCol;
    @FXML private TableColumn<SystemUser, String>    roleCol;
    @FXML private TableColumn<SystemUser, String>    createdCol;
    @FXML private Button                             deleteUserButton;
    @FXML private javafx.scene.control.TextField     searchField;

    private final UserDao userDao = new UserDao();
    private java.util.List<SystemUser> allUsers;

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getRole().name()));
        createdCol.setCellValueFactory(data -> {
            if (data.getValue().getCreatedAt() == null) return new SimpleStringProperty("—");
            return new SimpleStringProperty(
                    data.getValue().getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        });
        loadUsers();
    }

    private void loadUsers() {
        allUsers = userDao.findAll();
        usersTable.getItems().setAll(allUsers);
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().toLowerCase();
        if (keyword.isEmpty()) {
            usersTable.getItems().setAll(allUsers);
            return;
        }
        java.util.List<SystemUser> filtered = allUsers.stream()
                .filter(u -> (u.getName() != null && u.getName().toLowerCase().contains(keyword)) ||
                             (u.getEmail() != null && u.getEmail().toLowerCase().contains(keyword)))
                .collect(java.util.stream.Collectors.toList());
        usersTable.getItems().setAll(filtered);
    }

    @FXML
    private void handleExportPDF() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Save Users PDF Report");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        fileChooser.setInitialFileName("UsersReport_" + java.time.LocalDate.now() + ".pdf");
        
        java.io.File file = fileChooser.showSaveDialog(usersTable.getScene().getWindow());
        if (file != null) {
            try {
                com.gamestore.util.PdfExportUtil.exportUsersToPdf(file, usersTable.getItems());
                AlertHelper.showInfo("Success", "Users PDF report generated successfully.");
            } catch (Exception e) {
                AlertHelper.showError("Error", "Failed to generate PDF report: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleDeleteSelectedUser() {
        SystemUser selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a user to delete.");
            return;
        }
        if (selected.getId() == SessionManager.getInstance().getCurrentUser().getId()) {
            AlertHelper.showError("Not Allowed", "You cannot delete your own account.");
            return;
        }
        if (!AlertHelper.showConfirmation("Delete User",
                "Permanently delete user \"" + selected.getName() + "\"?")) return;
        userDao.delete(selected.getId());
        loadUsers();
    }

    @FXML
    private void handleBack() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.ADMIN_DASHBOARD);
    }
}
