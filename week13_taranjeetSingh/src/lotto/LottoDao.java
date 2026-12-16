package lotto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LottoDao {

    private static final String INSERT_SQL =
            "INSERT INTO lotto_results (minimum_number, maximum_number, quantity, generated_numbers) VALUES (?, ?, ?, ?)";

    public void save(int min, int max, int qty, String numbers) throws SQLException {
        try (Connection conn = Database.getDBConnection();
             PreparedStatement pstmt = conn.prepareStatement(INSERT_SQL)) {
            pstmt.setInt(1, min);
            pstmt.setInt(2, max);
            pstmt.setInt(3, qty);
            pstmt.setString(4, numbers);
            pstmt.executeUpdate();
        }
    }
}