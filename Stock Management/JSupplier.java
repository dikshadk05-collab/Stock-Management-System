
class SupplierForm extends JFrame implements ActionListener, FocusListener {
    JPanel p1, p2;
    int no;
    String name, contactNo, city, address, gstNo, action;
    JLabel l1, l2, l3, l4, l5, l6;
    JTextField t1, t2, t3, t4, t5, t6;
    JButton b1, b2, b3, b4;
    ResultSet rs;
    Connection con;
    PreparedStatement psi; // insert query
    PreparedStatement psm; // modify row;
    PreparedStatement psd; // deletion
    PreparedStatement psc; // search Supplier
    PreparedStatement psdisplay;

    SupplierForm(JFrame f, Connection con) {
        super();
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
        b1.addActionListener(this);
        b2.addActionListener(this);
        b3.addActionListener(this);
        b4.addActionListener(this);
        p2 = new JPanel();
        p2.add(b1);
        p2.add(b2);
        p2.add(b3);
        p2.add(b4);
        p2.setBackground(Color.DARK_GRAY);
        add(p2, BorderLayout.SOUTH);
        getContentPane().setBackground(Color.GRAY);
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3307/stockmanagement", "root", "");
            psi = con.prepareStatement(
                    "insert into supplier (supplier_id, supplier_name, contact_no, city, address, gst_no) values(?,?,?,?,?,?)");
            psm = con.prepareStatement(
                    "update Supplier set supplier_name=?, contact_no=?, city=?, address=?, gst_no=? where id=?");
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

    void update(int a, String b, String c, String d, String e, String f) {
        no = a;
        name = b;
        contactNo = c;
        city = d;
        address = e;
        gstNo = f;
    }

    void add() {
        try {
            psi.setInt(1, no);
            psi.setString(2, name);
            psi.setString(3, contactNo);
            psi.setString(4, city);
            psi.setString(5, address);
            psi.setString(6, gstNo);
            psi.executeUpdate();
            System.out.println("Row inserted");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void mod() {
        try {
            psm.setString(1, name);
            psm.setString(2, contactNo);
            psm.setString(3, city);
            psm.setString(4, address);
            psm.setString(5, gstNo);
            psm.setInt(6, no);
            psm.executeUpdate();
            System.out.println("Row Modified");
        } catch (Exception e) {
            System.out.println("Error mod");
        }
    }

    void del() {
        try {
            psd.setInt(1, no);
            psd.executeUpdate();
            System.out.println("Row deleted");
        } catch (Exception e) {
            System.out.println("Error del");
        }
    }

    boolean csearch(int n) {
        boolean result = false;
        try {
            psc.setInt(1, n);
            rs = psc.executeQuery();
            result = rs.next();
        } catch (Exception e) {
            System.out.println("Error csearch");
        }
        return result;
    }

    public void actionPerformed(ActionEvent e) {
        JButton b = (JButton) e.getSource();
        try {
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
            }
        } catch (Exception e5) {
            System.out.println("Error action performed");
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
        if (t == t1) {
            try {
                no = Integer.parseInt(t1.getText());
            } catch (Exception e1) {
                t1.requestFocus();
                return;
            }
            boolean result = csearch(no);
            if (result == false) {
                b2.setEnabled(false);
                b3.setEnabled(false);
                b1.setEnabled(true);
            } else {
                try {
                    no = rs.getInt("id");
                    name = rs.getString("name");
                    contactNo = rs.getString("contact_no");
                    city = rs.getString("city");
                    address = rs.getString("address");
                    gstNo = rs.getString("gst_no");

                    t1.setText("" + no);
                    t2.setText(name);
                    t3.setText("" + contactNo);
                    t4.setText(city);
                    t5.setText(address);
                    t6.setText(gstNo);
                } catch (Exception e3) {
                }
                b1.setEnabled(false);
                b2.setEnabled(true);
                b3.setEnabled(true);
            }

        }
    }

    public void update() {
        try {
            no = Integer.parseInt(t1.getText());
            name = t2.getText();
            contactNo = t3.getText();
            city = t4.getText();
            address = t5.getText();
            gstNo = t6.getText();
        } catch (Exception e8) {
        }
    }
}

class SupplierDisplay extends JFrame implements ActionListener {
    ResultSet rs;
    JTable jt;
    DefaultTableModel dtm;
    JScrollPane jsp;
    String[][] arr = null;
    String[] chead = { "Supplier ID", "Name", "Contact No", "City", "Address", "GST No" };
    JButton b1, b2;
    Connection con;
    PreparedStatement psdisplay;

    SupplierDisplay(JFrame f, String action) {
        super();
        this.con = con;
        dtm = new DefaultTableModel(arr, chead);
        int i = 0;
        try {
            psdisplay = con.prepareStatement(
                    "select supplier_id, supplier_name, contact_no, city, address, gst_no from Supplier");
            rs = psdisplay.executeQuery();
            while (rs.next()) {
                dtm.insertRow(i, new String[] { "" + rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getString(5), rs.getString(6) });
            }
            jt = new JTable(dtm);
            jsp = new JScrollPane(jt);
            jsp.setBounds(10, 10, 280, 300);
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
        } catch (Exception e1) {
            e1.printStackTrace();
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
            }
        } else
            setVisible(false);
    }
}
