import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.sql.*;
import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.border.Border; // Add this line
import javax.swing.border.EmptyBorder;

import java.awt.Color;

class CategoryForm extends JFrame implements ActionListener, FocusListener {
    JPanel p1, p2;
    int id;
    String cnm;
    JLabel l1, l2;
    JTextField t1, t2;
    JButton b1, b2, b3, b4, b5; // Added save button b5
    ResultSet rs;
    Connection con;
    PreparedStatement psi;// insert query
    PreparedStatement psm;// modify row;
    PreparedStatement psd;// deletetion
    PreparedStatement psc;// searhc category
    PreparedStatement psdisplay;

    CategoryForm(JFrame f, Connection con) {
        super("Category Form");
        this.con = con;
        l1 = new JLabel("Category ID:");
        l2 = new JLabel("Category name:");
        t1 = new JTextField(10);
        t2 = new JTextField(20);
        t1.addFocusListener(this);
        t2.addFocusListener(this);
        p1 = new JPanel();
        p1.setLayout(new GridLayout(3, 2, 5, 5));
        p1.add(l1);
        p1.add(t1);
        p1.add(l2);
        p1.add(t2);
        p1.setBackground(Color.LIGHT_GRAY);
        add(p1, BorderLayout.CENTER);
        b1 = new JButton("ADD");
        b2 = new JButton("MOD");
        b3 = new JButton("DEL");
        b4 = new JButton("Back");
        b5 = new JButton("Save"); // Initialize Save button
        b1.addActionListener(this);
        b2.addActionListener(this);
        b3.addActionListener(this);
        b4.addActionListener(this);
        b5.addActionListener(this); // Add action listener for Save button
        p2 = new JPanel();
        p2.add(b1);
        p2.add(b2);
        p2.add(b3);
        p2.add(b5); // Add Save button to the panel
        p2.add(b4);
        p2.setBackground(Color.DARK_GRAY);
        add(p2, BorderLayout.SOUTH);
        getContentPane().setBackground(Color.GRAY);
        try {
            psi = con.prepareStatement("INSERT INTO category VALUES (?,?)");
            psm = con.prepareStatement("UPDATE category SET cnm=? WHERE cid=?");
            psd = con.prepareStatement("DELETE FROM category WHERE cid=?");
            psc = con.prepareStatement("SELECT * FROM category WHERE cid=?");
            psdisplay = con.prepareStatement("SELECT * FROM category");
        } catch (Exception e) {
            System.out.println("Error DB" + e);
        }

        setSize(300, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setVisible(true);
    }

    void update(int a, String b) {
        id = a;
        cnm = b;
    }

    void addRecord() {
        try {
            psi.setInt(1, id);
            psi.setString(2, cnm);
            psi.executeUpdate();
            JOptionPane.showMessageDialog(this, "Record saved successfully", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Row inserted");
        } catch (SQLException e) {
            if (e.getSQLState().equals("23505")) { // Assuming 23505 is the SQLState for primary key violation
                JOptionPane.showMessageDialog(this, "Category ID already exists. Use 'Save' to update.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error saving record: " + e.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
                System.out.println("Add error" + e);
            }
        }
    }

    void modRecord() {
        try {
            psm.setString(1, cnm);
            psm.setInt(2, id);
            int rowsUpdated = psm.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Record updated successfully", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                System.out.println("Row Modified");
            } else {
                JOptionPane.showMessageDialog(this, "Record with ID " + id + " not found.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e7) {
            JOptionPane.showMessageDialog(this, "Error updating record: " + e7.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
            System.out.println("Modify error" + e7);
        }
    }

    void del() {
        try {
            psd.setInt(1, id);
            int rowsDeleted = psd.executeUpdate();
            if (rowsDeleted > 0) {
                JOptionPane.showMessageDialog(this, "Record deleted successfully", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                t1.setText("");
                t2.setText("");
                b1.setEnabled(false);
                b2.setEnabled(false);
                b3.setEnabled(false);
                b5.setEnabled(false);
                t1.requestFocus();
            } else {
                JOptionPane.showMessageDialog(this, "Record with ID " + id + " not found.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
            System.out.println("Row deleted");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting record: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
            System.out.println("Delete error" + e);
        }
    }

    boolean csearch(int i) {
        boolean result = false;
        try {
            psc.setInt(1, i);
            rs = psc.executeQuery();
            result = rs.next();
        } catch (Exception e) {
            System.out.println("Search error");
        } finally {
            try {
                if (rs != null)
                    rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return result;
    }

    public void actionPerformed(ActionEvent e) {
        JButton b = (JButton) e.getSource();
        if (b == b4)
            setVisible(false);
        else if (b == b1) {
            update();
            add();
        } else if (b == b2) {
            update();
            mod();
        } else if (b == b3) {
            update();
            del();
        } else if (b == b5) { // Save button action
            update();
            if (csearch(id)) {
                modRecord(); // If ID exists, update
            } else {
                addRecord(); // If ID doesn't exist, add
            }
            t1.requestFocus();
        }
    }

    public void focusGained(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1)
            b1.setEnabled(false);
        t2.setEditable(true);
    }

    public void focusLost(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1)// if focus Lost from id
        {
            String idText = t1.getText().trim(); // Get text and remove leading/trailing whitespace
            if (!idText.isEmpty()) {
                try {
                    id = Integer.parseInt(idText);
                } catch (NumberFormatException e1) {
                    JOptionPane.showMessageDialog(this, "Invalid Category ID. Please enter a valid number.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                    System.out.println("Error 1" + e1);
                    e1.printStackTrace();
                    t1.requestFocus();
                    return;
                }
                boolean result = csearch(id);
                if (!result)// record not found
                {
                    b1.setEnabled(true);
                    b2.setEnabled(false);
                    b3.setEnabled(false);
                    b5.setEnabled(true); // Enable Save for new record
                    t2.setText("");
                    t2.setEditable(true);
                } else {
                    try {
                        psc.setInt(1, id);
                        rs = psc.executeQuery();
                        rs.next();
                        cnm = rs.getString("cnm"); // Use column name to avoid index issues
                        t1.setText("" + id);
                        t2.setText(cnm);
                        t2.setEditable(true);
                        b1.setEnabled(false);
                        b2.setEnabled(true);
                        b3.setEnabled(true);
                        b5.setEnabled(true); // Enable Save for updating existing record
                    } catch (SQLException e7) {
                        JOptionPane.showMessageDialog(this, "Error retrieving category details: " + e7.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                        e7.printStackTrace();
                    }
                }
            } else {
                // Handle the case where the ID field is left empty
                b1.setEnabled(false);
                b2.setEnabled(false);
                b3.setEnabled(false);
                b5.setEnabled(false);
                t2.setText("");
            }
        } else if (t == t2) {
            if (!t1.getText().trim().isEmpty()) {
                try {
                    Integer.parseInt(t1.getText().trim());
                    b5.setEnabled(true);
                } catch (NumberFormatException ex) {
                    b5.setEnabled(false);
                }
            } else {
                b5.setEnabled(false);
            }
        }

    }

    void update() {
        try {
            id = Integer.parseInt(t1.getText());
            cnm = t2.getText();
        } catch (Exception e) {
        }
    }

    void add() {
        try {
            psi.setInt(1, id);
            psi.setString(2, cnm);
            psi.executeUpdate();
            JOptionPane.showMessageDialog(this, "Record saved successfully", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Row inserted");
        } catch (SQLException e) {
            if (e.getSQLState().equals("23505")) {
                JOptionPane.showMessageDialog(this, "Category ID already exists. Use 'Save' to update.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                System.out.println("Add error" + e);
            }
        } catch (Exception e) {
            System.out.println("Add error" + e);
        }
    }

    void mod() {
        try {
            psm.setString(1, cnm);
            psm.setInt(2, id);
            int rowsUpdated = psm.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Record updated successfully", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                System.out.println("Row Modified");
            } else {
                JOptionPane.showMessageDialog(this, "Record with ID " + id + " not found.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e7) {
            System.out.println("Modify error" + e7);
        }
    }
}

class CategoryDisplay extends JFrame implements ActionListener {
    ResultSet rs;
    JTable jt;
    DefaultTableModel dtm;
    JScrollPane jsp;
    String[] chead = { "Category ID", "Category Name" };
    JButton b1, b2;
    Connection con;
    PreparedStatement psdisplay;

    CategoryDisplay(JFrame f, Connection con) {
        super("Category Reports");
        this.con = con;
        dtm = new DefaultTableModel(chead, 0); // Initialize with column headers and 0 rows
        jt = new JTable(dtm);
        jt.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); // Make table columns resizeable
        jsp = new JScrollPane(jt);
        jsp.setBounds(10, 10, 580, 240); // Adjusted bounds to fit within the frame

        JPanel p1 = new JPanel();
        p1.setLayout(null);
        p1.add(jsp);
        add(p1, BorderLayout.CENTER);

        b1 = new JButton("Print");
        b2 = new JButton("Back");
        b1.addActionListener(this);
        b2.addActionListener(this);
        JPanel p2 = new JPanel();
        p2.add(b1);
        p2.add(b2);
        p2.setBackground(Color.DARK_GRAY);
        add(p2, BorderLayout.SOUTH);

        try {
            psdisplay = con.prepareStatement("SELECT * FROM category");
            rs = psdisplay.executeQuery();
            while (rs.next()) {
                dtm.addRow(new String[] { "" + rs.getInt("cid"), rs.getString("cnm") });
            }
        } catch (SQLException e1) {
            e1.printStackTrace();
            // If there's an error or no data, the table will remain empty with headers
        } finally {
            try {
                if (rs != null)
                    rs.close();
                if (psdisplay != null)
                    psdisplay.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                setVisible(false);
            }
        });
        setSize(600, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        JButton b = (JButton) e.getSource();
        if (b == b1) {
            try {
                jt.print();
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        } else {
            setVisible(false);
        }
    }
}
// Product

class ProductForm extends JFrame implements ActionListener, FocusListener {
    int no, id, quant, batchno;
    java.sql.Date sqlDate;
    Float mrp, cgst, sgst;
    String nm, cnm, action;
    Date date;
    JLabel l1, l2, l3, l4, l5, l6, l7, l8, l9, l10;
    JTextField t1, t2, t3, t4, t5, t6, t7, t8, t9, t10;
    JButton b1, b2, b3, b4, b5; // Added Save button b5
    ResultSet rs;
    JPanel p1, p2;
    Connection con;
    PreparedStatement psi; // insert query
    PreparedStatement psm; // modify row;
    PreparedStatement psd; // deletion
    PreparedStatement psp; // search product
    PreparedStatement psc; // search category
    PreparedStatement psdisplay;

    ProductForm(JFrame f, Connection con) {
        super("Product Form");
        this.con = con;
        l1 = new JLabel("Product ID:");
        l2 = new JLabel("Product Name:");
        l3 = new JLabel("Batch No:");
        l4 = new JLabel("Category ID:");
        l5 = new JLabel("Category Name:");
        l6 = new JLabel("Expiry Date:");
        l7 = new JLabel("Quantity:");
        l8 = new JLabel("CGST:");
        l9 = new JLabel("SGST:");
        l10 = new JLabel("MRP:");
        t1 = new JTextField(10);
        t2 = new JTextField(20);
        t3 = new JTextField(10);
        t4 = new JTextField(20);
        t5 = new JTextField(10);
        t6 = new JTextField(20);
        t7 = new JTextField(10);
        t8 = new JTextField(20);
        t9 = new JTextField(10);
        t10 = new JTextField(20);
        t5.setEditable(false); // Category Name should not be editable directly
        t1.addFocusListener(this);
        t4.addFocusListener(this); // Added focus listener for Category ID
        p1 = new JPanel();
        p1.setLayout(new GridLayout(11, 2, 5, 5));
        p1.add(l1);
        p1.add(t1);
        p1.add(l2);
        p1.add(t2);
        p1.add(l3);
        p1.add(t3);
        p1.add(l4);
        p1.add(t4);
        p1.add(l5);
        p1.add(t5);
        p1.add(l6);
        p1.add(t6);
        p1.add(l7);
        p1.add(t7);
        p1.add(l8);
        p1.add(t8);
        p1.add(l9);
        p1.add(t9);
        p1.add(l10);
        p1.add(t10);
        p1.setBackground(Color.LIGHT_GRAY);
        add(p1, BorderLayout.CENTER);
        b1 = new JButton("ADD");
        b2 = new JButton("MOD");
        b3 = new JButton("DEL");
        b4 = new JButton("Back");
        b5 = new JButton("Save"); // Initialize Save button
        b1.addActionListener(this);
        b2.addActionListener(this);
        b3.addActionListener(this);
        b4.addActionListener(this);
        b5.addActionListener(this); // Add action listener for Save button
        p2 = new JPanel();
        p2.add(b1);
        p2.add(b2);
        p2.add(b3);
        p2.add(b5); // Add Save button to the panel
        p2.add(b4);
        p2.setBackground(Color.DARK_GRAY);
        add(p2, BorderLayout.SOUTH);
        getContentPane().setBackground(Color.GRAY);
        try {
            psi = con.prepareStatement(
                    "insert into product (product_id, product_name, batch_no, cid, expiry_date, quantity, cgst, sgst, mrp) values(?,?,?,?,?,?,?,?,?)");
            psm = con.prepareStatement(
                    "update product set product_name=?,batch_no=?, cid=?,expiry_date=?, quantity=?,cgst=?,sgst=?, mrp=? where product_id=?");
            psd = con.prepareStatement("delete from product where product_id=?");
            psp = con.prepareStatement("select * from product where product_id=?");
            psc = con.prepareStatement("select * from category where cid=?");
            psdisplay = con.prepareStatement(
                    "select a.product_id, a.product_name,a.batch_no, a.cid, b.cnm,a.expiry_date, a.quantity,a.cgst,a.sgst, a.mrp from product a, category b where a.cid=b.cid");
        } catch (Exception e) {
            System.out.println("Error DB" + e);
        }
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setVisible(true);
    }

    public void updateValues() {
        try {
            this.no = Integer.parseInt(t1.getText());
            this.nm = t2.getText();
            this.batchno = Integer.parseInt(t3.getText());
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            date = sdf.parse(t6.getText());
            this.sqlDate = new java.sql.Date(date.getTime());
            this.quant = Integer.parseInt(t7.getText());
            this.cgst = Float.parseFloat(t8.getText());
            this.sgst = Float.parseFloat(t9.getText());
            this.mrp = Float.parseFloat(t10.getText());
            this.id = Integer.parseInt(t4.getText()); // Get Category ID
        } catch (Exception e) {
            System.out.println("Error in updateValues(): " + e);
            this.no = 0;
            this.batchno = 0;
            this.quant = 0;
            this.cgst = 0.0f;
            this.sgst = 0.0f;
            this.mrp = 0.0f;
            this.sqlDate = null;
            this.id = 0; // Initialize Category ID in case of error
        }
    }

    void addRecord() {
        try {
            psi.setInt(1, no);
            psi.setString(2, nm);
            psi.setInt(3, batchno);
            psi.setInt(4, id);
            psi.setDate(5, sqlDate);
            psi.setInt(6, quant);
            psi.setFloat(7, cgst);
            psi.setFloat(8, sgst);
            psi.setFloat(9, mrp);
            psi.executeUpdate();
            JOptionPane.showMessageDialog(this, "Record saved successfully", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Row inserted");
        } catch (SQLException e) {
            if (e.getSQLState().equals("23505")) { // Assuming 23505 is the SQLState for primary key violation
                JOptionPane.showMessageDialog(this, "Product ID already exists. Use 'Save' to update.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error saving record: " + e.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
                System.out.println("Add error" + e);
            }
        }
    }

    void modRecord() {
        try {
            psm.setString(1, nm);
            psm.setInt(2, batchno);
            psm.setInt(3, id);
            psm.setDate(4, sqlDate);
            psm.setInt(5, quant);
            psm.setFloat(6, cgst);
            psm.setFloat(7, sgst);
            psm.setFloat(8, mrp);
            psm.setInt(9, no);
            int rowsUpdated = psm.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Record updated successfully", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                System.out.println("Row Modified");
            } else {
                JOptionPane.showMessageDialog(this, "Record with ID " + no + " not found.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e7) {
            JOptionPane.showMessageDialog(this, "Error updating record: " + e7.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
            System.out.println("Modify error" + e7);
        }
    }

    void delRecord() {
        try {
            psd.setInt(1, no);
            int rowsDeleted = psd.executeUpdate();
            if (rowsDeleted > 0) {
                JOptionPane.showMessageDialog(this, "Record deleted successfully", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                enableDisableButtons(true, false, false, false);
                t1.requestFocus();
            } else {
                JOptionPane.showMessageDialog(this, "Record with ID " + no + " not found.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
            System.out.println("Row deleted");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting record: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
            System.out.println("Delete error" + e);
        }
    }

    boolean psearchRecord(int n) {
        boolean result = false;
        try {
            psp.setInt(1, n);
            rs = psp.executeQuery();
            result = rs.next();
        } catch (Exception e) {
            System.out.println("Error search");
        } finally {
            try {
                if (rs != null)
                    rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return result;
    }

    boolean csearchRecord(int n) {
        boolean result = false;
        try {
            psc.setInt(1, n);
            rs = psc.executeQuery();
            result = rs.next();
            if (result) {
                t5.setText(rs.getString("cnm")); // Fill Category Name
            } else {
                t5.setText("");
            }
        } catch (Exception e) {
            System.out.println("Error csearch");
        } finally {
            try {
                if (rs != null)
                    rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return result;
    }

    public void actionPerformed(ActionEvent e) {
        JButton b = (JButton) e.getSource();
        if (b == b4) {
            setVisible(false);
        } else if (b == b1) {
            updateValues();
            addRecord();
        } else if (b == b2) {
            updateValues();
            modRecord();
        } else if (b == b3) {
            delRecord();
        } else if (b == b5) { // Save button action
            updateValues();
            if (psearchRecord(no)) {
                modRecord(); // If ID exists, update
            } else {
                addRecord(); // If ID doesn't exist, add
            }
            t1.requestFocus();
        }
    }

    public void focusGained(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1) {
            enableDisableButtons(true, false, false, false);
            clearFieldsExceptID();
        } else if (t == t4) {
            t5.setText(""); // Clear category name when focusing on category ID
        }
    }

    public void focusLost(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1) {
            String productIdText = t1.getText().trim();
            if (productIdText.isEmpty()) {
                enableDisableButtons(true, false, false, false);
                clearFields();
                return;
            }

            try {
                no = Integer.parseInt(productIdText);
                if (psearchRecord(no)) {
                    try (ResultSet prs = psp.executeQuery()) { // Use try-with-resources
                        if (prs.next()) {
                            t2.setText(prs.getString("product_name"));
                            t3.setText(String.valueOf(prs.getInt("batch_no")));
                            int catId = prs.getInt("cid");
                            t4.setText(String.valueOf(catId));
                            csearchRecord(catId); // Search and fill category name
                            t6.setText(String.valueOf(prs.getDate("expiry_date")));
                            t7.setText(String.valueOf(prs.getInt("quantity")));
                            t8.setText(String.valueOf(prs.getFloat("cgst")));
                            t9.setText(String.valueOf(prs.getFloat("sgst")));
                            t10.setText(String.valueOf(prs.getFloat("mrp")));
                            enableDisableButtons(false, true, true, true); // Enable MOD, DEL, Save
                        } else {
                            JOptionPane.showMessageDialog(this, "Product with ID " + no + " not found.", "Info",
                                    JOptionPane.INFORMATION_MESSAGE);
                            clearFieldsExceptID();
                            enableDisableButtons(true, false, false, true); // Enable ADD and Save
                        }
                    } catch (SQLException ex) {
                        System.err.println("Error retrieving product details: " + ex.getMessage());
                        JOptionPane.showMessageDialog(this, "Error retrieving product details.", "Error",
                                JOptionPane.ERROR_MESSAGE);
                        clearFieldsExceptID();
                        enableDisableButtons(true, false, false, false);
                    }
                } else {
                    enableDisableButtons(true, false, false, true); // Enable ADD and Save for new
                    clearFieldsExceptID();
                }
            } catch (NumberFormatException e1) {
                JOptionPane.showMessageDialog(this, "Invalid Product ID. Please enter a number.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                t1.requestFocus();
                clearFieldsExceptID();
                enableDisableButtons(true, false, false, false);
            }
        } else if (t == t4) {
            try {
                String categoryIdText = t4.getText().trim();
                if (!categoryIdText.isEmpty()) {
                    id = Integer.parseInt(categoryIdText);
                    csearchRecord(id); // Search and fill category name
                } else {
                    t5.setText("");
                }
            } catch (NumberFormatException e4) {
                JOptionPane.showMessageDialog(this, "Invalid Category ID. Please enter a number.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                t4.requestFocus();
                t5.setText("");
            }
        }
    }

    void clearFields() {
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
    }

    void clearFieldsExceptID() {
        t2.setText("");
        t3.setText("");
        t4.setText("");
        t5.setText("");
        t6.setText("");
        t7.setText("");
        t8.setText("");
        t9.setText("");
        t10.setText("");
    }

    void enableDisableButtons(boolean add, boolean mod, boolean del, boolean save) {
        b1.setEnabled(add);
        b2.setEnabled(mod);
        b3.setEnabled(del);
        b5.setEnabled(save);
    }
}

class ProductDisplay extends JFrame implements ActionListener {
    ResultSet rs;
    JTable jt;
    DefaultTableModel dtm;
    JScrollPane jsp;
    String[] chead = { "Product ID", "Product Name", "Batch No", "Category ID", "Category Name", "Expiry Date",
            "Quantity", "CGST", "SGST", "MRP" };
    JButton b1, b2;
    Connection con;
    PreparedStatement psdisplay;

    ProductDisplay(JFrame f, Connection con) {
        super("Product Reports");
        this.con = con;
        dtm = new DefaultTableModel(chead, 0); // Initialize with column headers and 0 rows
        jt = new JTable(dtm);
        jsp = new JScrollPane(jt);

        JPanel p1 = new JPanel(new BorderLayout());
        p1.add(jsp, BorderLayout.CENTER);
        add(p1, BorderLayout.CENTER);

        b1 = new JButton("Print");
        b2 = new JButton("Back");
        b1.addActionListener(this);
        b2.addActionListener(this);
        JPanel p2 = new JPanel();
        p2.add(b1);
        p2.add(b2);
        p2.setBackground(Color.DARK_GRAY);
        add(p2, BorderLayout.SOUTH);

        try {
            psdisplay = con.prepareStatement(
                    "select a.product_id, a.product_name, a.batch_no, a.cid, b.cnm, a.expiry_date, a.quantity, a.cgst, a.sgst, a.mrp from product a, category b where a.cid=b.cid");
            rs = psdisplay.executeQuery();
            while (rs.next()) {
                dtm.addRow(new String[] { "" + rs.getInt("product_id"), rs.getString("product_name"),
                        "" + rs.getInt("batch_no"), "" + rs.getInt("cid"), rs.getString("cnm"),
                        rs.getString("expiry_date"), "" + rs.getInt("quantity"), "" + rs.getFloat("cgst"),
                        "" + rs.getFloat("sgst"), "" + rs.getFloat("mrp") });
            }
        } catch (SQLException e1) {
            e1.printStackTrace();
            // If there's an error or no data, the table will remain empty with headers
        } finally {
            try {
                if (rs != null)
                    rs.close();
                if (psdisplay != null)
                    psdisplay.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                setVisible(false);
            }
        });
        setSize(600, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        JButton b = (JButton) e.getSource();
        if (b == b1) {
            try {
                jt.print();
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        } else {
            setVisible(false);
        }
    }
}

// Customer
class CustomerForm extends JFrame implements ActionListener, FocusListener {
    JPanel p1, p2;
    int id;
    String name, contact_no, city, address, gst_no;
    JLabel l1, l2, l3, l4, l5, l6;
    JTextField t1, t2, t3, t4, t5, t6;
    JButton b1, b2, b3, b4, b5; // Added Save button b5
    Connection con;
    PreparedStatement psi; // insert query
    PreparedStatement psm; // modify row
    PreparedStatement psd; // deletion
    PreparedStatement psc; // search customer
    PreparedStatement psdisplay;
    ResultSet rs;

    CustomerForm(JFrame f, Connection con) {
        super("Customer Form");
        this.con = con;
        l1 = new JLabel("Customer ID:");
        l2 = new JLabel("Name:");
        l3 = new JLabel("Contact No:");
        l4 = new JLabel("City:");
        l5 = new JLabel("Address:");
        l6 = new JLabel("GST No:");

        t1 = new JTextField(10);
        t2 = new JTextField(20);
        t3 = new JTextField(15);
        t4 = new JTextField(15);
        t5 = new JTextField(30);
        t6 = new JTextField(15);

        t1.addFocusListener(this);
        p1 = new JPanel();
        p1.setLayout(new GridLayout(7, 2, 5, 5));
        p1.add(l1);
        p1.add(t1);
        p1.add(l2);
        p1.add(t2);
        p1.add(l3);
        p1.add(t3);
        p1.add(l4);
        p1.add(t4);
        p1.add(l5);
        p1.add(t5);
        p1.add(l6);
        p1.add(t6);
        p1.setBackground(Color.LIGHT_GRAY);
        add(p1, BorderLayout.CENTER);
        b1 = new JButton("ADD");
        b2 = new JButton("MOD");
        b3 = new JButton("DEL");
        b4 = new JButton("Back");
        b5 = new JButton("Save"); // Initialize Save button
        b1.addActionListener(this);
        b2.addActionListener(this);
        b3.addActionListener(this);
        b4.addActionListener(this);
        b5.addActionListener(this); // Add action listener for Save button
        p2 = new JPanel();
        p2.add(b1);
        p2.add(b2);
        p2.add(b3);
        p2.add(b5); // Add Save button to the panel
        p2.add(b4);
        p2.setBackground(Color.DARK_GRAY);
        add(p2, BorderLayout.SOUTH);
        getContentPane().setBackground(Color.GRAY);
        try {
            psi = con.prepareStatement("INSERT INTO customer VALUES (?, ?, ?, ?, ?, ?)");
            psm = con.prepareStatement(
                    "UPDATE customer SET name=?, contact_no=?, city=?, address=?, gst_no=? WHERE id=?");
            psd = con.prepareStatement("DELETE FROM customer WHERE id=?");
            psc = con.prepareStatement("SELECT * FROM customer WHERE id=?");
            psdisplay = con.prepareStatement("SELECT * FROM customer");
        } catch (Exception e) {
            System.out.println("Error DB");
        }
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setVisible(true);
    }

    void updateValues() {
        try {
            id = Integer.parseInt(t1.getText());
            name = t2.getText();
            contact_no = t3.getText();
            city = t4.getText();
            address = t5.getText();
            gst_no = t6.getText();
        } catch (Exception e8) {
            System.out.println("Error in updateValues(): " + e8);
            // Handle potential parsing errors if needed
        }
    }

    void addRecord() {
        try {
            psi.setInt(1, id);
            psi.setString(2, name);
            psi.setString(3, contact_no);
            psi.setString(4, city);
            psi.setString(5, address);
            psi.setString(6, gst_no);
            psi.executeUpdate();
            JOptionPane.showMessageDialog(this, "Record saved successfully", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Row inserted");
        } catch (SQLException e) {
            if (e.getSQLState().equals("23505")) { // Assuming 23505 is the SQLState for primary key violation
                JOptionPane.showMessageDialog(this, "Customer ID already exists. Use 'Save' to update.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error saving record: " + e.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
                System.out.println("Add error");
            }
        }
    }

    void modRecord() {
        try {
            psm.setString(1, name);
            psm.setString(2, contact_no);
            psm.setString(3, city);
            psm.setString(4, address);
            psm.setString(5, gst_no);
            psm.setInt(6, id);
            int rowsUpdated = psm.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Record updated successfully", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                System.out.println("Row Modified");
            } else {
                JOptionPane.showMessageDialog(this, "Record with ID " + id + " not found.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating record: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
            System.out.println("Modify error");
        }
    }

    void delRecord() {
        try {
            psd.setInt(1, id);
            int rowsDeleted = psd.executeUpdate();
            if (rowsDeleted > 0) {
                JOptionPane.showMessageDialog(this, "Record deleted successfully", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                enableDisableButtons(true, false, false, false);
                t1.requestFocus();
            } else {
                JOptionPane.showMessageDialog(this, "Record with ID " + id + " not found.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
            System.out.println("Row deleted");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting record: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
            System.out.println("Delete error");
        }
    }

    boolean csearchRecord(int i) {
        boolean result = false;
        try {
            psc.setInt(1, i);
            rs = psc.executeQuery();
            result = rs.next();
        } catch (Exception e) {
            System.out.println("Search error");
        } finally {
            try {
                if (rs != null)
                    rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return result;
    }

    public void actionPerformed(ActionEvent e) {
        JButton b = (JButton) e.getSource();
        if (b == b4) {
            setVisible(false);
        } else if (b == b1) {
            updateValues();
            addRecord();
        } else if (b == b2) {
            updateValues();
            modRecord();
        } else if (b == b3) {
            delRecord();
        } else if (b == b5) { // Save button action
            updateValues();
            if (csearchRecord(id)) {
                modRecord(); // If ID exists, update
            } else {
                addRecord(); // If ID doesn't exist, add
            }
            t1.requestFocus();
        }
    }

    public void focusGained(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1) {
            enableDisableButtons(true, false, false, false);
            clearFieldsExceptID();
        }
        t2.setEditable(true);
    }

    public void focusLost(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1) {
            try {
                id = Integer.parseInt(t1.getText());
                if (csearchRecord(id)) {
                    try {
                        psc.setInt(1, id);
                        rs = psc.executeQuery();
                        rs.next();
                        t2.setText(rs.getString("name"));
                        t3.setText(rs.getString("contact_no"));
                        t4.setText(rs.getString("city"));
                        t5.setText(rs.getString("address"));
                        t6.setText(rs.getString("gst_no"));
                        enableDisableButtons(false, true, true, true); // Enable MOD, DEL, Save
                    } catch (SQLException ex) {
                        System.out.println("Error retrieving customer details: " + ex);
                        clearFieldsExceptID();
                        enableDisableButtons(true, false, false, false);
                    }
                } else if (!t1.getText().isEmpty()) {
                    enableDisableButtons(true, false, false, true); // Enable ADD and Save for new
                    clearFieldsExceptID();
                } else {
                    enableDisableButtons(true, false, false, false);
                    clearFields();
                }
            } catch (NumberFormatException e1) {
                if (!t1.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Invalid Customer ID. Please enter a number.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                    t1.requestFocus();
                } else {
                    enableDisableButtons(true, false, false, false);
                    clearFields();
                }
            }
        }
    }

    void clearFields() {
        t1.setText("");
        t2.setText("");
        t3.setText("");
        t4.setText("");
        t5.setText("");
        t6.setText("");
    }

    void clearFieldsExceptID() {
        t2.setText("");
        t3.setText("");
        t4.setText("");
        t5.setText("");
        t6.setText("");
    }

    void enableDisableButtons(boolean add, boolean mod, boolean del, boolean save) {
        b1.setEnabled(add);
        b2.setEnabled(mod);
        b3.setEnabled(del);
        b5.setEnabled(save);
    }
}

class CustomerDisplay extends JFrame implements ActionListener {
    ResultSet rs;
    JTable jt;
    DefaultTableModel dtm;
    JScrollPane jsp;
    String[] chead = { "Customer ID", "Name", "Contact No", "City", "Address", "GST No" };
    JButton b1, b2;
    Connection con;
    PreparedStatement psdisplay;

    CustomerDisplay(JFrame f, Connection con) {
        super("Customer Reports");
        this.con = con;
        dtm = new DefaultTableModel(chead, 0); // Initialize with column headers and 0 rows
        jt = new JTable(dtm);
        jsp = new JScrollPane(jt);

        JPanel p1 = new JPanel(new BorderLayout());
        p1.add(jsp, BorderLayout.CENTER);
        add(p1, BorderLayout.CENTER);

        b1 = new JButton("Print");
        b2 = new JButton("Back");
        b1.addActionListener(this);
        b2.addActionListener(this);
        JPanel p2 = new JPanel();
        p2.add(b1);
        p2.add(b2);
        p2.setBackground(Color.DARK_GRAY);
        add(p2, BorderLayout.SOUTH);

        try {
            psdisplay = con.prepareStatement("SELECT * FROM customer");
            rs = psdisplay.executeQuery();
            while (rs.next()) {
                dtm.addRow(new String[] { "" + rs.getInt("id"), rs.getString("name"),
                        rs.getString("contact_no"), rs.getString("city"), rs.getString("address"),
                        rs.getString("gst_no") });
            }
        } catch (SQLException e1) {
            e1.printStackTrace();
            // If there's an error or no data, the table will remain empty with headers
        } finally {
            try {
                if (rs != null)
                    rs.close();
                if (psdisplay != null)
                    psdisplay.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                setVisible(false);
            }
        });
        setSize(600, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        JButton b = (JButton) e.getSource();
        if (b == b1) {
            try {
                jt.print();
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        } else {
            setVisible(false);
        }
    }
}
// supplier

class SupplierForm extends JFrame implements ActionListener, FocusListener {
    JPanel p1, p2;
    int no;
    String name, contactNo, city, address, gstNo, action;
    JLabel l1, l2, l3, l4, l5, l6;
    JTextField t1, t2, t3, t4, t5, t6;
    JButton b1, b2, b3, b4, b5; // Added Save button b5
    ResultSet rs;
    Connection con;
    PreparedStatement psi; // insert query
    PreparedStatement psm; // modify row;
    PreparedStatement psd; // deletion
    PreparedStatement psc; // search Supplier
    PreparedStatement psdisplay;

    SupplierForm(JFrame f, Connection con) {
        super("Supplier Form");
        this.con = con;
        l1 = new JLabel("Supplier ID:");
        l2 = new JLabel("Supplier Name:");
        l3 = new JLabel("Contact No:");
        l4 = new JLabel("City:");
        l5 = new JLabel("Address:");
        l6 = new JLabel("GST No:");
        t1 = new JTextField(10);
        t2 = new JTextField(20);
        t3 = new JTextField(20);
        t4 = new JTextField(20);
        t5 = new JTextField(20);
        t6 = new JTextField(20);
        t1.addFocusListener(this);
        p1 = new JPanel();
        p1.setLayout(new GridLayout(7, 2, 5, 5));
        p1.add(l1);
        p1.add(t1);
        p1.add(l2);
        p1.add(t2);
        p1.add(l3);
        p1.add(t3);
        p1.add(l4);
        p1.add(t4);
        p1.add(l5);
        p1.add(t5);
        p1.add(l6);
        p1.add(t6);
        p1.setBackground(Color.LIGHT_GRAY);
        add(p1, BorderLayout.CENTER);
        b1 = new JButton("ADD");
        b2 = new JButton("MOD");
        b3 = new JButton("DEL");
        b4 = new JButton("Back");
        b5 = new JButton("Save"); // Initialize Save button
        b1.addActionListener(this);
        b2.addActionListener(this);
        b3.addActionListener(this);
        b4.addActionListener(this);
        b5.addActionListener(this); // Add action listener for Save button
        p2 = new JPanel();
        p2.add(b1);
        p2.add(b2);
        p2.add(b3);
        p2.add(b5); // Add Save button to the panel
        p2.add(b4);
        p2.setBackground(Color.DARK_GRAY);
        add(p2, BorderLayout.SOUTH);
        getContentPane().setBackground(Color.GRAY);
        try {
            this.con = DriverManager.getConnection("jdbc:mysql://localhost:3306/stockmanagement", "root", "YOUR_PASSWORD");
            psi = con.prepareStatement(
                    "insert into supplier (supplier_id, supplier_name, contact_no, city, address, gst_no) values(?,?,?,?,?,?)");
            psm = con.prepareStatement(
                    "update Supplier set supplier_name=?, contact_no=?, city=?, address=?, gst_no=? where supplier_id=?");
            psd = con.prepareStatement("delete from Supplier where supplier_id=?");
            psc = con.prepareStatement("select * from Supplier where supplier_id=?");
            psdisplay = con.prepareStatement(
                    "select supplier_id, supplier_name, contact_no, city, address, gst_no from Supplier");
        } catch (Exception e) {
            e.printStackTrace();
        }
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setVisible(true);
    }

    void updateValues() {
        try {
            no = Integer.parseInt(t1.getText());
            name = t2.getText();
            contactNo = t3.getText();
            city = t4.getText();
            address = t5.getText();
            gstNo = t6.getText();
        } catch (Exception e8) {
            System.out.println("Error in updateValues(): " + e8);
            // Handle potential parsing errors if needed
        }
    }

    void addRecord() {
        try {
            psi.setInt(1, no);
            psi.setString(2, name);
            psi.setString(3, contactNo);
            psi.setString(4, city);
            psi.setString(5, address);
            psi.setString(6, gstNo);
            psi.executeUpdate();
            JOptionPane.showMessageDialog(this, "Record saved successfully", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Row inserted");
        } catch (SQLException e) {
            if (e.getSQLState().equals("23505")) { // Assuming 23505 is the SQLState for primary key violation
                JOptionPane.showMessageDialog(this, "Supplier ID already exists. Use 'Save' to update.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error saving record: " + e.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    void modRecord() {
        try {
            psm.setString(1, name);
            psm.setString(2, contactNo);
            psm.setString(3, city);
            psm.setString(4, address);
            psm.setString(5, gstNo);
            psm.setInt(6, no);
            int rowsUpdated = psm.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Record updated successfully", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                System.out.println("Row Modified");
            } else {
                JOptionPane.showMessageDialog(this, "Record with ID " + no + " not found.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating record: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            System.out.println("Error mod");
        }
    }

    void delRecord() {
        try {
            psd.setInt(1, no);
            int rowsDeleted = psd.executeUpdate();
            if (rowsDeleted > 0) {
                JOptionPane.showMessageDialog(this, "Record deleted successfully", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                enableDisableButtons(true, false, false, false);
                t1.requestFocus();
            } else {
                JOptionPane.showMessageDialog(this, "Record with ID " + no + " not found.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
            System.out.println("Row deleted");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting record: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            System.out.println("Error del");
        }
    }

    boolean csearchRecord(int n) {
        boolean result = false;
        try {
            psc.setInt(1, n);
            rs = psc.executeQuery();
            result = rs.next();
        } catch (SQLException e) {
            System.out.println("Error csearch");
            e.printStackTrace();
        } finally {
            try {
                if (rs != null)
                    rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return result;
    }

    public void actionPerformed(ActionEvent e) {
        JButton b = (JButton) e.getSource();
        if (b == b4) {
            setVisible(false);
        } else if (b == b1) {
            updateValues();
            addRecord();
        } else if (b == b2) {
            updateValues();
            modRecord();
        } else if (b == b3) {
            delRecord();
        } else if (b == b5) { // Save button action
            updateValues();
            if (csearchRecord(no)) {
                modRecord(); // If ID exists, update
            } else {
                addRecord(); // If ID doesn't exist, add
            }
            t1.requestFocus();
        }
    }

    public void focusGained(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1) {
            enableDisableButtons(true, false, false, false);
            clearFieldsExceptID();
        }
        t2.setEditable(true);
    }

    public void focusLost(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1) {
            try {
                no = Integer.parseInt(t1.getText());
                if (csearchRecord(no)) {
                    try {
                        psc.setInt(1, no);
                        rs = psc.executeQuery();
                        rs.next();
                        t2.setText(rs.getString("supplier_name"));
                        t3.setText(rs.getString("contact_no"));
                        t4.setText(rs.getString("city"));
                        t5.setText(rs.getString("address"));
                        t6.setText(rs.getString("gst_no"));
                        enableDisableButtons(false, true, true, true); // Enable MOD, DEL, Save
                    } catch (SQLException ex) {
                        System.out.println("Error retrieving supplier details: " + ex);
                        ex.printStackTrace();
                        clearFieldsExceptID();
                        enableDisableButtons(true, false, false, false);
                    }
                } else if (!t1.getText().isEmpty()) {
                    enableDisableButtons(true, false, false, true); // Enable ADD and Save for new
                    clearFieldsExceptID();
                } else {
                    enableDisableButtons(true, false, false, false);
                    clearFields();
                }
            } catch (NumberFormatException e1) {
                if (!t1.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Invalid Supplier ID. Please enter a number.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                    t1.requestFocus();
                } else {
                    enableDisableButtons(true, false, false, false);
                    clearFields();
                }
            }
        }
    }

    void clearFields() {
        t1.setText("");
        t2.setText("");
        t3.setText("");
        t4.setText("");
        t5.setText("");
        t6.setText("");
    }

    void clearFieldsExceptID() {
        t2.setText("");
        t3.setText("");
        t4.setText("");
        t5.setText("");
        t6.setText("");
    }

    void enableDisableButtons(boolean add, boolean mod, boolean del, boolean save) {
        b1.setEnabled(add);
        b2.setEnabled(mod);
        b3.setEnabled(del);
        b5.setEnabled(save);
    }
}

class SupplierDisplay extends JFrame implements ActionListener {
    ResultSet rs;
    JTable jt;
    DefaultTableModel dtm;
    JScrollPane jsp;
    String[] chead = { "Supplier ID", "Name", "Contact No", "City", "Address", "GST No" };
    JButton b1, b2;
    Connection con;
    PreparedStatement psdisplay;

    SupplierDisplay(JFrame f, Connection con) {
        super("Supplier Reports");
        this.con = con;
        dtm = new DefaultTableModel(chead, 0); // Initialize with column headers and 0 rows
        jt = new JTable(dtm);
        jsp = new JScrollPane(jt);

        JPanel p1 = new JPanel(new BorderLayout());
        p1.add(jsp, BorderLayout.CENTER);
        add(p1, BorderLayout.CENTER);

        b1 = new JButton("Print");
        b2 = new JButton("Back");
        b1.addActionListener(this);
        b2.addActionListener(this);
        JPanel p2 = new JPanel();
        p2.add(b1);
        p2.add(b2);
        p2.setBackground(Color.DARK_GRAY);
        add(p2, BorderLayout.SOUTH);

        try {
            psdisplay = con.prepareStatement("select * from supplier");
            rs = psdisplay.executeQuery();
            while (rs.next()) {
                dtm.addRow(new String[] { "" + rs.getInt("supplier_id"), rs.getString("supplier_name"),
                        rs.getString("contact_no"), rs.getString("city"), rs.getString("address"),
                        rs.getString("gst_no") });
            }
        } catch (SQLException e1) {
            e1.printStackTrace();
            // If there's an error or no data, the table will remain empty with headers
        } finally {
            try {
                if (rs != null)
                    rs.close();
                if (psdisplay != null)
                    psdisplay.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                setVisible(false);
            }
        });
        setSize(600, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        JButton b = (JButton) e.getSource();
        if (b == b1) {
            try {
                jt.print();
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        } else {
            setVisible(false);
        }
    }
}

// sales

class Bill extends JFrame implements ActionListener, FocusListener {
    int billno, qty, productid, customerid;
    float rate, amount, cgst, sgst;
    String type, customernm, address, contactno, city, gstno, pname;
    Date date;
    JPanel p1, p2, p3;
    JLabel l1, l2, l3, l4, l5, l6, l7, l8, l9, l10, l11, l12, l13, l14;
    JTextField t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12, t13, t14;
    JButton b1, b2, b3, b4;
    LinkedList<BillItem> items; // Using an inner class for bill items
    Connection con;
    PreparedStatement insertTransactionPs; // Non-static PreparedStatement for transaction insert
    PreparedStatement searchProductPs;
    PreparedStatement searchCustomerPs;
    PreparedStatement searchOrderPs;
    PreparedStatement updateProductQtyPs;
    ResultSet rs; // Single ResultSet instance

    // Inner class to represent a single item in the bill
    public static class BillItem {
        int productid;
        String pname;
        float rate;
        int qty;
        float amount;

        public BillItem(int productid, String pname, float rate, int qty, float amount) {
            this.productid = productid;
            this.pname = pname;
            this.rate = rate;
            this.qty = qty;
            this.amount = amount;
        }
    }

    Bill(JFrame f, Connection con) { // Removed LinkedList<Product> l parameter
        super("Sales Bill");
        this.con = con;
        this.items = new LinkedList<>();
        rs = null; // Initialize ResultSet

        try {
            insertTransactionPs = con.prepareStatement("INSERT INTO transaction VALUES(?, ?, ?, ?, ?, ?, ?)");
            searchProductPs = con.prepareStatement("SELECT Product_name FROM Product WHERE Product_id=?");
            searchCustomerPs = con.prepareStatement("SELECT * FROM customer WHERE id=?");
            searchOrderPs = con.prepareStatement(
                    "SELECT o.id, c.name, c.contact_no, c.address, c.city, c.gst_no, o.total_amount FROM orders o JOIN customer c ON o.id = c.id WHERE o.bill_no = ?");
            updateProductQtyPs = con
                    .prepareStatement("UPDATE Product SET Quantity = Quantity - ? WHERE Product_id = ?");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error preparing database statements: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }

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
        l4 = new JLabel("Customer ID:");
        l5 = new JLabel("Customer Name:");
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
        t12.addFocusListener(this);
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
        JButton b = (JButton) e.getSource();
        if (b == b1) { // ADD Product button
            add();
        } else if (b == b2) { // Cancel button in Product Details
            b3.requestFocus(); // Focus on the OK button in the third panel
        } else if (b == b3) { // OK button (Save Bill)
            try {
                float total = 0;
                billno = Integer.parseInt(t1.getText());
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                date = sdf.parse(t2.getText());
                type = t3.getText();
                customerid = Integer.parseInt(t4.getText());

                for (BillItem item : items) {
                    total += item.amount;
                }
                cgst = total * 0.05f;
                sgst = total * 0.05f;

                PreparedStatement ordersPs = con
                        .prepareStatement("INSERT INTO orders VALUES (?, ?, ?, ?, ?)");
                ordersPs.setInt(1, billno);
                ordersPs.setInt(2, customerid);
                ordersPs.setFloat(3, total); // Insert calculated total
                ordersPs.setFloat(4, cgst);
                ordersPs.setFloat(5, sgst);
                ordersPs.executeUpdate();
                ordersPs.close();

                for (BillItem item : items) {
                    System.out.println("Inserting product: " + item.productid);
                    insertTransactionPs.setInt(1, billno);
                    insertTransactionPs.setDate(2, new java.sql.Date(date.getTime()));
                    insertTransactionPs.setString(3, type);
                    insertTransactionPs.setInt(4, item.productid);
                    insertTransactionPs.setInt(5, item.qty);
                    insertTransactionPs.setFloat(6, item.rate);
                    insertTransactionPs.setFloat(7, item.amount);
                    insertTransactionPs.executeUpdate();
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
                items.clear();

            } catch (Exception pe) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Please useyyyy-MM-dd.");
                pe.printStackTrace();
            }
        } else if (b == b4) {
            setVisible(false);
        }
    }

    public void focusGained(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1) {
            t2.setEditable(true);
            t4.setEditable(true);
            t10.setEditable(true);
        } else if (t == t10) {
            // When focus moves to Product ID, clear previous product details
            t11.setText("");
            t12.setText("");
            t13.setText("");
            t14.setText("");
        }
    }

    public void focusLost(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1) { // Bill No.
            if (!t1.getText().isEmpty()) {
                tsearch();
            }
        } else if (t == t4) {
            // When focus moves to Customer ID, try to fetch customer details
            if (!t4.getText().isEmpty()) {
                csearch();
            }
        } else if (t == t10) { // Product ID
            if (!t10.getText().isEmpty()) {
                psearch();
            }
        }
    }

    public void add() {
        try {
            int ProductId = Integer.parseInt(t10.getText());
            String ProductName = t11.getText();
            float ProductRate = Float.parseFloat(t12.getText());
            int ProductQty = Integer.parseInt(t13.getText());
            float ProductAmount = ProductRate * ProductQty;
            t14.setText(String.valueOf(ProductAmount));
            items.add(new BillItem(ProductId, ProductName, ProductRate, ProductQty, ProductAmount));
            t10.setText("");
            t11.setText("");
            t12.setText("");
            t13.setText("");
            t14.setText("");
            t10.requestFocus();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format in add method");
            ex.printStackTrace();
        }
    }

    public void tsearch() {
        try {
            billno = Integer.parseInt(t1.getText());
            searchOrderPs.setInt(1, billno);
            rs = searchOrderPs.executeQuery();

            if (rs.next()) {
                t4.setText(String.valueOf(rs.getInt("id")));
                t5.setText(rs.getString("name"));
                t6.setText(rs.getString("contact_no"));
                t7.setText(rs.getString("city"));
                t8.setText(rs.getString("address"));
                t9.setText(rs.getString("gst_no"));
                // Load total, cgst, sgst if needed for display
                // float totalAmount = rs.getFloat("total_amount");
                // float cgstAmount = rs.getFloat("cgst");
                // float sgstAmount = rs.getFloat("sgst");

                PreparedStatement transactionPs = con
                        .prepareStatement(
                                "SELECT Product_id, quantity, rate, amount FROM transaction WHERE Bill_No = ? ");
                transactionPs.setInt(1, billno);
                ResultSet transactionRs = transactionPs.executeQuery();
                items.clear(); // Clear existing items when loading a bill
                while (transactionRs.next()) {
                    int prodId = transactionRs.getInt("Product_id");
                    int qty = transactionRs.getInt("quantity");
                    float rate = transactionRs.getFloat("rate");
                    float amount = transactionRs.getFloat("amount");
                    // Fetch product name
                    searchProductPs.setInt(1, prodId);
                    ResultSet productRs = searchProductPs.executeQuery();
                    String prodName = "";
                    if (productRs.next()) {
                        prodName = productRs.getString("Product_name");
                    }
                    productRs.close();
                    items.add(new BillItem(prodId, prodName, rate, qty, amount));
                }
                transactionRs.close();
                // Assuming the date and type are consistent across all transactions for a bill
                PreparedStatement billDetailsPs = con
                        .prepareStatement("SELECT date, type FROM transaction WHERE Bill_No = ? LIMIT 1");
                billDetailsPs.setInt(1, billno);
                ResultSet billDetailsRs = billDetailsPs.executeQuery();
                if (billDetailsRs.next()) {
                    date = billDetailsRs.getDate("date");
                    type = billDetailsRs.getString("type");
                    t2.setText(new SimpleDateFormat("yyyy-MM-dd").format(date));
                    t3.setText(type);
                }
                billDetailsRs.close();
                // Potentially display the loaded items in your UI (e.g., a table)

            } else {
                JOptionPane.showMessageDialog(this, "Bill not found in tsearch.");
                // Clear other fields if bill not found?
                t4.setText("");
                t5.setText("");
                t6.setText("");
                t7.setText("");
                t8.setText("");
                t9.setText("");
                t2.setText("");
                t3.setText("");
                items.clear();
            }
            rs.close();

        } catch (NumberFormatException e1) {
            JOptionPane.showMessageDialog(this, "Invalid Bill No in tsearch. Please enter a number.");
        } catch (SQLException e1) {
            JOptionPane.showMessageDialog(this, "Database error in tsearch: " + e1.getMessage());
            e1.printStackTrace();
        }
    }

    public void csearch() {
        try {
            customerid = Integer.parseInt(t4.getText());
            searchCustomerPs.setInt(1, customerid);
            rs = searchCustomerPs.executeQuery();
            if (rs.next()) {
                t5.setText(rs.getString("name"));
                t6.setText(rs.getString("contact_no"));
                t7.setText(rs.getString("address"));
                t8.setText(rs.getString("city"));
                t9.setText(rs.getString("gst_no"));
            } else {
                JOptionPane.showMessageDialog(this, "Customer not found in csearch.");
                t5.setText("");
                t6.setText("");
                t7.setText("");
                t8.setText("");
                t9.setText("");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Customer ID in csearch.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error in csearch: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public void psearch() {
        try {
            productid = Integer.parseInt(t10.getText());
            searchProductPs.setInt(1, productid);
            rs = searchProductPs.executeQuery();
            if (rs.next()) {
                t11.setText(rs.getString("Product_name"));
                t12.requestFocus(); // Move focus to quantity after finding product
            } else {
                JOptionPane.showMessageDialog(this, "Product not found in psearch.");
                t11.setText("");
            }
            rs.close();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Product ID in psearch.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error in psearch: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public void updateBillItem(int index, int newQuantity) {
        if (index >= 0 && index < items.size()) {
            BillItem item = items.get(index);
            item.qty = newQuantity;
            item.amount = item.rate * newQuantity;
            // You might want to update the corresponding row in a displayed table if you
            // have one
            System.out.println("Updated item at index " + index + ": " + item.productid + ", Qty: " + item.qty
                    + ", Amount: " + item.amount);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid item index.");
        }
    }
}

class BillDisplay extends JFrame implements ActionListener {
    ResultSet rs;
    JButton b1, b2, displayButton;
    JPanel billPanel, p3;
    JTextField billNoField;
    Connection con;
    JScrollPane scrollPane; // Declare scrollPane at the class level

    BillDisplay(JFrame f, ResultSet resultSet, Connection con) {
        super();
        this.con = con; // Corrected: Assign the passed connection
        setTitle("Sales Report");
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
        add(billPanel, BorderLayout.CENTER); // Initially add billPanel directly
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
        con = con;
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
            gbc.anchor = GridBagConstraints.NORTH; // Ensure components are aligned to the top

            try {
                int billNo = Integer.parseInt(billNoField.getText());
                if (con != null) {
                    Statement stmt = con.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
                    rs = stmt.executeQuery(
                            "SELECT a.bill_no, a.date, a.type, d.id AS customer_id, d.name AS customer_name, d.contact_no, d.address, d.city, d.gst_no, a.Product_id, b.Product_name, a.quantity, a.amount, c.cgst, c.sgst, c.total_amount, a.rate FROM transaction a JOIN Product b ON a.Product_id = b.Product_id JOIN orders c ON a.bill_no = c.bill_no JOIN customer d ON c.id = d.id WHERE a.bill_no = "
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
                        billDatePanel.add(dateLabel, BorderLayout.EAST);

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
                        JLabel customerIdLabel = new JLabel("Customer ID - " + rs.getInt("customer_id"));
                        billPanel.add(customerIdLabel, gbc);

                        gbc.gridy++;
                        JLabel customerNameLabel = new JLabel(
                                "Customer Name - " + rs.getString("customer_name"));
                        billPanel.add(customerNameLabel, gbc);

                        gbc.gridy++;
                        JLabel addressCustomerLabel = new JLabel(
                                "Customer Address - " + rs.getString("address") + ", "
                                        + rs.getString("city"));
                        billPanel.add(addressCustomerLabel, gbc);

                        gbc.gridy++;
                        JLabel contactCustomerLabel = new JLabel(
                                "Contact No - " + rs.getString("contact_no"));
                        billPanel.add(contactCustomerLabel, gbc);

                        gbc.gridy++;
                        JLabel gstCustomerLabel = new JLabel("GST No - " + rs.getString("gst_no"));
                        billPanel.add(gstCustomerLabel, gbc);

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
                        gbc.weighty = 1; // Allow table to take up vertical space when needed
                        billPanel.add(tableScrollPane, gbc);
                        gbc.weighty = 0; // Reset weighty for subsequent components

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
                        billPanel.add(new JLabel("Customer Signature: _______________"), gbc);

                        gbc.gridy++;
                        billPanel.add(new JLabel("Shree Arya Enterprises Signature: _______________"), gbc);

                        // After adding all components, check if scrolling is needed
                        billPanel.revalidate();
                        billPanel.repaint();
                        if (scrollPane != null) {
                            remove(scrollPane);
                            scrollPane = null;
                        }
                        if (billPanel.getPreferredSize().height > getHeight()) {
                            scrollPane = new JScrollPane(billPanel);
                            add(scrollPane, BorderLayout.CENTER);
                        } else {
                            add(billPanel, BorderLayout.CENTER);
                        }
                        revalidate();
                        repaint();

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

// purchase

class Purchase extends JFrame implements ActionListener, FocusListener {
    int billno, qty, productid, supplier_id;
    float rate, amount, cgst, sgst;
    String type, supplier_name, address, contactno, city, gstno, pname;
    Date date;
    JPanel p1, p2, p3;
    JLabel l1, l2, l3, l4, l5, l6, l7, l8, l9, l10, l11, l12, l13, l14;
    JTextField t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12, t13, t14;
    JButton b1, b2, b3, b4;
    LinkedList<Purchase.PurchaseItem> items; // Using an inner class for purchase items
    Connection con;
    PreparedStatement insertTransactionPs; // Non-static PreparedStatement for transaction insert
    PreparedStatement searchProductPs;
    PreparedStatement searchSupplierPs;
    PreparedStatement searchOrderPs;
    PreparedStatement updateProductQtyPs;
    ResultSet rs; // Single ResultSet instance

    // Inner class to represent a single item in the purchase
    public static class PurchaseItem {
        int productid;
        String pname;
        float rate;
        int qty;
        float amount;

        public PurchaseItem(int productid, String pname, float rate, int qty, float amount) {
            this.productid = productid;
            this.pname = pname;
            this.rate = rate;
            this.qty = qty;
            this.amount = amount;
        }
    }

    Purchase(JFrame f, Connection con) { // Removed LinkedList<Product> l parameter
        super("Purchase Bill");
        this.con = con;
        this.items = new LinkedList<>();
        rs = null; // Initialize ResultSet

        try {
            insertTransactionPs = con.prepareStatement("INSERT INTO transaction2 VALUES(?, ?, ?, ?, ?, ?, ?)");
            searchProductPs = con.prepareStatement("SELECT Product_name FROM Product WHERE Product_id=?");
            searchSupplierPs = con.prepareStatement("SELECT * FROM supplier WHERE supplier_id=?");
            searchOrderPs = con.prepareStatement(
                    "SELECT o.supplier_id, s.supplier_name, s.contact_no, s.address, s.city, s.gst_no, o.total_amount FROM orders2 o JOIN supplier s ON o.supplier_id = s.supplier_id WHERE o.bill_no = ?");
            updateProductQtyPs = con
                    .prepareStatement("UPDATE Product SET Quantity = Quantity + ? WHERE Product_id = ?");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error preparing database statements: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }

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
        t12.addFocusListener(this);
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
        gpc.gridy = 1;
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
        gpc.gridy = 3;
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
        JButton b = (JButton) e.getSource();
        if (b == b1) { // ADD Product button
            add();
        } else if (b == b2) { // Cancel button in Product Details
            b3.requestFocus(); // Focus on the OK button in the third panel
        } else if (b == b3) { // OK button (Save Bill)
            try {
                float total = 0;
                billno = Integer.parseInt(t1.getText());
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                date = sdf.parse(t2.getText());
                type = t3.getText();
                supplier_id = Integer.parseInt(t4.getText());

                for (PurchaseItem item : items) {
                    total += item.amount;
                }
                cgst = total * 0.05f;
                sgst = total * 0.05f;

                PreparedStatement ordersPs = con
                        .prepareStatement("INSERT INTO orders2 VALUES (?, ?, ?, ?, ?)");
                ordersPs.setInt(1, billno);
                ordersPs.setInt(2, supplier_id);
                ordersPs.setFloat(3, total); // Insert calculated total
                ordersPs.setFloat(4, cgst);
                ordersPs.setFloat(5, sgst);
                ordersPs.executeUpdate();
                ordersPs.close();

                for (PurchaseItem item : items) {
                    System.out.println("Inserting product: " + item.productid);
                    insertTransactionPs.setInt(1, billno);
                    insertTransactionPs.setDate(2, new java.sql.Date(date.getTime()));
                    insertTransactionPs.setString(3, type);
                    insertTransactionPs.setInt(4, item.productid);
                    insertTransactionPs.setInt(5, item.qty);
                    insertTransactionPs.setFloat(6, item.rate);
                    insertTransactionPs.setFloat(7, item.amount);
                    insertTransactionPs.executeUpdate();

                    // Update product quantity in the Product table (ADD for purchase)
                    updateProductQtyPs.setInt(1, item.qty);
                    updateProductQtyPs.setInt(2, item.productid);
                    updateProductQtyPs.executeUpdate();
                }

                JOptionPane.showMessageDialog(this, "Bill Saved and Product Quantities Updated");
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
                items.clear();

            } catch (Exception pe) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Please use<ctrl98>-MM-dd.");
                pe.printStackTrace();
            }
        } else if (b == b4) {
            setVisible(false);
        }
    }

    public void focusGained(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1) {
            t2.setEditable(true);
            t4.setEditable(true);
            t10.setEditable(true);
        } else if (t == t10) {
            // When focus moves to Product ID, clear previous product details
            t11.setText("");
            t12.setText("");
            t13.setText("");
            t14.setText("");
        }
    }

    public void focusLost(FocusEvent e) {
        JTextField t = (JTextField) e.getSource();
        if (t == t1) { // Bill No.
            if (!t1.getText().isEmpty()) {
                tsearch();
            }
        } else if (t == t4) {
            // When focus moves to Supplier ID, try to fetch supplier details
            if (!t4.getText().isEmpty()) {
                ssearch();
            }
        } else if (t == t10) { // Product ID
            if (!t10.getText().isEmpty()) {
                psearch();
            }
        }
    }

    public void add() {
        try {
            int ProductId = Integer.parseInt(t10.getText());
            String ProductName = t11.getText();
            float ProductRate = Float.parseFloat(t12.getText());
            int ProductQty = Integer.parseInt(t13.getText());
            float ProductAmount = ProductRate * ProductQty;
            t14.setText(String.valueOf(ProductAmount));
            items.add(new PurchaseItem(ProductId, ProductName, ProductRate, ProductQty, ProductAmount));
            t10.setText("");
            t11.setText("");
            t12.setText("");
            t13.setText("");
            t14.setText("");
            t10.requestFocus();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format in add method");
            ex.printStackTrace();
        }
    }

    public void tsearch() {
        try {
            billno = Integer.parseInt(t1.getText());
            searchOrderPs.setInt(1, billno);
            rs = searchOrderPs.executeQuery();

            if (rs.next()) {
                t4.setText(String.valueOf(rs.getInt("supplier_id")));
                t5.setText(rs.getString("supplier_name"));
                t6.setText(rs.getString("contact_no"));
                t7.setText(rs.getString("city"));
                t8.setText(rs.getString("address"));
                t9.setText(rs.getString("gst_no"));
                // Load total, cgst, sgst if needed for display
                // float totalAmount = rs.getFloat("total_amount");
                // float cgstAmount = rs.getFloat("cgst");
                // float sgstAmount = rs.getFloat("sgst");

                PreparedStatement transactionPs = con
                        .prepareStatement(
                                "SELECT Product_id, quantity, rate, amount FROM transaction2 WHERE Bill_No = ? ");
                transactionPs.setInt(1, billno);
                ResultSet transactionRs = transactionPs.executeQuery();
                items.clear(); // Clear existing items when loading a bill
                while (transactionRs.next()) {
                    int prodId = transactionRs.getInt("Product_id");
                    int qty = transactionRs.getInt("quantity");
                    float rate = transactionRs.getFloat("rate");
                    float amount = transactionRs.getFloat("amount");
                    // Fetch product name
                    searchProductPs.setInt(1, prodId);
                    ResultSet productRs = searchProductPs.executeQuery();
                    String prodName = "";
                    if (productRs.next()) {
                        prodName = productRs.getString("Product_name");
                    }
                    productRs.close();
                    items.add(new PurchaseItem(prodId, prodName, rate, qty, amount));
                }
                transactionRs.close();
                // Assuming the date and type are consistent across all transactions for a bill
                PreparedStatement billDetailsPs = con
                        .prepareStatement("SELECT date, type FROM transaction2 WHERE Bill_No = ? LIMIT 1");
                billDetailsPs.setInt(1, billno);
                ResultSet billDetailsRs = billDetailsPs.executeQuery();
                if (billDetailsRs.next()) {
                    date = billDetailsRs.getDate("date");
                    type = billDetailsRs.getString("type");
                    t2.setText(new SimpleDateFormat("yyyy-MM-dd").format(date));
                    t3.setText(type);
                }
                billDetailsRs.close();
                // Potentially display the loaded items in your UI (e.g., a table)

            } else {
                JOptionPane.showMessageDialog(this, "Bill not found in tsearch.");
                // Clear other fields if bill not found?
                t4.setText("");
                t5.setText("");
                t6.setText("");
                t7.setText("");
                t8.setText("");
                t9.setText("");
                t2.setText("");
                t3.setText("");
                items.clear();
            }
            rs.close();

        } catch (NumberFormatException e1) {
            JOptionPane.showMessageDialog(this, "Invalid Bill No in tsearch. Please enter a number.");
        } catch (SQLException e1) {
            JOptionPane.showMessageDialog(this, "Database error in tsearch: " + e1.getMessage());
            e1.printStackTrace();
        }
    }

    public void ssearch() {
        try {
            supplier_id = Integer.parseInt(t4.getText());
            searchSupplierPs.setInt(1, supplier_id);
            rs = searchSupplierPs.executeQuery();
            if (rs.next()) {
                t5.setText(rs.getString("supplier_name"));
                t6.setText(rs.getString("contact_no"));
                t7.setText(rs.getString("address"));
                t8.setText(rs.getString("city"));
                t9.setText(rs.getString("gst_no"));
            } else {
                JOptionPane.showMessageDialog(this, "Supplier not found in ssearch.");
                t5.setText("");
                t6.setText("");
                t7.setText("");
                t8.setText("");
                t9.setText("");
            }
            rs.close();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Supplier ID in ssearch.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error in ssearch: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public void psearch() {
        try {
            productid = Integer.parseInt(t10.getText());
            searchProductPs.setInt(1, productid);
            rs = searchProductPs.executeQuery();
            if (rs.next()) {
                t11.setText(rs.getString("Product_name"));
                t12.requestFocus(); // Move focus to quantity after finding product
            } else {
                JOptionPane.showMessageDialog(this, "Product not found in psearch.");
                t11.setText("");
            }
            rs.close();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Product ID in psearch.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error in psearch: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public void updateBillItem(int index, int newQuantity) {
        if (index >= 0 && index < items.size()) {
            PurchaseItem item = items.get(index);
            item.qty = newQuantity;
            item.amount = item.rate * newQuantity;
            // You might want to update the corresponding row in a displayed table if you
            // have one
            System.out.println("Updated item at index " + index + ": " + item.productid + ", Qty: " + item.qty
                    + ", Amount: " + item.amount);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid item index.");
        }
    }
}

class BillDisplay2 extends JFrame implements ActionListener {
    ResultSet rs;
    JButton b1, b2, displayButton;
    JPanel billPanel, p3;
    JTextField billNoField;
    Connection con;

    BillDisplay2(JFrame f, ResultSet resultSet, Connection connection) {
        super();
        setTitle("Purchase Report");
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
                        billDatePanel.add(dateLabel, BorderLayout.EAST); // Date on the
                                                                         // right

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
                        JLabel supplierNameLabel = new JLabel(
                                "Supplier Name - " + rs.getString("supplier_name"));
                        billPanel.add(supplierNameLabel, gbc);

                        gbc.gridy++;
                        JLabel addressSupplierLabel = new JLabel(
                                "Supplier Address - " + rs.getString("address") + ", "
                                        + rs.getString("city"));
                        billPanel.add(addressSupplierLabel, gbc);

                        gbc.gridy++;
                        JLabel contactSupplierLabel = new JLabel(
                                "Contact No - " + rs.getString("contact_no"));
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
                        JScrollPane tableScrollPane = new JScrollPane(
                                itemTable);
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
                        JPanel summaryPanel = new JPanel(new GridLayout(4,
                                2));
                        summaryPanel.add(new JLabel("CGST: " + cgst));
                        summaryPanel.add(new JLabel("SGST: " + sgst));
                        float grandTotal = totalAmount + cgst
                                + sgst;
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

public class JStockNew extends JFrame implements ActionListener {
    JMenuBar mb;
    CategoryForm cf;
    ProductForm pf;
    CustomerForm sf;
    SupplierForm df;
    Bill bf;
    Purchase kf;
    CategoryDisplay cd;
    ProductDisplay pd;
    CustomerDisplay sd;
    SupplierDisplay sdip;
    BillDisplay bdip;
    BillDisplay2 kdip;
    ResultSet rs;
    Connection con;
    JPanel westPanel, eastPanel, eastGatewayPanel, eastOptionsPanel;

    public JStockNew() {
        super("Stock Transaction System");
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/stockmanagement", "root", "YOUR_PASSWORD");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error con" + e);
        }

        // Main Content Pane (BorderLayout)
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(Color.LIGHT_GRAY);

        // Menu Bar (Brown Background)
        mb = new JMenuBar();
        mb.setBackground(new Color(0x895129));
        JLabel menuTitleLabel = new JLabel("Stock Transaction System");
        menuTitleLabel.setForeground(Color.WHITE); // Set text color to white
        menuTitleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mb.add(menuTitleLabel);
        setJMenuBar(mb);

        // West Panel (Structure as per the image with separator lines and slightly
        // larger font)
        westPanel = new JPanel();
        westPanel.setLayout(new GridBagLayout()); // Use GridBagLayout for better control
        westPanel.setBackground(new Color(0xEEEEEE)); // Light Gray for West Panel
        Font westPanelFont = new Font("Arial", Font.PLAIN, 13); // Slightly larger font
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL; // Fill horizontally for lines
        gbc.insets = new Insets(12, 18, 7, 18); // Adjusted padding for larger font

        JLabel listCompaniesLabel = new JLabel("List of Companies");
        listCompaniesLabel.setFont(new Font("Arial", Font.BOLD, 17)); // Slightly larger and bold
        listCompaniesLabel.setForeground(Color.BLACK);
        westPanel.add(listCompaniesLabel, gbc);

        gbc.gridy++;
        JPanel periodDatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        periodDatePanel.setBackground(new Color(0xEEEEEE));
        JLabel currentPeriodLabel = new JLabel("Current Period:");
        currentPeriodLabel.setForeground(Color.BLACK);
        currentPeriodLabel.setFont(westPanelFont);
        JLabel periodValueLabel = new JLabel("2025-26");
        periodValueLabel.setForeground(Color.BLACK);
        periodValueLabel.setFont(westPanelFont);
        periodDatePanel.add(currentPeriodLabel);
        periodDatePanel.add(Box.createRigidArea(new Dimension(5, 0)));
        periodDatePanel.add(periodValueLabel);
        westPanel.add(periodDatePanel, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.NORTHEAST;
        JPanel currentDatePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        currentDatePanel.setBackground(new Color(0xEEEEEE));
        JLabel currentDateLabel = new JLabel("Current Date:");
        currentDateLabel.setForeground(Color.BLACK);
        currentDateLabel.setFont(westPanelFont);
        JLabel dateValueLabel = new JLabel(getCurrentDate());
        dateValueLabel.setForeground(Color.BLACK);
        dateValueLabel.setFont(westPanelFont);
        currentDatePanel.add(currentDateLabel);
        currentDatePanel.add(Box.createRigidArea(new Dimension(5, 0)));
        currentDatePanel.add(dateValueLabel);
        westPanel.add(currentDatePanel, gbc);

        // Separator line
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 18, 12, 18);
        westPanel.add(new JSeparator(), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(7, 18, 7, 18);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel companyNameHeader = new JLabel("Name of Company");
        companyNameHeader.setFont(new Font("Arial", Font.BOLD, 13)); // Slightly larger and bold
        companyNameHeader.setForeground(Color.DARK_GRAY);
        westPanel.add(companyNameHeader, gbc);

        // Separator line
        gbc.gridy++;
        gbc.insets = new Insets(12, 18, 12, 18);
        westPanel.add(new JSeparator(), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(7, 18, 17, 18);
        JLabel companyDisplayName = new JLabel("Shree Arya Enterprises (25-26)");
        companyDisplayName.setForeground(Color.BLACK);
        companyDisplayName.setFont(new Font("Arial", Font.PLAIN, 15)); // Slightly larger
        westPanel.add(companyDisplayName, gbc);

        gbc.gridy++;
        gbc.weighty = 1.0; // Make the bottom empty space take up remaining vertical space
        westPanel.add(new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(1, 1);
            }

            @Override
            public void setBackground(Color bg) {
                // Prevent background from being set on this filler panel
            }
        }, gbc);

        // East Panel (As it was)
        eastPanel = new JPanel(new BorderLayout());
        eastPanel.setBackground(Color.LIGHT_GRAY); // Main content is gray

        // East Gateway Panel
        eastGatewayPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        eastGatewayPanel.setBackground(new Color(0xADD8E6)); // Light Blue for Gateway
        JLabel gatewayLabel = new JLabel("Gateway of System");
        gatewayLabel.setForeground(Color.BLACK);
        gatewayLabel.setFont(new Font("Arial", Font.BOLD, 18));
        eastGatewayPanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        eastGatewayPanel.add(gatewayLabel);
        eastPanel.add(eastGatewayPanel, BorderLayout.NORTH);

        // East Options Panel
        eastOptionsPanel = new JPanel();
        eastOptionsPanel.setLayout(new BoxLayout(eastOptionsPanel, BoxLayout.Y_AXIS));
        eastOptionsPanel.setBackground(new Color(0xADD8E6));
        eastOptionsPanel.setBorder(new EmptyBorder(20, 50, 20, 50)); // Padding around options
        eastPanel.add(eastOptionsPanel, BorderLayout.CENTER);

        addMenuSection("Masters", new String[] { "Category", "Product", "Customer", "Supplier" });
        addMenuSection("Transactions", new String[] { "Sales Bill", "Purchase Bill" });
        addMenuSection("Reports", new String[] { "Category Report", "Product Report", "Customer Report",
                "Supplier Report", "Sales Report", "Purchase Report" });
        addPurpleBoldMenuItem("Quit"); // Use the new method for Quit

        // Create the JSplitPane for 50/50 split
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, westPanel, eastPanel);
        splitPane.setResizeWeight(0.5); // Give 50% of extra space to the left component
        splitPane.setDividerLocation(0.5); // Set initial divider location to 50%
        splitPane.setContinuousLayout(true); // Make resizing smooth

        getContentPane().add(splitPane, BorderLayout.CENTER);

        setSize(900, 600);
        setLocationRelativeTo(null); // Center the frame
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void addMenuSection(String title, String[] items) {
        JLabel sectionLabel = new JLabel(title);
        sectionLabel.setForeground(new Color(128, 0, 128)); // Purple
        sectionLabel.setFont(new Font("Arial", Font.BOLD, 14));
        sectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        eastOptionsPanel.add(sectionLabel);
        eastOptionsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        for (String item : items) {
            JMenuItem menuItem = new JMenuItem(item);
            menuItem.setForeground(Color.BLACK);
            menuItem.setAlignmentX(Component.LEFT_ALIGNMENT);
            menuItem.addActionListener(this); // Add action listener
            eastOptionsPanel.add(menuItem);
        }
        eastOptionsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
    }

    private void addPurpleBoldMenuItem(String itemName) {
        JMenuItem menuItem = new JMenuItem(itemName);
        menuItem.setForeground(new Color(128, 0, 128)); // Purple
        menuItem.setFont(new Font("Arial", Font.BOLD, 14));
        menuItem.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuItem.addActionListener(this); // Add action listener
        eastOptionsPanel.add(menuItem);
        eastOptionsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    private void addMenuItem(String itemName) {
        JMenuItem menuItem = new JMenuItem(itemName);
        menuItem.setForeground(Color.BLACK);
        menuItem.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuItem.addActionListener(this); // Add action listener
        eastOptionsPanel.add(menuItem);
        eastOptionsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    private String getCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
        Date now = new Date();
        return dateFormat.format(now);
    }

    public void actionPerformed(ActionEvent e) {
        JMenuItem source = (JMenuItem) e.getSource();
        String itemName = source.getText();

        if (itemName.equals("Quit")) {
            int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit?", "Confirm Exit",
                    JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        } else if (itemName.equals("Category")) {
            cf = new CategoryForm((JFrame) null, con);
        } else if (itemName.equals("Product")) {
            pf = new ProductForm((JFrame) null, con);
        } else if (itemName.equals("Customer")) {
            sf = new CustomerForm((JFrame) null, con);
        } else if (itemName.equals("Supplier")) {
            df = new SupplierForm((JFrame) null, con);
        } else if (itemName.equals("Sales Bill")) {
            bf = new Bill((JFrame) null, con);
        } else if (itemName.equals("Purchase Bill")) {
            kf = new Purchase((JFrame) null, con);
        } else if (itemName.equals("Category Report")) {
            cd = new CategoryDisplay((JFrame) null, con);
        } else if (itemName.equals("Product Report")) {
            pd = new ProductDisplay((JFrame) null, con);
        } else if (itemName.equals("Customer Report")) {
            sd = new CustomerDisplay((JFrame) null, con);
        } else if (itemName.equals("Supplier Report")) {
            sdip = new SupplierDisplay((JFrame) null, con);
        } else if (itemName.equals("Sales Report")) {
            bdip = new BillDisplay((JFrame) null, rs, con);
        } else if (itemName.equals("Purchase Report")) {
            kdip = new BillDisplay2((JFrame) null, rs, con);
        }
        // Add actions for other menu items as needed
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(JStockNew::new);
    }
}