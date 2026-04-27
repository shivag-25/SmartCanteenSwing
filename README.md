# SmartCanteenSwing

This folder contains a Swing-based UI upgrade of the original CLI canteen project.

## Structure

```text
SmartCanteenSwing/
  src/
    smartcanteen/
      DBConnection.java
      Main.java
      dao/
        FoodItemDAO.java
        OrderDAO.java
        UserDAO.java
      model/
        FoodItem.java
        User.java
      ui/
        DashboardUI.java
        LoginUI.java
```

## Features

- Login screen for admin access
- Dashboard with canteen summary cards
- Add, update, and view food items in a table
- MySQL-backed DAO layer compatible with the original `food_items` table

## Database configuration

The application reads database settings from environment variables when available:

- `CANTEEN_DB_URL`
- `CANTEEN_DB_USER`
- `CANTEEN_DB_PASSWORD`

Defaults:

- URL: `jdbc:mysql://localhost:3306/canteen_db`
- User: `root`
- Password: empty string

If a `users` table is not available, the login screen accepts the demo credentials:

- Username: `admin`
- Password: `admin123`

## Compile and run

```bash
cd SmartCanteenSwing
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out smartcanteen.Main
```
