package application;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

public class BookingTask implements Runnable {
    private final String operation;
    private final Booking booking;
    private final TableView<Booking> tableView;
    private final Label statusLbl;
    private final Runnable clearForm;

    public BookingTask(String operation, Booking booking, TableView<Booking> tableView, Label statusLbl, Runnable clearForm) {
        this.operation = operation;
        this.booking = booking;
        this.tableView = tableView;
        this.statusLbl = statusLbl;
        this.clearForm = clearForm;
    }

    @Override
    public void run() {
        try {
            if (operation.equals("INSERT")) {
                insertBooking();
                Platform.runLater(() -> {
                    clearForm.run();
                    statusLbl.setText("Booking saved successfully.");
                });
            }
            List<Booking> list = fetchBookings();
            Platform.runLater(() -> {
                tableView.getItems().setAll(list);
                if (operation.equals("SELECT")) {
                	statusLbl.setText("Loaded " + list.size() + " booking(s).");
                }
            });
        } catch (SQLException e) {
            Platform.runLater(() -> statusLbl.setText("Database error: " + e.getMessage()));
        } catch (Exception e) {
            Platform.runLater(() -> statusLbl.setText("Unexpected error: " + e.getMessage()));
        }
    }

    private void insertBooking() throws SQLException {
        String sql = "INSERT INTO service_booking (customer_id, customer_name, phone_number, "
                + "vehicle_registration, vehicle_model, service_type, appointment_date, "
                + "appointment_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, booking.getCustomerId());
            stmt.setString(2, booking.getCustomerName());
            stmt.setString(3, booking.getPhoneNumber());
            stmt.setString(4, booking.getVehicleRegistration());
            stmt.setString(5, booking.getVehicleModel());
            stmt.setString(6, booking.getServiceType());
            stmt.setDate(7, Date.valueOf(booking.getAppointmentDate()));
            stmt.setString(8, booking.getAppointmentTime());
            stmt.executeUpdate();
        }
    }

    private List<Booking> fetchBookings() throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM service_booking ORDER BY booking_id DESC";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Booking(rs.getInt("booking_id"), rs.getString("customer_id"),
                        rs.getString("customer_name"), rs.getString("phone_number"),
                        rs.getString("vehicle_registration"), rs.getString("vehicle_model"),
                        rs.getString("service_type"), rs.getDate("appointment_date").toLocalDate(),
                        rs.getString("appointment_time")));
            }
        }
        return list;
    }
}