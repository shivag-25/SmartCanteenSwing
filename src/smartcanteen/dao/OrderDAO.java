package smartcanteen.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import smartcanteen.DBConnection;

public class OrderDAO {
    public int countOrders() {
        String sql = "SELECT COUNT(*) FROM orders";
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            return resultSet.next() ? resultSet.getInt(1) : 0;
        } catch (SQLException ignored) {
            return 0;
        }
    }
}
