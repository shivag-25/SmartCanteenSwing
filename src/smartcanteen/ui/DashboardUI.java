package smartcanteen.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import smartcanteen.dao.FoodItemDAO;
import smartcanteen.dao.OrderDAO;
import smartcanteen.model.FoodItem;
import smartcanteen.model.User;

public class DashboardUI extends JFrame {
    private final User user;
    private final FoodItemDAO foodItemDAO = new FoodItemDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Price", "Available"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable itemTable = new JTable(tableModel);
    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JCheckBox availableBox = new JCheckBox("Available");
    private final JLabel totalItemsValue = new JLabel("0", SwingConstants.CENTER);
    private final JLabel availableItemsValue = new JLabel("0", SwingConstants.CENTER);
    private final JLabel totalOrdersValue = new JLabel("0", SwingConstants.CENTER);
    private final DecimalFormat priceFormat = new DecimalFormat("0.00");

    public DashboardUI(User user) {
        this.user = user;
        setTitle("Smart Canteen Dashboard");
        setSize(980, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        add(buildContent());
        bindTableSelection();
        refreshDashboard();
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(new Color(245, 241, 234));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        return root;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Welcome, " + user.getFullName());
        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        JLabel subtitle = new JLabel("Role: " + user.getRole());
        subtitle.setForeground(new Color(90, 90, 90));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);
        header.add(buildStatsPanel(), BorderLayout.CENTER);
        return header;
    }

    private JPanel buildStatsPanel() {
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 12));
        stats.setOpaque(false);
        stats.add(createStatCard("Food Items", totalItemsValue));
        stats.add(createStatCard("Available", availableItemsValue));
        stats.add(createStatCard("Orders", totalOrdersValue));
        return stats;
    }

    private JPanel createStatCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(255, 252, 246));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(216, 204, 188)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setForeground(new Color(112, 87, 62));
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new GridLayout(1, 2, 16, 16));
        center.setOpaque(false);
        center.add(buildFormPanel());
        center.add(buildTablePanel());
        return center;
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(null);
        form.setBackground(new Color(255, 252, 246));
        form.setBorder(BorderFactory.createTitledBorder("Manage Food Item"));

        addLabeledField(form, "Item ID", idField, 20, 40);
        addLabeledField(form, "Item Name", nameField, 20, 110);
        addLabeledField(form, "Price", priceField, 20, 180);

        availableBox.setBounds(20, 245, 140, 28);
        availableBox.setOpaque(false);
        form.add(availableBox);

        JButton addButton = new JButton("Add Item");
        addButton.setBounds(20, 300, 120, 34);
        addButton.addActionListener(e -> addItem());
        form.add(addButton);

        JButton updateButton = new JButton("Update Item");
        updateButton.setBounds(155, 300, 130, 34);
        updateButton.addActionListener(e -> updateItem());
        form.add(updateButton);

        JButton clearButton = new JButton("Clear");
        clearButton.setBounds(300, 300, 100, 34);
        clearButton.addActionListener(e -> clearForm());
        form.add(clearButton);

        JLabel note = new JLabel("<html>Select a row to edit an existing item.<br>ID is optional for new items.</html>");
        note.setBounds(20, 360, 320, 60);
        note.setForeground(new Color(90, 90, 90));
        form.add(note);

        return form;
    }

    private void addLabeledField(JPanel panel, String label, JTextField field, int x, int y) {
        JLabel jLabel = new JLabel(label);
        jLabel.setBounds(x, y, 100, 24);
        panel.add(jLabel);

        field.setBounds(x, y + 28, 240, 30);
        panel.add(field);
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(255, 252, 246));
        panel.setBorder(BorderFactory.createTitledBorder("Food Items"));

        itemTable.setRowHeight(24);
        panel.add(new JScrollPane(itemTable), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshDashboard());
        panel.add(refreshButton, BorderLayout.SOUTH);
        return panel;
    }

    private void bindTableSelection() {
        itemTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = itemTable.getSelectedRow();
                if (selectedRow < 0) {
                    return;
                }
                idField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 0)));
                nameField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 1)));
                priceField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 2)));
                availableBox.setSelected("Yes".equals(String.valueOf(tableModel.getValueAt(selectedRow, 3))));
            }
        });
    }

    private void addItem() {
        try {
            FoodItem item = readForm(false);
            if (foodItemDAO.addFoodItem(item)) {
                JOptionPane.showMessageDialog(this, "Food item added successfully.");
                refreshDashboard();
                clearForm();
            }
        } catch (IllegalArgumentException | SQLException ex) {
            showError(ex);
        }
    }

    private void updateItem() {
        try {
            FoodItem item = readForm(true);
            if (foodItemDAO.updateFoodItem(item)) {
                JOptionPane.showMessageDialog(this, "Food item updated successfully.");
                refreshDashboard();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "No item was updated. Check the item ID.");
            }
        } catch (IllegalArgumentException | SQLException ex) {
            showError(ex);
        }
    }

    private FoodItem readForm(boolean requireId) {
        String idText = idField.getText().trim();
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        if (priceText.isEmpty()) {
            throw new IllegalArgumentException("Price is required.");
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Price must be a valid number.");
        }

        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }

        if (requireId) {
            if (idText.isEmpty()) {
                throw new IllegalArgumentException("Select or enter an item ID to update.");
            }
            try {
                return new FoodItem(Integer.parseInt(idText), name, price, availableBox.isSelected());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Item ID must be a valid number.");
            }
        }
        return new FoodItem(name, price, availableBox.isSelected());
    }

    private void refreshDashboard() {
        try {
            List<FoodItem> items = foodItemDAO.getAllItems();
            tableModel.setRowCount(0);
            for (FoodItem item : items) {
                tableModel.addRow(new Object[]{
                        item.getId(),
                        item.getName(),
                        priceFormat.format(item.getPrice()),
                        item.isAvailable() ? "Yes" : "No"
                });
            }
            totalItemsValue.setText(String.valueOf(foodItemDAO.countItems()));
            availableItemsValue.setText(String.valueOf(foodItemDAO.countAvailableItems()));
            totalOrdersValue.setText(String.valueOf(orderDAO.countOrders()));
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        priceField.setText("");
        availableBox.setSelected(false);
        itemTable.clearSelection();
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
