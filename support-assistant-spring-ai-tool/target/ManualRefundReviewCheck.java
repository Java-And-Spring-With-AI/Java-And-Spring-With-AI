import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ManualRefundReviewCheck {

    public static void main(String[] args) throws Exception {
        try (Connection connection = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/support_rag", "postgres", "postgres");
             PreparedStatement statement = connection.prepareStatement("""
                     SELECT COUNT(*), MIN(review_id::text), MIN(reason)
                     FROM refund_review_requests
                     WHERE refund_id = ?
                     """)) {
            statement.setString(1, "RF-1042");
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                System.out.printf("row_count=%d review_id=%s reason=%s%n",
                        result.getLong(1), result.getString(2), result.getString(3));
            }
        }
    }
}
