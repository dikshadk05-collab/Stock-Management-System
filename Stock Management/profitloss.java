public import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProfitLossReport {

    private JTextArea reportTextArea;
    private JButton generateReportButton;
    private JFrame frame;
    private String dbUrl = "jdbc:mysql://localhost:3306/your_database"; // Replace with your database URL
    private String dbUser = "your_username"; // Replace with your database username
    private String dbPassword = "your_password"; // Replace with your database password

    public static void main(String[] args) {
        ProfitLossReport report = new ProfitLossReport();
        report.initialize();
    }

    public void initialize() {
        frame = new JFrame("Profit and Loss Report");
        frame.setSize(600, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());

        reportTextArea = new JTextArea();
        reportTextArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(reportTextArea);

        generateReportButton = new JButton("Generate Report");

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(generateReportButton, BorderLayout.SOUTH);

        frame.add(panel);

        generateReportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateAndDisplayReport();
            }
        });

        frame.setVisible(true);
    }

    private void generateAndDisplayReport() {
        try (Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword)) {

            List<Order> orders = fetchOrders(connection);
            List<Transaction> transactions = fetchTransactions(connection);

            double totalRevenue = 0;
            double totalCOGS = 0;

            for (Transaction transaction : transactions) {
                totalRevenue += transaction.rate * transaction.quantity;
                totalCOGS += calculateCOGS(connection, transaction.productId, transaction.quantity);
            }

            double grossProfit = totalRevenue - totalCOGS;

            String report = "Profit and Loss Report:\n" +
                    "Total Revenue: $" + totalRevenue + "\n" +
                    "Total COGS: $" + totalCOGS + "\n" +
                    "Gross Profit: $" + grossProfit;

            reportTextArea.setText(report);

        } catch (SQLException e) {
            reportTextArea.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private double calculateCOGS(Connection connection, int productId, int quantity) throws SQLException {
        String query = "SELECT cost_price FROM product WHERE product_id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, productId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getDouble("cost_price") * quantity;
                }
            }
        }
        return 0;
    }

    private List<Order> fetchOrders(Connection connection) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String query = "SELECT order_id, order_date, bill_no, total_amount FROM orders";
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                int orderId = resultSet.getInt("order_id");
                Date orderDate = resultSet.getDate("order_date");
                String billNo = resultSet.getString("bill_no");
                double totalAmount = resultSet.getDouble("total_amount");
                orders.add(new Order(orderId, orderDate, billNo, totalAmount));
            }
        }
        return orders;
    }

    private List<Transaction> fetchTransactions(Connection connection) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        String query = "SELECT transaction_id, product_id, order_id, rate, quantity, transaction_date FROM transaction";
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                int transactionId = resultSet.getInt("transaction_id");
                int productId = resultSet.getInt("product_id");
                int orderId = resultSet.getInt("order_id");
                double rate = resultSet.getDouble("rate");
                int quantity = resultSet.getInt("quantity");
                Date transactionDate = resultSet.getDate("transaction_date");
                transactions.add(new Transaction(transactionId, productId, orderId, rate, quantity, transactionDate));
            }
        }
        return transactions;
    }

    static class Order {
        int orderId;
        Date orderDate;
        String billNo;
        double totalAmount;

        public Order(int orderId, Date orderDate, String billNo, double totalAmount) {
            this.orderId = orderId;
            this.orderDate = orderDate;
            this.billNo = billNo;
            this.totalAmount = totalAmount;
        }
    }

    static class Transaction {
        int transactionId;
        int productId;
        int orderId;
        double rate;
        int quantity;
        Date transactionDate;

        public Transaction(int transactionId, int productId, int orderId, double rate, int quantity, Date transactionDate) {
            this.transactionId = transactionId;
            this.productId = productId;
            this.orderId = orderId;
            this.rate = rate;
            this.quantity = quantity;
            this.transactionDate = transactionDate;
        }
    }
}
