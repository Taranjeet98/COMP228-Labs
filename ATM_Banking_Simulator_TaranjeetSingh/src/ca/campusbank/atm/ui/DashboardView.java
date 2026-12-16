package ca.campusbank.atm.ui;

import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.model.BankTransaction;
import ca.campusbank.atm.service.AtmService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class DashboardView {
    private final VBox root = new VBox(12);
    private final ObservableList<BankTransaction> historyData = FXCollections.observableArrayList();
    private BigDecimal currentBalance;

    public DashboardView(Account account, AtmService atmService, Runnable onLogout) {
        this.currentBalance = account.getBalance();
        root.setPadding(new Insets(16));

        Label headerLabel = new Label("Customer: " + account.getCustomerName() +
                "  |  Account: " + account.getMaskedAccountNumber());
        headerLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Label balanceLabel = new Label("Balance: $" + currentBalance);
        balanceLabel.setStyle("-fx-font-size: 14px;");

        TextField amountField = new TextField();
        amountField.setPromptText("Amount (e.g. 50.00)");
        amountField.setPrefWidth(150);

        Button depositButton = new Button("Deposit");
        Button withdrawButton = new Button("Withdraw");
        Button refreshButton = new Button("Refresh Balance");
        Button historyButton = new Button("Transaction History");
        Button logoutButton = new Button("Logout");

        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setPrefSize(22, 22);
        progressIndicator.setVisible(false);

        Label statusLabel = new Label("Ready");

        TableView<BankTransaction> table = new TableView<>(historyData);
        table.setPrefHeight(240);

        TableColumn<BankTransaction, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("transactionId"));

        TableColumn<BankTransaction, LocalDateTime> timeCol = new TableColumn<>("Date/Time");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("transactionTime"));

        TableColumn<BankTransaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("transactionType"));

        TableColumn<BankTransaction, BigDecimal> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<BankTransaction, BigDecimal> afterCol = new TableColumn<>("Resulting Balance");
        afterCol.setCellValueFactory(new PropertyValueFactory<>("balanceAfter"));

        table.getColumns().addAll(idCol, timeCol, typeCol, amountCol, afterCol);

        Runnable setBusyState = () -> {
            depositButton.setDisable(true);
            withdrawButton.setDisable(true);
            refreshButton.setDisable(true);
            historyButton.setDisable(true);
            progressIndicator.setVisible(true);
            statusLabel.setText("Processing...");
        };

        Runnable clearBusyState = () -> {
            depositButton.setDisable(false);
            withdrawButton.setDisable(false);
            refreshButton.setDisable(false);
            historyButton.setDisable(false);
            progressIndicator.setVisible(false);
        };

        depositButton.setOnAction(e -> runAmountOperation(
            atmService, account.getAccountId(), "DEPOSIT", amountField.getText(),
            balanceLabel, statusLabel, setBusyState, clearBusyState, table
        ));

        withdrawButton.setOnAction(e -> runAmountOperation(
            atmService, account.getAccountId(), "WITHDRAWAL", amountField.getText(),
            balanceLabel, statusLabel, setBusyState, clearBusyState, table
        ));

        refreshButton.setOnAction(e -> {
            setBusyState.run();
            Task<BigDecimal> task = new Task<>() {
                @Override
                protected BigDecimal call() throws Exception {
                    return atmService.refreshBalance(account.getAccountId());
                }
            };
            task.setOnSucceeded(ev -> {
                currentBalance = task.getValue();
                balanceLabel.setText("Balance: $" + currentBalance);
                clearBusyState.run();
                statusLabel.setText("Successful");
            });
            task.setOnFailed(ev -> {
                clearBusyState.run();
                statusLabel.setText("Failed: " + task.getException().getMessage());
            });
            Thread t = new Thread(task);
            t.setDaemon(true);
            t.start();
        });

        historyButton.setOnAction(e -> loadHistory(
            atmService, account.getAccountId(), statusLabel, setBusyState, clearBusyState
        ));

        logoutButton.setOnAction(e -> onLogout.run());

        HBox actionRow = new HBox(8, amountField, depositButton, withdrawButton, progressIndicator);
        HBox navRow = new HBox(8, refreshButton, historyButton, logoutButton);

        root.getChildren().addAll(headerLabel, balanceLabel, actionRow, navRow, statusLabel, table);

        loadHistory(atmService, account.getAccountId(), statusLabel, setBusyState, clearBusyState);
    }

    private void runAmountOperation(AtmService atmService, int accountId, String type, String rawAmount,
                                    Label balanceLabel, Label statusLabel,
                                    Runnable setBusyState, Runnable clearBusyState,
                                    TableView<BankTransaction> table) {
        BigDecimal amount;
        try {
            amount = atmService.parseAndValidateAmount(rawAmount);
        } catch (IllegalArgumentException ex) {
            statusLabel.setText("Failed: " + ex.getMessage());
            return;
        }

        setBusyState.run();
        Task<BigDecimal> task = new Task<>() {
            @Override
            protected BigDecimal call() throws Exception {
                return atmService.processOperation(accountId, type, amount);
            }
        };

        task.setOnSucceeded(ev -> {
            currentBalance = task.getValue();
            balanceLabel.setText("Balance: $" + currentBalance);
            clearBusyState.run();
            statusLabel.setText("Successful");
            loadHistory(atmService, accountId, statusLabel, setBusyState, clearBusyState);
        });

        task.setOnFailed(ev -> {
            clearBusyState.run();
            Throwable ex = task.getException();
            statusLabel.setText("Failed: " + (ex != null && ex.getMessage() != null
                    ? ex.getMessage() : "Operation error"));
        });

        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    private void loadHistory(AtmService atmService, int accountId, Label statusLabel,
                             Runnable setBusyState, Runnable clearBusyState) {
        setBusyState.run();
        Task<List<BankTransaction>> task = new Task<>() {
            @Override
            protected List<BankTransaction> call() throws Exception {
                return atmService.getHistory(accountId);
            }
        };

        task.setOnSucceeded(ev -> {
            historyData.setAll(task.getValue());
            clearBusyState.run();
            statusLabel.setText("Successful");
        });

        task.setOnFailed(ev -> {
            clearBusyState.run();
            Throwable ex = task.getException();
            statusLabel.setText("Failed: " + (ex != null && ex.getMessage() != null
                    ? ex.getMessage() : "Could not load history"));
        });

        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    public Parent getRoot() {
        return root;
    }
}