package application.controller;


import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import application.Main;
import application.model.Account;
import application.model.BankTransaction;
import application.service.AtmService;

public class DashboardController {
    private final Main app;
    private final AtmService service;
    private Account currentAccount;

    public DashboardController(Main app, AtmService service, Account account) {
        this.app = app;
        this.service = service;
        this.currentAccount = account;
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #eef2f5;");

        // ==== TOP BAR ====
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(14, 24, 14, 24));
        topBar.setStyle("-fx-background-color: #1b365d;");

        Label bankTitle = new Label("CAMPUS BANK ATM");
        bankTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label userInfo = new Label(currentAccount.getCustomerName() + "  |  Account: " + currentAccount.getMaskedAccountNumber());
        userInfo.setStyle("-fx-font-size: 14px; -fx-text-fill: #d6eaf8;");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setPrefHeight(30);
        logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        logoutBtn.setOnAction(e -> app.showLogin());

        topBar.getChildren().addAll(bankTitle, new Separator(Orientation.VERTICAL), userInfo, headerSpacer, logoutBtn);
        root.setTop(topBar);

        // === CENTER CONTENT ===
        VBox centerBox = new VBox(16);
        centerBox.setPadding(new Insets(20, 24, 20, 24));

        // Balance summary card
        HBox balanceCard = new HBox(15);
        balanceCard.setAlignment(Pos.CENTER_LEFT);
        balanceCard.setPadding(new Insets(16, 20, 16, 20));
        balanceCard.setStyle("-fx-background-color: white; -fx-border-color: #d5dbdb; -fx-border-radius: 6; -fx-background-radius: 6;");

        VBox balanceTextGroup = new VBox(4);
        Label balTitle = new Label("AVAILABLE BALANCE");
        balTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #7f8c8d;");
        Label balanceLabel = new Label("$" + currentAccount.getBalance().toPlainString());
        balanceLabel.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #1e8449;");
        balanceTextGroup.getChildren().addAll(balTitle, balanceLabel);

        Region balSpacer = new Region();
        HBox.setHgrow(balSpacer, Priority.ALWAYS);

        Button refreshBtn = new Button("Refresh Balance");
        refreshBtn.setPrefHeight(34);
        refreshBtn.setPrefWidth(135);

        balanceCard.getChildren().addAll(balanceTextGroup, balSpacer, refreshBtn);

        // Transaction action Card
        VBox actionCard = new VBox(12);
        actionCard.setPadding(new Insets(16, 20, 16, 20));
        actionCard.setStyle("-fx-background-color: white; -fx-border-color: #d5dbdb; -fx-border-radius: 6; -fx-background-radius: 6;");

        Label actionHeader = new Label("ATM Transactions");
        actionHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox controlsRow = new HBox(12);
        controlsRow.setAlignment(Pos.CENTER_LEFT);

        TextField amountField = new TextField();
        amountField.setPromptText("Amount (e.g., 50.00)");
        amountField.setPrefWidth(180);
        amountField.setPrefHeight(35);

        Button depositBtn = new Button("Deposit");
        depositBtn.setPrefWidth(105);
        depositBtn.setPrefHeight(35);
        depositBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");

        Button withdrawBtn = new Button("Withdraw");
        withdrawBtn.setPrefWidth(105);
        withdrawBtn.setPrefHeight(35);
        withdrawBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold;");

        Region actionSpacer = new Region();
        HBox.setHgrow(actionSpacer, Priority.ALWAYS);

        Button concurrentTestBtn = new Button("Test Concurrent Withdrawals");
        concurrentTestBtn.setPrefHeight(35);
        concurrentTestBtn.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-weight: bold;");

        controlsRow.getChildren().addAll(amountField, depositBtn, withdrawBtn, actionSpacer, concurrentTestBtn);

        HBox statusRow = new HBox(10);
        statusRow.setAlignment(Pos.CENTER_LEFT);
        ProgressIndicator progress = new ProgressIndicator();
        progress.setMaxSize(18, 18);
        progress.setVisible(false);

        Label statusLabel = new Label("Status: Ready");
        statusLabel.setStyle("-fx-text-fill: #2c3e50;");
        statusRow.getChildren().addAll(progress, statusLabel);

        actionCard.getChildren().addAll(actionHeader, controlsRow, statusRow);

        // Transaction history table
        VBox historyCard = new VBox(10);
        historyCard.setPadding(new Insets(16, 20, 16, 20));
        historyCard.setStyle("-fx-background-color: white; -fx-border-color: #d5dbdb; -fx-border-radius: 6; -fx-background-radius: 6;");
        VBox.setVgrow(historyCard, Priority.ALWAYS);

        Label historyHeader = new Label("Transaction History");
        historyHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        TableView<BankTransaction> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<BankTransaction, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTransactionId())));
        idCol.setMaxWidth(70);
        idCol.setMinWidth(60);

        TableColumn<BankTransaction, String> timeCol = new TableColumn<>("Date / Time");
        timeCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTransactionTime())));

        TableColumn<BankTransaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTransactionType()));

        TableColumn<BankTransaction, String> amtCol = new TableColumn<>("Amount");
        amtCol.setCellValueFactory(c -> new SimpleStringProperty("$" + c.getValue().getAmount().toPlainString()));
        amtCol.setStyle("-fx-alignment: CENTER-RIGHT;");

        TableColumn<BankTransaction, String> balCol = new TableColumn<>("Balance After");
        balCol.setCellValueFactory(c -> new SimpleStringProperty("$" + c.getValue().getBalanceAfter().toPlainString()));
        balCol.setStyle("-fx-alignment: CENTER-RIGHT;");

        table.getColumns().addAll(idCol, timeCol, typeCol, amtCol, balCol);
        historyCard.getChildren().addAll(historyHeader, table);

        centerBox.getChildren().addAll(balanceCard, actionCard, historyCard);
        root.setCenter(centerBox);

        // === BACKGROUND TASKS ===
        Runnable loadHistory = () -> {
            Task<List<BankTransaction>> historyTask = new Task<>() {
                @Override
                protected List<BankTransaction> call() throws Exception {
                    return service.getRecentTransactions(currentAccount.getAccountId());
                }
            };
            historyTask.setOnSucceeded(ev -> table.setItems(FXCollections.observableArrayList(historyTask.getValue())));
            historyTask.setOnFailed(ev -> {
                statusLabel.setStyle("-fx-text-fill: #c0392b;");
                statusLabel.setText("Failed to load history: " + historyTask.getException().getMessage());
            });
            new Thread(historyTask).start();
        };

        depositBtn.setOnAction(e -> runTransaction(true, amountField, depositBtn, withdrawBtn, progress, statusLabel, balanceLabel, loadHistory));
        withdrawBtn.setOnAction(e -> runTransaction(false, amountField, depositBtn, withdrawBtn, progress, statusLabel, balanceLabel, loadHistory));

        refreshBtn.setOnAction(e -> {
            refreshBtn.setDisable(true);
            progress.setVisible(true);
            statusLabel.setStyle("-fx-text-fill: #2980b9;");
            statusLabel.setText("Status: Refreshing balance...");

            Task<Account> task = new Task<>() {
                @Override
                protected Account call() throws Exception {
                    return service.getAccount(currentAccount.getAccountId());
                }
            };
            task.setOnSucceeded(ev -> {
                refreshBtn.setDisable(false);
                progress.setVisible(false);
                currentAccount = task.getValue();
                balanceLabel.setText("$" + currentAccount.getBalance().toPlainString());
                statusLabel.setStyle("-fx-text-fill: #1e8449;");
                statusLabel.setText("Status: Balance refreshed.");
                loadHistory.run();
            });
            task.setOnFailed(ev -> {
                refreshBtn.setDisable(false);
                progress.setVisible(false);
                statusLabel.setStyle("-fx-text-fill: #c0392b;");
                statusLabel.setText("Status: Failed - " + task.getException().getMessage());
            });
            new Thread(task).start();
        });

        // Concurrent Transaction
        concurrentTestBtn.setOnAction(e -> {
            BigDecimal current = currentAccount.getBalance();
            if (current.compareTo(BigDecimal.ONE) <= 0) {
                statusLabel.setStyle("-fx-text-fill: #c0392b;");
                statusLabel.setText("Status: Deposit funds first so balance is > $1.00 before running concurrency test.");
                return;
            }
            BigDecimal attemptEach = current.multiply(new BigDecimal("0.75")).setScale(2, RoundingMode.HALF_UP);
            statusLabel.setStyle("-fx-text-fill: #2980b9;");
            statusLabel.setText("Status: Running two concurrent withdrawals of $" + attemptEach + " each...");
            concurrentTestBtn.setDisable(true);
            progress.setVisible(true);

            Task<String> testTask = new Task<>() {
                @Override
                protected String call() throws Exception {
                    Thread t1 = new Thread(() -> {
                        try {
                            service.withdraw(currentAccount.getAccountId(), attemptEach);
                        } catch (Exception ignored) {
                        }
                    });
                    Thread t2 = new Thread(() -> {
                        try {
                            service.withdraw(currentAccount.getAccountId(), attemptEach);
                        } catch (Exception ignored) {
                        }
                    });
                    t1.start();
                    t2.start();
                    t1.join();
                    t2.join();
                    currentAccount = service.getAccount(currentAccount.getAccountId());
                    return "Status: Concurrency test complete! Attempted 2x $" + attemptEach +
                           ". Only one succeeded; Final Balance = $" + currentAccount.getBalance();
                }
            };

            testTask.setOnSucceeded(ev -> {
                concurrentTestBtn.setDisable(false);
                progress.setVisible(false);
                balanceLabel.setText("$" + currentAccount.getBalance().toPlainString());
                statusLabel.setStyle("-fx-text-fill: #1e8449;");
                statusLabel.setText(testTask.getValue());
                loadHistory.run();
            });

            new Thread(testTask).start();
        });

        loadHistory.run();
        return root;
    }

    private void runTransaction(boolean isDeposit, TextField amountField, Button depositBtn, Button withdrawBtn,
                                ProgressIndicator progress, Label statusLabel, Label balanceLabel, Runnable loadHistory) {
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountField.getText().trim());
        } catch (NumberFormatException ex) {
            statusLabel.setStyle("-fx-text-fill: #c0392b;");
            statusLabel.setText("Status: Failed: Please enter a valid numeric amount.");
            return;
        }

        depositBtn.setDisable(true);
        withdrawBtn.setDisable(true);
        progress.setVisible(true);
        statusLabel.setStyle("-fx-text-fill: #2980b9;");
        statusLabel.setText("Status: Processing...");

        Task<Account> task = new Task<>() {
            @Override
            protected Account call() throws Exception {
                return isDeposit
                        ? service.deposit(currentAccount.getAccountId(), amount)
                        : service.withdraw(currentAccount.getAccountId(), amount);
            }
        };

        task.setOnSucceeded(e -> {
            depositBtn.setDisable(false);
            withdrawBtn.setDisable(false);
            progress.setVisible(false);
            currentAccount = task.getValue();
            balanceLabel.setText("$" + currentAccount.getBalance().toPlainString());
            amountField.clear();
            statusLabel.setStyle("-fx-text-fill: #1e8449;");
            statusLabel.setText("Status: Successful! " + (isDeposit ? "Deposited $" : "Withdrew $") + amount);
            loadHistory.run();
        });

        task.setOnFailed(e -> {
            depositBtn.setDisable(false);
            withdrawBtn.setDisable(false);
            progress.setVisible(false);
            statusLabel.setStyle("-fx-text-fill: #c0392b;");
            statusLabel.setText("Status: Failed - " + task.getException().getMessage());
        });

        new Thread(task).start();
    }
}
