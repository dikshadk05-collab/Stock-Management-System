import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

class DB  
{
    static Connection con;
    static PreparedStatement psi; //insert query
    static PreparedStatement psm; //modify row;
    static PreparedStatement psd; //deletion
    static PreparedStatement psc; //search customer
    static PreparedStatement psdisplay;
    static ResultSet rsp;
    static int no, id;
    static String name, contactNo, city, address, gstNo;
    
    static {
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3307/stockmanagement", "root", "");
            psi = con.prepareStatement("insert into customer (id, name, contact_no, city, address, gst_no) values(?,?,?,?,?,?)");
            psm = con.prepareStatement("update customer set name=?, contact_no=?, city=?, address=?, gst_no=? where id=?");
            psd = con.prepareStatement("delete from customer where id=?");
            psc = con.prepareStatement("select * from customer where id=?");
            psdisplay = con.prepareStatement("select id, name, contact_no, city, address, gst_no from customer");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void update(int a, String b, String c, String d, String e, String f) {
        no = a;
        name = b;
        contactNo = c;
        city = d;
        address = e;
        gstNo = f;
    }

    static void add() {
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

    static void mod() {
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

    static void del() {
        try {
            psd.setInt(1, no);
            psd.executeUpdate();
            System.out.println("Row deleted");
        } catch (Exception e) {
            System.out.println("Error del");
        }
    }

    static boolean csearch(int n) {
        boolean result = false;
        try {
            psc.setInt(1, n);
            rsp = psc.executeQuery();
            result = rsp.next();
        } catch (Exception e) {
            System.out.println("Error csearch");
        }
        return result;
    }
}

class CustomerForm extends JDialog implements ActionListener, FocusListener 
{
    int no;
    String name, contactNo, city, address, gstNo, action;
    JLabel l1, l2, l3, l4, l5, l6;
    JTextField t1, t2, t3, t4, t5, t6;
    JButton b1, b2;
    ResultSet rs;
    
    CustomerForm(JFrame f, String action) {
        super(f, action);
        this.action = action;
        l1 = new JLabel("Customer ID:");
        l2 = new JLabel("Name:");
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
        b1 = new JButton(action);
        b2 = new JButton("back");
        b1.addActionListener(this);
        b2.addActionListener(this);
        setLayout(new GridLayout(7, 2, 5, 5));
        add(l1);
        add(t1);
        add(l2);
        add(t2);
        add(l3);
        add(t3);
        add(l4);
        add(t4);
        add(l5);
        add(t5);
        add(l6);
        add(t6);
        add(b1);
        add(b2);
        setSize(400, 400);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) 
    {
        JButton b = (JButton) e.getSource();
        try
        {
            if (b == b2) {
                System.out.println("Back button clicked"); 
                setVisible(false);
            } else {
                update();
            }
        }
        catch(Exception e5){System.out.println("Error action performed");}
    }

    public void focusGained(FocusEvent e) 
    {
        JTextField t = (JTextField) e.getSource();
        if (t == t1)
            b1.setEnabled(false);
        t2.setEditable(true);
        t3.setEditable(true);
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
            boolean result = DB.csearch(no);
            if (result == false) {
                if (action.equals("ADD"))
                    ;
                else {
                    t1.requestFocus();
                    return;
                }
            } else {
                if (action.equals("ADD")) {
                    t1.requestFocus();
                    return;
                }
                try {
                    no = DB.rsp.getInt(1);
                    name = DB.rsp.getString(2);
                    contactNo = DB.rsp.getString(3);
                    city = DB.rsp.getString(4);
                    address = DB.rsp.getString(5);
                    gstNo = DB.rsp.getString(6);
                    t2.setText(name);
                    t3.setText(contactNo);
                    t4.setText(city);
                    t5.setText(address);
                    t6.setText(gstNo);
                    if (action.equals("DEL")) {
                        t2.setEditable(false);
                        t3.setEditable(false);
                        t4.setEditable(false);
                        t5.setEditable(false);
                        t6.setEditable(false);
                    }
                } catch (Exception e3) {
                    System.out.println("Error 3");
                }
            }
            b1.setEnabled(true);
        }
    }

    public void update() 
    {
        name = t2.getText();
        contactNo = t3.getText(); 
        city = t4.getText();
        address = t5.getText();
        gstNo = t6.getText();
        DB.no = no;
        DB.name = name;
        DB.contactNo = contactNo;
        DB.city = city;
        DB.address = address;
        DB.gstNo = gstNo;
        if (action.equals("ADD"))
            DB.add();
        if (action.equals("MOD"))
            DB.mod();
        if (action.equals("DEL"))
            DB.del();
    }
}

public class JCustomer extends JFrame implements ActionListener {
    CustomerForm sf;
    CustomerDisplay sd;
    JButton b1, b2, b3, b4, b5;

    JCustomer() {
        super("Customer Record");
        b1 = new JButton("ADD");
        b2 = new JButton("MOD");
        b3 = new JButton("DEL");
        b4 = new JButton("EXIT");
        b5 = new JButton("DISPLAY");
        b1.addActionListener(this);
        b2.addActionListener(this);
        b3.addActionListener(this);
        b4.addActionListener(this);
        b5.addActionListener(this);
        setLayout(new FlowLayout());
        add(b1);
        add(b2);
        add(b3);
        add(b5);
        add(b4);
        setSize(300, 300);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        String s = e.getActionCommand();
        if (s.equals("EXIT"))
            System.exit(0);
        else {
            if (s.equals("DISPLAY"))
                sd = new CustomerDisplay((JFrame) null, s);
            else
                sf = new CustomerForm((JFrame) null, s);
        }
    }

    public static void main(String[] args) {
        JCustomer a = new JCustomer();
    }
}

class CustomerDisplay extends JDialog implements ActionListener {
    ResultSet rs;
    JTable jt;
    DefaultTableModel dtm;
    JScrollPane jsp;
    String[][] arr = null;
    String[] chead = {"Customer ID", "Name", "Contact No", "City", "Address", "GST No"};
    JButton btn;

    CustomerDisplay(JFrame f, String action) {
        super(f, action);
        dtm = new DefaultTableModel(arr, chead);
        int i = 0;
        try {
            rs = DB.psdisplay.executeQuery();
            while (rs.next()) {
                dtm.insertRow(i, new String[]{"" + rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6)});
                i++;
            }
            jt = new JTable(dtm);
            jsp = new JScrollPane(jt);
            btn = new JButton("Print");
            btn.addActionListener(this);
            setLayout(new FlowLayout());
            jsp.setBounds(10, 10, 280, 300);
            btn.setBounds(320, 320, 80, 20);
            add(jsp);
            add(btn);
        } catch (Exception e1) {
            e1.printStackTrace();
        }
        setSize(600, 300);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        try {
            jt.print();
        } catch (Exception e1) {
            e1.printStackTrace();
        }
    }
}
