import com.girlkun.database.GirlkunDB;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/** Live integration smoke test; run against a disposable/staging database with ant db-test. */
public final class DatabaseSmokeTest {
    private DatabaseSmokeTest() { }
    public static void main(String[] args) throws Exception {
        Class.forName("com.mysql.jdbc.Driver");
        try (Connection connection = GirlkunDB.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT 1, DATABASE(), VERSION()")) {
            if (!result.next() || result.getInt(1) != 1) {
                throw new IllegalStateException("Database smoke query did not return 1.");
            }
            System.out.println("PASS: MySQL connection established through GirlkunDB.");
            System.out.println("Database: " + result.getString(2));
            System.out.println("Server version: " + result.getString(3));
        }
    }
}
