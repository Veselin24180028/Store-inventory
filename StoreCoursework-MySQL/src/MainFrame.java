import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MainFrame extends JFrame {
    private static final String CARD_SELECT = "SELECT";
    private static final String CARD_INSERT = "INSERT";
    private static final String CARD_UPDATE = "UPDATE";
    private static final String CARD_DELETE = "DELETE";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final ProductDAO productDAO = new ProductDAO();

    private DefaultTableModel selectTableModel;
    private JTable selectTable;

    private JTextField insertNameField;
    private JTextField insertCategoryField;
    private JTextField insertPriceField;
    private JTextField insertQuantityField;

    private JTextField updateIdField;
    private JTextField updateNameField;
    private JTextField updateCategoryField;
    private JTextField updatePriceField;
    private JTextField updateQuantityField;

    private JTextField deleteIdField;
    private DefaultTableModel deleteTableModel;
    private JTable deleteTable;

    public MainFrame() {
        setTitle("Веселин Макавеев, фак. номер: 24180028, Магазин - Управление на стоки");
        setSize(820, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createMenuBar();

        contentPanel.add(createSelectPanel(), CARD_SELECT);
        contentPanel.add(createInsertPanel(), CARD_INSERT);
        contentPanel.add(createUpdatePanel(), CARD_UPDATE);
        contentPanel.add(createDeletePanel(), CARD_DELETE);

        add(contentPanel, BorderLayout.CENTER);
        showPanel(CARD_SELECT);
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu operationsMenu = new JMenu("Операции");
        JMenuItem selectItem = new JMenuItem("Преглед на стоки (SELECT)");
        JMenuItem insertItem = new JMenuItem("Добавяне на стока (INSERT)");
        JMenuItem updateItem = new JMenuItem("Редакция на стока (UPDATE)");
        JMenuItem deleteItem = new JMenuItem("Изтриване на стока (DELETE)");
        JMenuItem exitItem = new JMenuItem("Изход");

        selectItem.addActionListener(e -> showPanel(CARD_SELECT));
        insertItem.addActionListener(e -> showPanel(CARD_INSERT));
        updateItem.addActionListener(e -> showPanel(CARD_UPDATE));
        deleteItem.addActionListener(e -> showPanel(CARD_DELETE));
        exitItem.addActionListener(e -> dispose());

        operationsMenu.add(selectItem);
        operationsMenu.add(insertItem);
        operationsMenu.add(updateItem);
        operationsMenu.add(deleteItem);
        operationsMenu.addSeparator();
        operationsMenu.add(exitItem);

        menuBar.add(operationsMenu);
        setJMenuBar(menuBar);
    }

    private void showPanel(String cardName) {
        cardLayout.show(contentPanel, cardName);
        if (CARD_SELECT.equals(cardName)) {
            refreshSelectTable();
        } else if (CARD_DELETE.equals(cardName)) {
            refreshDeleteTable();
        }
    }

    private JPanel createSelectPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Списък със стоки (SELECT)");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Наименование", "Категория", "Цена", "Количество"};
        selectTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        selectTable = new JTable(selectTableModel);
        panel.add(new JScrollPane(selectTable), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Обнови списъка");
        refreshButton.addActionListener(e -> refreshSelectTable());
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(refreshButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshSelectTable() {
        selectTableModel.setRowCount(0);
        try {
            List<Product> products = productDAO.getAllProducts();
            for (Product p : products) {
                selectTableModel.addRow(new Object[]{
                        p.getId(),
                        p.getProductName(),
                        p.getCategory(),
                        p.getPrice(),
                        p.getQuantity()
                });
            }
        } catch (SQLException ex) {
            showError("Грешка при зареждане на стоките: " + ex.getMessage());
        }
    }

    private JPanel createInsertPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Добавяне на нова стока (INSERT)");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        insertNameField = new JTextField();
        insertCategoryField = new JTextField();
        insertPriceField = new JTextField();
        insertQuantityField = new JTextField();

        formPanel.add(new JLabel("Наименование:"));
        formPanel.add(insertNameField);
        formPanel.add(new JLabel("Категория:"));
        formPanel.add(insertCategoryField);
        formPanel.add(new JLabel("Цена:"));
        formPanel.add(insertPriceField);
        formPanel.add(new JLabel("Количество:"));
        formPanel.add(insertQuantityField);

        panel.add(formPanel, BorderLayout.CENTER);

        JButton saveButton = new JButton("Запази стоката");
        saveButton.addActionListener(e -> handleInsert());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(saveButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void handleInsert() {
        String name = insertNameField.getText().trim();
        String category = insertCategoryField.getText().trim();
        String priceText = insertPriceField.getText().trim().replace(',', '.');
        String quantityText = insertQuantityField.getText().trim();

        if (name.isEmpty() || category.isEmpty()) {
            showError("Моля, въведете наименование и категория.");
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            int quantity = Integer.parseInt(quantityText);

            if (price < 0 || quantity < 0) {
                showError("Цената и количеството не могат да бъдат отрицателни.");
                return;
            }

            Product product = new Product(0, name, category, price, quantity);
            if (productDAO.insertProduct(product)) {
                JOptionPane.showMessageDialog(this, "Стоката е добавена успешно.");
                insertNameField.setText("");
                insertCategoryField.setText("");
                insertPriceField.setText("");
                insertQuantityField.setText("");
            } else {
                showError("Неуспешно добавяне на стоката.");
            }
        } catch (NumberFormatException ex) {
            showError("Невалидна цена или количество.");
        } catch (SQLException ex) {
            showError("Грешка при запис в базата данни: " + ex.getMessage());
        }
    }

    private JPanel createUpdatePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Редакция на стока (UPDATE)");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        updateIdField = new JTextField();
        updateNameField = new JTextField();
        updateCategoryField = new JTextField();
        updatePriceField = new JTextField();
        updateQuantityField = new JTextField();

        formPanel.add(new JLabel("ID на стоката:"));
        formPanel.add(updateIdField);
        formPanel.add(new JLabel("Ново наименование:"));
        formPanel.add(updateNameField);
        formPanel.add(new JLabel("Нова категория:"));
        formPanel.add(updateCategoryField);
        formPanel.add(new JLabel("Нова цена:"));
        formPanel.add(updatePriceField);
        formPanel.add(new JLabel("Ново количество:"));
        formPanel.add(updateQuantityField);

        panel.add(formPanel, BorderLayout.CENTER);

        JButton loadButton = new JButton("Зареди по ID");
        loadButton.addActionListener(e -> handleLoadForUpdate());

        JButton updateButton = new JButton("Запази промените");
        updateButton.addActionListener(e -> handleUpdate());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(loadButton);
        buttonPanel.add(updateButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void handleLoadForUpdate() {
        try {
            int id = Integer.parseInt(updateIdField.getText().trim());
            Product product = productDAO.getProductById(id);
            if (product == null) {
                showError("Не е намерена стока с ID " + id);
                return;
            }
            updateNameField.setText(product.getProductName());
            updateCategoryField.setText(product.getCategory());
            updatePriceField.setText(String.valueOf(product.getPrice()));
            updateQuantityField.setText(String.valueOf(product.getQuantity()));
        } catch (NumberFormatException ex) {
            showError("Моля, въведете валидно числово ID.");
        } catch (SQLException ex) {
            showError("Грешка при търсене на стока: " + ex.getMessage());
        }
    }

    private void handleUpdate() {
        String name = updateNameField.getText().trim();
        String category = updateCategoryField.getText().trim();
        String priceText = updatePriceField.getText().trim().replace(',', '.');
        String quantityText = updateQuantityField.getText().trim();

        try {
            int id = Integer.parseInt(updateIdField.getText().trim());
            double price = Double.parseDouble(priceText);
            int quantity = Integer.parseInt(quantityText);

            if (name.isEmpty() || category.isEmpty()) {
                showError("Моля, въведете наименование и категория.");
                return;
            }
            if (price < 0 || quantity < 0) {
                showError("Цената и количеството не могат да бъдат отрицателни.");
                return;
            }

            Product product = new Product(id, name, category, price, quantity);
            if (productDAO.updateProduct(product)) {
                JOptionPane.showMessageDialog(this, "Стоката е обновена успешно.");
            } else {
                showError("Не е намерена стока с ID " + id);
            }
        } catch (NumberFormatException ex) {
            showError("Невалидни данни (ID, цена или количество).");
        } catch (SQLException ex) {
            showError("Грешка при обновяване в базата данни: " + ex.getMessage());
        }
    }

    private JPanel createDeletePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Изтриване на стока (DELETE)");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Наименование", "Категория", "Цена", "Количество"};
        deleteTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        deleteTable = new JTable(deleteTableModel);
        deleteTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && deleteTable.getSelectedRow() != -1) {
                Object idVal = deleteTableModel.getValueAt(deleteTable.getSelectedRow(), 0);
                deleteIdField.setText(String.valueOf(idVal));
            }
        });
        panel.add(new JScrollPane(deleteTable), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        deleteIdField = new JTextField(8);
        JButton deleteButton = new JButton("Изтрий стоката");
        deleteButton.addActionListener(e -> handleDelete());

        actionPanel.add(new JLabel("ID за изтриване:"));
        actionPanel.add(deleteIdField);
        actionPanel.add(deleteButton);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshDeleteTable() {
        deleteTableModel.setRowCount(0);
        try {
            List<Product> products = productDAO.getAllProducts();
            for (Product p : products) {
                deleteTableModel.addRow(new Object[]{
                        p.getId(),
                        p.getProductName(),
                        p.getCategory(),
                        p.getPrice(),
                        p.getQuantity()
                });
            }
        } catch (SQLException ex) {
            showError("Грешка при зареждане на стоките: " + ex.getMessage());
        }
    }

    private void handleDelete() {
        try {
            int id = Integer.parseInt(deleteIdField.getText().trim());
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Сигурни ли сте, че искате да изтриете стока с ID " + id + "?",
                    "Потвърждение",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            if (productDAO.deleteProduct(id)) {
                JOptionPane.showMessageDialog(this, "Стоката е изтрита успешно.");
                deleteIdField.setText("");
                refreshDeleteTable();
            } else {
                showError("Не е намерена стока с ID " + id);
            }
        } catch (NumberFormatException ex) {
            showError("Моля, въведете валидно числово ID.");
        } catch (SQLException ex) {
            showError("Грешка при изтриване от базата данни: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Грешка", JOptionPane.ERROR_MESSAGE);
    }
}
