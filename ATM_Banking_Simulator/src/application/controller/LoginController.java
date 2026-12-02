package application.controller;


import application.Main;
import application.model.Account;
import application.service.AtmService;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoginController {
    private final Main app;
    private final AtmService service;

    public LoginController(Main app, AtmService service) {
        this.app = app;
        this.service = service;
    }

    public Parent getView() {
        VBox card = new VBox(14);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30, 35, 30, 35));
        card.setMaxWidth(360);
        card.setStyle(
            "-fx-background-color: #ffffff;" +
            "-fx-border-color: #d5dbdb;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 10, 0, 0, 3);"
        );

        Label title = new Label("CAMPUS BANK");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1b365d;");

        Label subtitle = new Label("Educational ATM Simulation");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #7f8c8d;");

        GridPane formGrid = new GridPane();
        formGrid.setVgap(10);
        formGrid.setAlignment(Pos.CENTER);

        Label lblAcc = new Label("Account Number");
        lblAcc.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        TextField numberField = new TextField();
        numberField.setPromptText("e.g: 101");
        numberField.setPrefWidth(260);
        numberField.setPrefHeight(34);

        Label lblPin = new Label("PIN");
        lblPin.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Enter 4-digit PIN");
        pinField.setPrefWidth(260);
        pinField.setPrefHeight(34);

        formGrid.add(lblAcc, 0, 0);
        formGrid.add(numberField, 0, 1);
        formGrid.add(lblPin, 0, 2);
        formGrid.add(pinField, 0, 3);

        Button loginBtn = new Button("Login");
        loginBtn.setDefaultButton(true);
        loginBtn.setPrefWidth(260);
        loginBtn.setPrefHeight(38);
        loginBtn.setStyle("-fx-background-color: #1b365d; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");

        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setMaxSize(24, 24);
        spinner.setVisible(false);

        Label message = new Label();
        message.setWrapText(true);
        message.setMaxWidth(260);
        message.setAlignment(Pos.CENTER);

        loginBtn.setOnAction(e -> {
            if (numberField.getText().isBlank() || pinField.getText().isBlank()) {
                message.setStyle("-fx-text-fill: #c0392b;");
                message.setText("Please enter both account number and PIN.");
                return;
            }
            loginBtn.setDisable(true);
            spinner.setVisible(true);
            message.setStyle("-fx-text-fill: #2980b9;");
            message.setText("Verifying credentials...");

            Task<Account> task = new Task<>() {
                @Override
                protected Account call() throws Exception {
                    return service.login(numberField.getText().trim(), pinField.getText().trim());
                }
            };

            task.setOnSucceeded(ev -> {
                loginBtn.setDisable(false);
                spinner.setVisible(false);
                Account acc = task.getValue();
                if (acc == null) {
                    message.setStyle("-fx-text-fill: #c0392b;");
                    message.setText("Invalid account number or PIN.");
                } else {
                    app.showDashboard(acc);
                }
            });

            task.setOnFailed(ev -> {
                loginBtn.setDisable(false);
                spinner.setVisible(false);
                message.setStyle("-fx-text-fill: #c0392b;");
                message.setText("Database error: " + task.getException().getMessage());
            });

            new Thread(task).start();
        });

        card.getChildren().addAll(title, subtitle, new Separator(), formGrid, loginBtn, spinner, message);

        StackPane root = new StackPane(card);
        root.setStyle("-fx-background-color: #eef2f5;");
        root.setPadding(new Insets(25));
        return root;
    }
}
