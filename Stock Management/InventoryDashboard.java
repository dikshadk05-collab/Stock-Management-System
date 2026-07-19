import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class InventoryDashboard extends JFrame implements ActionListener {
    JPanel topPanel, leftPanel, rightPanel, subPanelMasters, subPanelTransactions, subPanelReports;
    JButton mastersBtn, transactionBtn, reportsBtn, exitBtn;
    JButton categoryBtn, productBtn, customerBtn, supplierBtn; // Masters Sub-options
    JButton voucherBtn, invoiceBtn; // Transactions Sub-options
    JButton stockSummaryBtn, profitLossBtn, voucherReportsBtn; // Reports Sub-options

    Connection con; // Database connection
    CategoryForm cf;
    ProductForm pf;
    CustomerForm sf;
    SupplierForm supf;
    VoucherForm vf;
    InvoiceForm inf;
    StockSummaryReport srep;
    ProfitLossReport plrep;
    VoucherReport vrep;
    CategoryDisplay cd;
    ProductDisplay pd;
    CustomerDisplay sd;
    SupplierDisplay supd;

    InventoryDashboard() {
        super("Stock Management System");
        setLayout(null);
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3307/stockmanagement", "root", "");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Error connecting to database: " + e);
        }

        // Top Panel - Accountancy Period, Date, Company Title
        topPanel = new JPanel();
        topPanel.setLayout(null);
        topPanel.setBounds(0, 0, 800, 60);
        topPanel.setBackground(Color.LIGHT_GRAY);
        add(topPanel);

        // Accountancy Period (Left Corner)
        JLabel periodLabel = new JLabel("Current Accountancy Period: 2024-25");
        periodLabel.setFont(new Font("Arial", Font.BOLD, 14));
        periodLabel.setBounds(20, 10, 250, 20);
        topPanel.add(periodLabel);

        // Current Date (Right Corner)
        String currentDate = new SimpleDateFormat("dd-MM-yyyy").format(new Date());
        JLabel dateLabel = new JLabel("Date: " + currentDate);
        dateLabel.setFont(new Font("Arial", Font.BOLD, 14));
        dateLabel.setBounds(600, 10, 200, 20);
        topPanel.add(dateLabel);

        // Company Title Centered Below Period and Date
        JLabel companyTitle = new JLabel("Shree Arya Enterprises 24-25", SwingConstants.CENTER);
        companyTitle.setFont(new Font("Arial", Font.BOLD, 18));
        companyTitle.setBounds(200, 30, 400, 30);
        topPanel.add(companyTitle);

        // Horizontal Line Below Title
        JSeparator titleLine = new JSeparator(SwingConstants.HORIZONTAL);
        titleLine.setBounds(0, 58, 800, 2);
        add(titleLine);

        // Left Panel (Company Name Display)
        leftPanel = new JPanel();
        leftPanel.setLayout(null);
        leftPanel.setBounds(0, 60, 250, 540);
        leftPanel.setBackground(new Color(30, 30, 30)); // Dark background
        add(leftPanel);

        // Company Name Label
        JLabel companyLabel = new JLabel("Shree Arya Enterprises", SwingConstants.CENTER);
        companyLabel.setForeground(Color.WHITE);
        companyLabel.setFont(new Font("Arial", Font.BOLD, 16));
        companyLabel.setBounds(10, 20, 230, 30);
        leftPanel.add(companyLabel);

        // Center Vertical Line
        JSeparator verticalLine = new JSeparator(SwingConstants.VERTICAL);
        verticalLine.setBounds(250, 60, 2, 540);
        verticalLine.setBackground(Color.BLACK);
        add(verticalLine);

        // Right Panel (Gateway of System)
        rightPanel = new JPanel();
        rightPanel.setLayout(null);
        rightPanel.setBounds(252, 60, 548, 540);
        rightPanel.setBackground(new Color(245, 245, 245));
        add(rightPanel);

        // Gateway of System Box
        JPanel gatewayBox = new JPanel();
        gatewayBox.setLayout(null);
        gatewayBox.setBounds(50, 50, 300, 400);
        gatewayBox.setBackground(new Color(220, 220, 220));
        rightPanel.add(gatewayBox);

        JLabel gatewayLabel = new JLabel("Gateway of System", SwingConstants.CENTER);
        gatewayLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gatewayLabel.setBounds(50, 10, 200, 30);
        gatewayBox.add(gatewayLabel);

        // Masters Button
        mastersBtn = new JButton("Masters");
        mastersBtn.setBounds(50, 50, 200, 30);
        gatewayBox.add(mastersBtn);
        mastersBtn.addActionListener(this);

        // Sub-panel for Masters
        subPanelMasters = new JPanel();
        subPanelMasters.setLayout(null);
        subPanelMasters.setBounds(50, 90, 200, 160); //increased height to accomodate supplier
        subPanelMasters.setBackground(new Color(200, 200, 200));
        subPanelMasters.setVisible(false);
        gatewayBox.add(subPanelMasters);

        categoryBtn = new JButton("Category");
        categoryBtn.setBounds(10, 10, 180, 30);
        subPanelMasters.add(categoryBtn);
        categoryBtn.addActionListener(this);

        productBtn = new JButton("Product");
        productBtn.setBounds(10, 50, 180, 30);
        subPanelMasters.add(productBtn);
        productBtn.addActionListener(this);

        customerBtn = new JButton("Customer");
        customerBtn.setBounds(10, 90, 180, 30);
        subPanelMasters.add(customerBtn);
        customerBtn.addActionListener(this);

        supplierBtn = new JButton("Supplier");
        supplierBtn.setBounds(10, 130, 180, 30);
        subPanelMasters.add(supplierBtn);
        supplierBtn.addActionListener(this);

        // Transactions Button
        transactionBtn = new JButton("Transaction");
        transactionBtn.setBounds(50, 220, 200, 30);
        gatewayBox.add(transactionBtn);
        transactionBtn.addActionListener(this);

        // Sub-panel for Transactions
        subPanelTransactions = new JPanel();
        subPanelTransactions.setLayout(null);
        subPanelTransactions.setBounds(50, 260, 200, 80);
        subPanelTransactions.setBackground(new Color(200, 200, 200));
        subPanelTransactions.setVisible(false);
        gatewayBox.add(subPanelTransactions);

        voucherBtn = new JButton("Voucher");
        voucherBtn.setBounds(10, 10, 180, 30);
        subPanelTransactions.add(voucherBtn);
        voucherBtn.addActionListener(this);

        invoiceBtn = new JButton("Invoice");
        invoiceBtn.setBounds(10, 50, 180, 30);
        subPanelTransactions.add(invoiceBtn);
        invoiceBtn.addActionListener(this);

        // Reports Button
        reportsBtn = new JButton("Reports");
        reportsBtn.setBounds(50, 360, 200, 30);
        gatewayBox.add(reportsBtn);
        reportsBtn.addActionListener(this);

        // Sub-panel for Reports
        subPanelReports = new JPanel();
        subPanelReports.setLayout(null);
        subPanelReports.setBounds(50, 400, 200, 110);
        subPanelReports.setBackground(new Color(200, 200, 200));
        subPanelReports.setVisible(false);
        gatewayBox.add(subPanelReports);

        stockSummaryBtn = new JButton("Stock Summary");
        stockSummaryBtn.setBounds(10, 10, 180, 30);
        subPanelReports.add(stockSummaryBtn);
        stockSummaryBtn.addActionListener(this);

        profitLossBtn = new JButton("Profit & Loss");
        profitLossBtn.setBounds(10, 50, 180, 30);
        subPanelReports.add(profitLossBtn);
        profitLossBtn.addActionListener(this);

        voucherReportsBtn = new JButton("Voucher Reports");
        voucherReportsBtn.setBounds(10, 90, 180, 30);
        subPanelReports.add(voucherReportsBtn);
        voucherReportsBtn.addActionListener(this);

        // Exit Button
        exitBtn = new JButton("Exit");
        exitBtn.setBounds(50, 520, 200, 30);
        gatewayBox.add(exitBtn);
        exitBtn.addActionListener(this);

        // Action Listeners for Expand/Collapse
        mastersBtn.addActionListener(e -> subPanelMasters.setVisible(!subPanelMasters.isVisible()));
        transactionBtn.addActionListener(e -> subPanelTransactions.setVisible(!subPanelTransactions.isVisible()));
        reportsBtn.addActionListener(e -> subPanelReports.setVisible(!subPanelReports.isVisible()));

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == exitBtn) {
            System.exit(0);
        } else if (source == categoryBtn) {
            cf = new CategoryForm((JFrame) null, con);
        } else if (source == productBtn) {
            pf = new ProductForm((JFrame) null, con);
        } else if (source == customerBtn) {
            sf = new CustomerForm((JFrame) null, con);
        } else if (source == supplierBtn) {
            supf = new SupplierForm((JFrame) null, con);
        } else if (source == voucherBtn){
            vf = new VoucherForm((JFrame)null,con);
        } else if (source == invoiceBtn){
            inf = new InvoiceForm((JFrame)null,con);
        } else if (source == stockSummaryBtn) {
            srep = new StockSummaryReport((JFrame) null, con);
        } else if (source == profitLossBtn){
            plrep = new ProfitLossReport((JFrame)null, con);
        } else if (source == voucherReportsBtn){
            vrep = new VoucherReport((JFrame)null, con);
        }
    }

    public static void main(String[] args) {
        new InventoryDashboard();
    }
}