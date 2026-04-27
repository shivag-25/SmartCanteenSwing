package smartcanteen.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import smartcanteen.DBConnection;
import smartcanteen.model.FoodItem;

public class FoodItemDAO {
    public boolean addFoodItem(FoodItem item) throws SQLException {
        String sql = "INSERT INTO food_items(name, price, available) VALUES(?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getName());
            statement.setDouble(2, item.getPrice());
            statement.setBoolean(3, item.isAvailable());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateFoodItem(FoodItem item) throws SQLException {
        String sql = "UPDATE food_items SET name = ?, price = ?, available = ? WHERE id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getName());
            statement.setDouble(2, item.getPrice());
            statement.setBoolean(3, item.isAvailable());
            statement.setInt(4, item.getId());
            return statement.executeUpdate() > 0;
        }
    }

    public List<FoodItem> getAllItems() throws SQLException {
        List<FoodItem> items = new ArrayList<>();
        String sql = "SELECT id, name, price, available FROM food_items ORDER BY id";
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                items.add(new FoodItem(
                        resultSet.getInt("id"),
                        resultSet.getString("name"),
                        resultSet.getDouble("price"),
                        resultSet.getBoolean("available")
                ));
            }
        }
        return items;
    }

    public int countItems() throws SQLException {
        String sql = "SELECT COUNT(*) FROM food_items";
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            return resultSet.next() ? resultSet.getInt(1) : 0;
        }
    }

    public int countAvailableItems() throws SQLException {
        String sql = "SELECT COUNT(*) FROM food_items WHERE available = true";
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            return resultSet.next() ? resultSet.getInt(1) : 0;
        }
    }
}
