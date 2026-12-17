package application;

import java.time.LocalDate;
import java.time.LocalTime;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.geometry.Insets;

public class VehicleServiceBookingApp extends Application {
    private TextField txtId = new TextField();
    private TextField txtName = new TextField();
    private TextField txtPhone = new TextField();
    private TextField txtReg = new TextField();
    private TextField txtModel = new TextField();
    private ComboBox<String> cmbService = new ComboBox<>();
    private DatePicker datePicker = new DatePicker();
    private ComboBox<String> cmbTime = new ComboBox<>();
    private TableView<Booking> tableView = new TableView<>();
    private Label lblStatus = new Label("Ready.");

    @Override
    public void start(Stage stage) {
        cmbService.getItems().addAll("Oil Change", "Tire Service", "Brake Inspection", "General Maintenance");
        cmbTime.getItems().addAll("09:00", "11:00", "13:00", "15:00");
        datePicker.setEditable(false);

        Button btnBook = new Button("Book Service");
        Button btnView = new Button("View Bookings");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.addRow(0, new Label("Customer ID:"), txtId);
        grid.addRow(1, new Label("Customer Name:"), txtName);
        grid.addRow(2, new Label("Phone Number:"), txtPhone);
        grid.addRow(3, new Label("Vehicle Registration:"), txtReg);
        grid.addRow(4, new Label("Vehicle Make and Model:"), txtModel);
        grid.addRow(5, new Label("Service Type:"), cmbService);
        grid.addRow(6, new Label("Appointment Date:"), datePicker);
        grid.addRow(7, new Label("Appointment Time:"), cmbTime);
        grid.addRow(8, btnBook, btnView);

        addColumn("Booking ID", "bookingId");
        addColumn("Customer ID", "customerId");
        addColumn("Name", "customerName");
        addColumn("Phone", "phoneNumber");
        addColumn("Registration", "vehicleRegistration");
        addColumn("Model", "vehicleModel");
        addColumn("Service", "serviceType");
        addColumn("Date", "appointmentDate");
        addColumn("Time", "appointmentTime");

        btnBook.setOnAction(e -> bookService());
        btnView.setOnAction(e -> startTask("SELECT", null));

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setTop(grid);
        root.setCenter(tableView);
        root.setBottom(lblStatus);

        stage.setTitle("Vehicle Service Booking System");
        stage.setScene(new Scene(root, 950, 600));
        stage.show();
    }

    private void addColumn(String title, String property) {
        TableColumn<Booking, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        tableView.getColumns().add(column);
    }

    private void bookService() {
        try {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();
            String reg = txtReg.getText().trim();
            String model = txtModel.getText().trim();
            String service = cmbService.getValue();
            LocalDate date = datePicker.getValue();
            String time = cmbTime.getValue();

            if (id.isEmpty() || name.isEmpty() || phone.isEmpty() || reg.isEmpty() || model.isEmpty() || service == null || date == null || time == null) {
                lblStatus.setText("Error: All fields are required.");
            } else if (!phone.matches("\\d{10}")) {
                lblStatus.setText("Error: Phone number must be 10 digits.");
            } else if (!reg.matches("[A-Za-z0-9 -]{2,20}")) {
                lblStatus.setText("Error: Invalid vehicle registration.");
            } else if (date.isBefore(LocalDate.now()) || (date.equals(LocalDate.now()) && LocalTime.parse(time).isBefore(LocalTime.now()))) {
                lblStatus.setText("Error: Date or time is in the past.");
            } else {
                startTask("INSERT", new Booking(0, id, name, phone, reg, model, service, date, time));
            }
        } catch (Exception e) {
            lblStatus.setText("Error: " + e.getMessage());
        }
    }

    private void startTask(String operation, Booking booking) {
        BookingTask task = new BookingTask(operation, booking, tableView, lblStatus, this::clearForm);
        new Thread(task).start();
    }

    private void clearForm() {
        txtId.clear();
        txtName.clear();
        txtPhone.clear();
        txtReg.clear();
        txtModel.clear();
        cmbService.setValue(null);
        datePicker.setValue(null);
        cmbTime.setValue(null);
    }

    public static void main(String[] args) {
        launch(args);
    }
}