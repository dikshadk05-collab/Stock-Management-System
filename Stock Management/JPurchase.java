import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.table.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;

class Product2 {
    static Connection con;
    static PreparedStatement psi;
    static PreparedStatement pst;
    static PreparedStatement psp;
    static PreparedStatement psc;
    static PreparedStatement tdisplay;
    static PreparedStatement orderPs;
    static ResultSet rst;
    static ResultSet rsp;
    static ResultSet rsc;
    int billno, qty, Productid, supplier_id;
    float rate, amount;
    String type, supplier_name, address, contactno, city, gstno, pname;
    Date date;
    static {
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3307/stockmanagement", "root", "");
            psi = con.prepareStatement("INSERT INTO transaction2 VALUES(?, ?, ?, ?, ?, ?, ?)");
            pst = con.prepareStatement("SELECT * FROM transaction2 WHERE Bill_No = ?");
            psp = con.prepareStatement("SELECT Product_name FROM Product WHERE Product_id=?");
            psc = con.prepareStatement("SELECT * FROM supplier WHERE supplier_id=?");
            orderPs = con.prepareStatement(
                    "SELECT o.supplier_id, s.supplier_name, s.contact_no, s.address, s.city, s.gst_no, o.total_amount FROM orders2 o JOIN supplier s ON o.supplier_id = s.supplier_id WHERE o.bill_no = ?");
            tdisplay = con.prepareStatement(
                    "SELECT a.bill_no, a.date, a.type, d.supplier_id, d.supplier_name, d.contact_no, d.address, d.city, d.gst_no, a.Product_id, b.Product_name,a.rate, a.quantity, a.amount, c.cgst, c.sgst, c.total_amount FROM transaction2 a JOIN Product b ON a.Product_id = b.Product_id JOIN orders2 c ON a.bill_no = c.bill_no JOIN supplier d ON c.supplier_id = d.supplier_id WHERE a.bill_no = ?");
        } catch (Exception e1) {
            System.out.println("Database Exception" + e1);
            e1.printStackTrace();
        }
    }

    Product2() {
        Productid = 0;
        pname = "";
        rate = 0.0f;
        qty = 0;
        amount = 0.0f;
    }

    Product2(int Productid, String pname, float rate, int qty, float amount) {
        this.Productid = Productid;
        this.pname = pname;
        this.rate = rate;
        this.qty = qty;
        this.amount = amount;
    }

    void add() {
        try {

            psi.setInt(1, billno);
            psi.setDate(2, new java.sql.Date(date.getTime()));
            psi.setString(3, type);
            psi.setInt(4, Productid);
            psi.setInt(5, qty);
            psi.setFloat(6, rate);
            psi.setFloat(7, amount);
            psi.executeUpdate();
        } catch (Exception e2) {
            System.out.println("Insert error" + e2);
            e2.printStackTrace();
        }
    }

    boolean tsearch(int n) {
        boolean result = false;

        try {
            pst.setInt(1, n);
            rst = pst.executeQuery();
            result = rst.next();
        } catch (Exception e5) {
            System.out.println("transaction search error" + e5);
            e5.printStackTrace();
        }
        return result;
    }

    boolean psearch(int n) {
        boolean result1 = false;
        try {
            psp = con.prepareStatement("SELECT Product_name FROM Product WHERE Product_id=?");
            psp.setInt(1, n);
            rsp = psp.executeQuery();
            result1 = rsp.next();
            if (result1) {
                pname = rsp.getString(1);
            }
        } catch (Exception e6) {
            System.out.println("psearch error" + e6);
            e6.printStackTrace();
        }
        return result1;
    }

    boolean csearch(int n) {
        boolean result2 = false;
        try {
            psc.setInt(1, n);
            rsc = psc.executeQuery();
            result2 = rsc.next();
            if (result2) {
                supplier_name = rsc.getString("supplier_name");
                contactno = rsc.getString("contact_no");
                address = rsc.getString("address");
                city = rsc.getString("city");
                gstno = rsc.getString("gst_no");
            }
        } catch (Exception e7) {
            System.out.println("csearch  error" + e7);
            e7.printStackTrace();
        }
        return result2;
    }
}

class Purchase extends JFrame implements ActionListener, FocusListener {
    int billno, qty, Productid, supplier_id;
    float rate, amount, cgst, sgst;
    String type, supplier_name, address, contactno, city, gstno, pname;
    Date date;
    JPanel p1, p2, p3;
    JLabel l1, l2, l3, l4, l5, l6, l7, l8, l9, l10, l11, l12, l13, l14;
    JTextField t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12, t13, t14;
    JButton b1, b2, b3, b4;
    LinkedList<Product2> ls;
    Product2 pobj;

    Purchase(JFrame f, LinkedList<Product2> l) {
        super("Billing System");
        pobj = new Product2();
        ls = l;
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p1 = new JPanel(new GridBagLayout());
        p1.setBorder(BorderFactory.createTitledBorder("Bill Details"));
        p1.setBackground(Color.LIGHT_GRAY);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        l1 = new JLabel("Bill No:");
        l2 = new JLabel("Date:");
        l3 = new JLabel("Bill Type:");
        l4 = new JLabel("Supplier ID:");
        l5 = new JLabel("Supplier Name:");
        l6 = new JLabel("Contact No:");
        l7 = new JLabel("Address:");
        l8 = new JLabel("City:");
        l9 = new JLabel("GST No:");
        t1 = new JTextField(10);
        t2 = new JTextField(15);
        t3 = new JTextField(10);
        t4 = new JTextField(15);
        t5 = new JTextField(10);
        t6 = new JTextField(15);
        t7 = new JTextField(10);
        t8 = new JTextField(15);
        t9 = new JTextField(10);
        t5.setEditable(false);
        t6.setEditable(false);
        t7.setEditable(false);
        t8.setEditable(false);
        t9.setEditable(false);
        t1.addFocusListener(this);
        t4.addFocusListener(this);
        gbc.gridx = 0;
        gbc.gridy = 0;
        p1.add(l1, gbc);
        gbc.gridx = 1;
        p1.add(t1, gbc);
        gbc.gridx = 2;
        p1.add(l2, gbc);
        gbc.gridx = 3;
        p1.add(t2, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        p1.add(l3, gbc);
        gbc.gridx = 1;
        p1.add(t3, gbc);
        gbc.gridx = 2;
        p1.add(l4, gbc);
        gbc.gridx = 3;
        p1.add(t4, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        p1.add(l5, gbc);
        gbc.gridx = 1;
        p1.add(t5, gbc);
        gbc.gridx = 2;
        p1.add(l6, gbc);
        gbc.gridx = 3;
        p1.add(t6, gbc);
        gbc.gridx = 0;
        gbc.gridy = 3;
        p1.add(l7, gbc);
        gbc.gridx = 1;
        p1.add(t7, gbc);
        gbc.gridx = 2;
        p1.add(l8, gbc);
        gbc.gridx = 3;
        p1.add(t8, gbc);
        gbc.gridx = 0;
        gbc.gridy = 4;
        p1.add(l9, gbc);
        gbc.gridx = 1;
        p1.add(t9, gbc);
        p2 = new JPanel(new GridBagLayout());
        p2.setBorder(BorderFactory.createTitledBorder("Product Details"));
        p2.setBackground(Color.LIGHT_GRAY);
        GridBagConstraints gpc = new GridBagConstraints();
        gpc.fill = GridBagConstraints.HORIZONTAL;
        gpc.insets = new Insets(5, 5, 5, 5);
        l10 = new JLabel("Product ID:");
        l11 = new JLabel("Product Name:");
        l12 = new JLabel("Rate:");
        l13 = new JLabel("Ordered Quantity:");
        l14 = new JLabel("Amount:");
        t10 = new JTextField(10);
        t11 = new JTextField(15);
        t12 = new JTextField(10);
        t13 = new JTextField(15);
        t14 = new JTextField(10);
        t11.setEditable(false);
        t10.addFocusListener(this);
        t13.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                try {
                    float rate = Float.parseFloat(t12.getText());
                    int quantity = Integer.parseInt(t13.getText());
                    float amount = rate * quantity;
                    t14.setText(String.valueOf(amount));
                } catch (NumberFormatException ex) {
                    t14.setText("Invalid input");
                }
            }
        });
        gpc.gridx = 0;
        gpc.gridy = 0;
        p2.add(l10, gpc);
        gpc.gridx = 1;
        p2.add(t10, gpc);
        gpc.gridx = 2;
        p2.add(l11, gpc);
        gpc.gridx = 3;
        p2.add(t11, gpc);
        gpc.gridx = 0;
        gpc.gridy = 1;
        p2.add(l12, gpc);
        gpc.gridx = 1;
        p2.add(t12, gpc);
        gpc.gridx = 2;
        p2.add(l13, gpc);
        gpc.gridx = 3;
        p2.add(t13, gpc);
        gpc.gridx = 0;
        gpc.gridy = 2;
        p2.add(l14, gpc);
        gpc.gridx = 1;
        p2.add(t14, gpc);
        b1 = new JButton("ADD");
        b2 = new JButton("Cancel");
        b1.addActionListener(this);
        b2.addActionListener(this);
        gpc.gridx = 1;
        gpc.gridy = 3;
        p2.add(b1, gpc);
        gpc.gridx = 3;
        p2.add(b2, gpc);
        p3 = new JPanel();
        p3.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        p3.setBackground(Color.LIGHT_GRAY);
        b3 = new JButton("Ok");
        b4 = new JButton("Cancel");
        b3.addActionListener(this);
        b4.addActionListener(this);
        p3.add(b3);
        p3.add(b4);
        mainPanel.add(p1, BorderLayout.NORTH);
        mainPanel.add(p2, BorderLayout.CENTER);
        mainPanel.add(p3, BorderLayout.SOUTH);
        add(mainPanel);
        setSize(750, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        try {
            JButton b = (JButton) e.getSource();
            if (b == b1) { // ADD Product2 button
                try {
                    System.out.println("t10 text: " + t10.getText());
                    System.out.println("t13 text: " + t13.getText());
                    System.out.println("t12 text: " + t12.getText());
                    System.out.println("t14 text: " + t14.getText());
                    int ProductId = Integer.parseInt(t10.getText());
                    String ProductName = t11.getText();
                    float ProductRate = Float.parseFloat(t12.getText());
                    int ProductQty = Integer.parseInt(t13.getText());
                    float ProductAmount = ProductRate * ProductQty;
                    t14.setText(String.valueOf(ProductAmount));
                    Product2 newProduct2 = new Product2(ProductId, ProductName, ProductRate, ProductQty, ProductAmount);
                    System.out
                            .println("Before adding to list: " + newProduct2.Productid + ", " + newProduct2.pname + ", "
                                    + newProduct2.qty + ", " + newProduct2.rate + ", " + newProduct2.amount);
                    ls.add(newProduct2);
                    t10.setText("");
                    t11.setText("");
                    t12.setText("");
                    t13.setText("");
                    t14.setText("");
                    t10.requestFocus();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid number format");
                    ex.printStackTrace();
                }
            } else if (b == b2) {
                b3.requestFocus();
            } else if (b == b3) {
                System.out.println("Bill Save procedure");// OK button
                try {
                    float total = 0;
                    // Retrieve bill level data once before the loop
                    billno = Integer.parseInt(t1.getText());
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    date = sdf.parse(t2.getText());
                    type = t3.getText();
                    supplier_id = Integer.parseInt(t4.getText());
                    PreparedStatement ordersPs = Product2.con
                            .prepareStatement("INSERT INTO orders2 VALUES (?, ?, ?, ?, ?)");
                    ordersPs.setInt(1, billno);
                    ordersPs.setInt(2, supplier_id);
                    // calculate the total before the orders insert.
                    System.out.println("Size" + ls.size());
                    for (int i = 0; i < ls.size(); i++) {
                        Product2 p = ls.get(i);
                        total += p.amount;
                    }
                    cgst = total * 0.05f;
                    sgst = total * 0.05f;
                    ordersPs.setFloat(3, total);
                    ordersPs.setFloat(4, cgst);
                    ordersPs.setFloat(5, sgst);
                    ordersPs.executeUpdate();
                    ordersPs.close();
                    PreparedStatement insertPsi = null;
                    try {
                        insertPsi = Product2.con
                                .prepareStatement("INSERT INTO transaction2 VALUES(?, ?, ?, ?, ?, ?, ?)");
                    } catch (Exception e1) {
                        System.out.println("Insert Error" + e1);
                    }
                    for (int i = 0; i < ls.size(); i++) {
                        Product2 p = ls.get(i);
                        System.out.println(i);
                        System.out.println(" " + p.billno + " " + p.Productid);
                        try {
                            p.billno = billno;
                            insertPsi.setInt(1, p.billno);
                            insertPsi.setDate(2, new java.sql.Date(date.getTime()));
                            insertPsi.setString(3, type);
                            insertPsi.setInt(4, p.Productid);
                            insertPsi.setInt(5, p.qty);
                            insertPsi.setFloat(6, p.rate);
                            insertPsi.setFloat(7, p.amount);
                            insertPsi.executeUpdate();
                            System.out.println("Record Inserted");
                        } catch (SQLException e7) {
                            System.out.println("Error Product2" + e7);
                            e7.printStackTrace();
                        }
                    }
                    JOptionPane.showMessageDialog(this, "Bill Saved");
                    t1.setText("");
                    t2.setText("");
                    t3.setText("");
                    t4.setText("");
                    t5.setText("");
                    t6.setText("");
                    t7.setText("");
                    t8.setText("");
                    t9.setText("");
                    t10.setText("");
                    t11.setText("");
                    t12.setText("");
                    t13.setText("");
                    t14.setText("");
                    t1.requestFocus();
                    ls.clear();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error saving bill!");
                    ex.printStackTrace();
                }
            } else if (b == b4) {
                setVisible(false);
            }
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public void focusGained(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1) {
        }
        t2.setEditable(true);
        t4.setEditable(true);
        t10.setEditable(true);
    }

    public void focusLost(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1) { // Bill No.
            try {
                billno = Integer.parseInt(t1.getText());
                // Fetch from orders2 table
                Product2.orderPs.setInt(1, billno);
                ResultSet ordersRs = Product2.orderPs.executeQuery();

                if (ordersRs.next()) {

                    t4.setText(String.valueOf(ordersRs.getInt("supplier_id")));
                    t5.setText(ordersRs.getString("supplier_name"));
                    t6.setText(ordersRs.getString("contact_no"));
                    t7.setText(ordersRs.getString("city"));
                    t8.setText(ordersRs.getString("address"));
                    t9.setText(ordersRs.getString("gst_no"));

                    PreparedStatement transactionPs = Product2.con
                            .prepareStatement("SELECT * FROM transaction2 WHERE Bill_No = ? ");
                    transactionPs.setInt(1, billno);
                    ResultSet transactionRs = transactionPs.executeQuery();

                    if (transactionRs.next()) {
                        // Populate transaction2 details
                        date = transactionRs.getDate("date");
                        type = transactionRs.getString("type");
                        Productid = transactionRs.getInt("Product_id");
                        qty = transactionRs.getInt("quantity");
                        rate = transactionRs.getFloat("rate");
                        amount = transactionRs.getFloat("amount");

                        t2.setText("" + date);
                        t3.setText(type);
                        t10.setText("" + Productid);
                        t13.setText("" + qty);
                        t12.setText("" + rate);
                        t14.setText("" + amount);
                    }

                } else {
                    JOptionPane.showMessageDialog(this, "Bill not found.");
                }

            } catch (NumberFormatException e1) {
                JOptionPane.showMessageDialog(this, "Invalid Bill No. Please enter a number.");
                t1.requestFocus();
            } catch (SQLException e5) {
                e5.printStackTrace();
            }
        }
        if (t == t4) {
            try {
                supplier_id = Integer.parseInt(t4.getText());
                boolean result = pobj.csearch(supplier_id);
                if (result == false) {

                    t4.requestFocus(); // Redirect focus to Supplier ID field
                    return;
                } else {
                    String suppliernm = Product2.rsc.getString("supplier_name");
                    String contactno = Product2.rsc.getString("contact_no");
                    String city = Product2.rsc.getString("city");
                    String address = Product2.rsc.getString(5);
                    String gstno = Product2.rsc.getString(6);
                    t5.setText(suppliernm);
                    t6.setText(contactno);
                    t7.setText(city);
                    t8.setText(address);
                    t9.setText(gstno);
                }
            } catch (Exception ex) {
            }
        }
        if (t == t10) {
            try {
                Productid = Integer.parseInt(t10.getText());
                boolean result;

                result = pobj.psearch(Productid);

                if (result) {
                    String pname = Product2.rsp.getString(1); // Corrected index
                    t11.setText(pname);
                    b1.setEnabled(true); // enable the add button here.
                } else {
                    t11.setText(""); // clear the name if not found.
                    b1.setEnabled(false); // disable add button if Product2 not found.
                }
            } catch (Exception ex) {
                t11.setText("");
                b1.setEnabled(false);
            }
        }

    }

    public void update() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            date = sdf.parse(t2.getText());
            java.sql.Date sqlDate = new java.sql.Date(date.getTime());
            System.out.println("" + date);
            type = t3.getText();
            supplier_id = Integer.parseInt(t4.getText());
            supplier_name = t5.getText();
            contactno = t6.getText();
            city = t7.getText();
            address = t8.getText();
            gstno = t9.getText();
            Productid = Integer.parseInt(t10.getText());
            pname = t11.getText();
            rate = Float.parseFloat(t12.getText());
            qty = Integer.parseInt(t13.getText());
            amount = Float.parseFloat(t14.getText()); // Corrected to t14
            billno = billno;
            date = date;
            type = type;
            supplier_id = supplier_id;
            supplier_name = supplier_name;
            contactno = contactno;
            city = city;
            address = address;
            gstno = gstno;
            Productid = Productid;
            rate = rate;
            qty = qty;
            amount = amount;
        } catch (Exception e) {
        }
    }
}

public class JPurchase extends JFrame implements ActionListener {
    Purchase pf;
    BillDisplay bdis;
    JButton b1, b4, b5; // Removed b2 and b3
    JFrame currentFrame;
    ResultSet rs;
    Connection con;

    JPurchase(JFrame frame, ResultSet resultSet, Connection connection) {
        super("Bill Record:");
        currentFrame = frame;
        rs = resultSet;
        con = connection;
        b1 = new JButton("ADD");
        b4 = new JButton("EXIT");
        b5 = new JButton("DISPLAY");
        b1.addActionListener(this);
        b4.addActionListener(this);
        b5.addActionListener(this);
        setLayout(new FlowLayout());
        add(b1);
        add(b4);
        add(b5);
        setSize(300, 300);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        String s = e.getActionCommand();
        LinkedList<Product2> ls = null; // Declare at the method's start
        if (s.equals("EXIT")) {
            System.exit(0);
        } else {
            if (s.equals("DISPLAY")) {
                bdis = new BillDisplay(currentFrame, rs, con);
            } else {
                ls = new LinkedList<>(); // Initialize only when adding a bill
                pf = new Purchase(currentFrame, ls); // Changed bdis to currentFrame as per previous Bill constructor
            }
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame(); // Create JFrame
        ResultSet resultSet = null;
        Connection connection = null;

        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3307/stockmanagement", "root", "");
            String sql = "SELECT a.bill_no, a.date, a.type, d.supplier_id, d.supplier_name, d.contact_no, d.address, d.city, d.gst_no, a.Product_id, b.Product_name,a.rate, a.quantity, a.amount, c.cgst, c.sgst, c.total_amount FROM transaction2 a JOIN Product b ON a.Product_id = b.Product_id JOIN orders2 c ON a.bill_no = c.bill_no JOIN supplier d ON c.supplier_id = d.supplier_id WHERE a.bill_no = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, 1); // Set the bill number here.
            resultSet = preparedStatement.executeQuery(); // Create ResultSet
        } catch (SQLException e) {
            e.printStackTrace();
        }
        JPurchase a = new JPurchase(frame, resultSet, connection); // Pass all required arguments.
    }
}

class BillDisplay extends JFrame implements ActionListener {
    ResultSet rs;
    JButton b1, b2, displayButton;
    JPanel billPanel, p3;
    JTextField billNoField;
    Connection con;

    BillDisplay(JFrame f, ResultSet resultSet, Connection connection) {
        super();
        setTitle("Invoice");
        billPanel = new JPanel();
        billPanel.setLayout(new GridBagLayout());
        billPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("Bill No:"));
        billNoField = new JTextField(10);
        inputPanel.add(billNoField);
        displayButton = new JButton("Display");
        displayButton.addActionListener(this);
        inputPanel.add(displayButton);
        setLayout(new BorderLayout());
        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(billPanel), BorderLayout.CENTER);
        setSize(600, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
        p3 = new JPanel();
        b1 = new JButton("Print");
        b2 = new JButton("Back");
        p3.add(displayButton);
        p3.add(b1);
        p3.add(b2);
        b1.addActionListener(this);
        b2.addActionListener(this);
        p3.setBackground(Color.DARK_GRAY);
        add(p3, BorderLayout.SOUTH);
        rs = resultSet;
        con = connection;
    }

    public void actionPerformed(ActionEvent e) {
        JButton b = (JButton) e.getSource();
        if (b == b1) { // Print button
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPrintable(new Printable() {
                public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
                    if (pageIndex > 0) {
                        return Printable.NO_SUCH_PAGE;
                    }
                    double panelWidth = billPanel.getWidth();
                    double panelHeight = billPanel.getHeight();
                    double pageWidth = pageFormat.getImageableWidth();
                    double pageHeight = pageFormat.getImageableHeight();
                    double scaleX = pageWidth / panelWidth;
                    double scaleY = pageHeight / panelHeight;
                    double scale = Math.min(scaleX, scaleY);
                    Graphics2D g2d = (Graphics2D) graphics;
                    g2d.translate((int) pageFormat.getImageableX(), (int) pageFormat.getImageableY());
                    g2d.scale(scale, scale);
                    billPanel.printAll(graphics); // Print the panel
                    return Printable.PAGE_EXISTS;
                }
            });
            if (job.printDialog()) {
                try {
                    job.print();
                } catch (PrinterException ex) {
                    JOptionPane.showMessageDialog(this, "Printing failed: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        } else if (b == b2) {
            setVisible(false);
        } else if (b == displayButton) {
            billPanel.removeAll();
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1;
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.insets = new Insets(5, 5, 5, 5);
            try {
                int billNo = Integer.parseInt(billNoField.getText());
                if (con != null) {
                    Statement stmt = con.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
                    rs = stmt.executeQuery(
                            "SELECT a.bill_no, a.date, a.type, d.supplier_id, d.supplier_name, d.contact_no, d.address, d.city, d.gst_no, a.Product_id, b.Product_name, a.quantity, a.amount, c.cgst, c.sgst, c.total_amount, a.rate FROM transaction2 a JOIN Product b ON a.Product_id = b.Product_id JOIN orders2 c ON a.bill_no = c.bill_no JOIN supplier d ON c.supplier_id = d.supplier_id WHERE a.bill_no = "
                                    + billNo);
                    if (rs.next()) {
                        // Display general bill information
                        JLabel companyLabel = new JLabel("Shree Arya Enterprises (25-26)");
                        companyLabel.setFont(new Font("Arial", Font.BOLD, 16));
                        billPanel.add(companyLabel, gbc);
                        gbc.gridy++;
                        JLabel addressLabel = new JLabel("Ranade Mala, Abhay Nagar, Sangli - 416 416");
                        billPanel.add(addressLabel, gbc);
                        gbc.gridy++;
                        JLabel mobLabel = new JLabel("Mob - 9422612341");
                        billPanel.add(mobLabel, gbc);
                        gbc.gridy++;
                        JLabel gstLabel = new JLabel("GST No - 27AHLPK7735Q1ZF");
                        billPanel.add(gstLabel, gbc);
                        gbc.gridy++;
                        JPanel linePanel1 = new JPanel() {
                            @Override
                            protected void paintComponent(Graphics g) {
                                super.paintComponent(g);
                                g.drawLine(10, getHeight() / 2, getWidth() - 10, getHeight() / 2);
                            }
                        };
                        gbc.gridy++;
                        billPanel.add(linePanel1, gbc);
                        JPanel billDatePanel = new JPanel(new BorderLayout());
                        JLabel billNoLabel = new JLabel("Bill No - " + rs.getInt("bill_no"));
                        JLabel dateLabel = new JLabel("Date - " + rs.getDate("date"));

                        billDatePanel.add(billNoLabel, BorderLayout.WEST);
                        billDatePanel.add(dateLabel, BorderLayout.EAST); // Date on the right

                        gbc.gridy++;
                        billPanel.add(billDatePanel, gbc);

                        gbc.gridy++; // New line for Type label
                        JLabel typeLabel = new JLabel("Type - " + rs.getString("type"));
                        billPanel.add(typeLabel, gbc);

                        JPanel linePanel2 = new JPanel() {
                            @Override
                            protected void paintComponent(Graphics g) {
                                super.paintComponent(g);
                                g.drawLine(10, getHeight() / 2, getWidth() - 10, getHeight() / 2);
                            }
                        };
                        gbc.gridy++;
                        billPanel.add(linePanel2, gbc);

                        gbc.gridy++;
                        JLabel supplierIdLabel = new JLabel("Supplier ID - " + rs.getInt("supplier_id"));
                        billPanel.add(supplierIdLabel, gbc);

                        gbc.gridy++;
                        JLabel supplierNameLabel = new JLabel("Supplier Name - " + rs.getString("supplier_name"));
                        billPanel.add(supplierNameLabel, gbc);

                        gbc.gridy++;
                        JLabel addressSupplierLabel = new JLabel(
                                "Supplier Address - " + rs.getString("address") + ", " + rs.getString("city"));
                        billPanel.add(addressSupplierLabel, gbc);

                        gbc.gridy++;
                        JLabel contactSupplierLabel = new JLabel("Contact No - " + rs.getString("contact_no"));
                        billPanel.add(contactSupplierLabel, gbc);

                        gbc.gridy++;
                        JLabel gstSupplierLabel = new JLabel("GST No - " + rs.getString("gst_no"));
                        billPanel.add(gstSupplierLabel, gbc);

                        gbc.gridy++;

                        // Retrieve summary values BEFORE the do loop
                        float cgst = rs.getFloat("cgst");
                        float sgst = rs.getFloat("sgst");
                        float totalAmount = rs.getFloat("total_amount");

                        // Prepare table data
                        String[] columnNames = { "Product ID", "Product Name", "QTY", "Rate", "Amount" };
                        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

                        // Add rows to the table
                        do {
                            Object[] rowData = {
                                    rs.getInt("Product_id"),
                                    rs.getString("Product_name"),
                                    rs.getInt("quantity"),
                                    rs.getFloat("rate"),
                                    rs.getFloat("amount")
                            };
                            tableModel.addRow(rowData);
                        } while (rs.next());

                        // Display table
                        JTable itemTable = new JTable(tableModel);
                        JScrollPane tableScrollPane = new JScrollPane(itemTable);
                        gbc.gridy++;
                        gbc.gridwidth = GridBagConstraints.REMAINDER;
                        billPanel.add(tableScrollPane, gbc);

                        JPanel drawingPanel = new JPanel() {
                            @Override
                            protected void paintComponent(Graphics g) {
                                super.paintComponent(g);
                                g.drawLine(10, 10, getWidth() - 10, 10);
                                g.drawLine(10, getHeight() - 10, getWidth() - 10, getHeight() - 10);
                                g.drawLine(10, 10, 10, getHeight() - 10);
                                g.drawLine(getWidth() - 10, 10, getWidth() - 10, getHeight() - 10);
                            }
                        };
                        gbc.gridy++;
                        billPanel.add(drawingPanel, gbc);

                        // Display summary
                        JPanel summaryPanel = new JPanel(new GridLayout(4, 2));
                        summaryPanel.add(new JLabel("CGST: " + cgst));
                        summaryPanel.add(new JLabel("SGST: " + sgst));
                        float grandTotal = totalAmount + cgst + sgst;
                        summaryPanel.add(new JLabel("Total: " + totalAmount));
                        summaryPanel.add(new JLabel("Grand Total: " + grandTotal));
                        gbc.gridy++;
                        billPanel.add(summaryPanel, gbc);

                        gbc.gridy++;
                        billPanel.add(new JLabel("Supplier Signature: _______________"), gbc);

                        gbc.gridy++;
                        billPanel.add(new JLabel("Shree Arya Enterprises Signature: _______________"), gbc);

                        billPanel.revalidate();
                        billPanel.repaint();
                    } else {
                        JOptionPane.showMessageDialog(this, "Bill not found.");
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid bill number.");
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        }
    }
}