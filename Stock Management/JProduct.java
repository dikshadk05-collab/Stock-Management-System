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
    static PreparedStatement psp; //search product
    static PreparedStatement psc; //search category
    static PreparedStatement psdisplay;
    static ResultSet rsp;
    static ResultSet rsc;
    static int no, id,quant;
    static Float mrp;
    static String nm, cnm;
    
    static {
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3307/stockmanagement", "root", "");
            psi = con.prepareStatement("insert into product values(?,?,?,?,?)");
            psm = con.prepareStatement("update product set product_name=?, cid=?, quantity=?, mrp=? where product_id=?");
            psd = con.prepareStatement("delete from product where product_id=?");
            psp = con.prepareStatement("select * from product where product_id=?");
            psc = con.prepareStatement("select * from category where cid=?");
            psdisplay = con.prepareStatement("select a.product_id, a.product_name, a.cid, b.cnm, a.quantity, a.mrp from product a, category b where a.cid=b.cid");
        } catch (Exception e) {
            
        }
    }

    static void update(int a, String b, int c,int d,Float e) {
        no = a;
        nm = b;
        id = c;
	quant=d;
	mrp=e;
    }

    static void add(int quant, float mrp) {
        try {
            psi.setInt(1, no);
            psi.setString(2, nm);
            psi.setInt(3, id);
            psi.setInt(4, quant); 
            psi.setFloat(5, mrp); 
            psi.executeUpdate();
            System.out.println("Row inserted");
        } catch (Exception e) {
            
        }
    }

    static void mod(int quant, float mrp) {
        try {
            psm.setString(1, nm);
            psm.setInt(2, id);
            psm.setInt(3, no); 
            psm.setInt(4, quant);
            psm.setFloat(5, mrp);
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

    static boolean psearch(int n) {
        boolean result = false;
        try {
            psp.setInt(1, n);
            rsp = psp.executeQuery();
            result = rsp.next();
        } catch (Exception e) {
          System.out.println("Error serach");
        }
        return result;
    }

    static boolean csearch(int n) {
        boolean result = false;
        try {
            psc.setInt(1, n);
            rsc = psc.executeQuery();
            result = rsc.next();
        } catch (Exception e) {
            System.out.println("Error csearch");
        }
        return result;
    }
}

class ProductForm extends JDialog implements ActionListener, FocusListener 
{
    int no, id,quant;
    Float mrp;
    String name, cname, action;
    JLabel l1, l2, l3, l4, l5, l6;
    JTextField t1, t2, t3, t4, t5,t6;
    JButton b1, b2;
    ResultSet rs;
    
    ProductForm(JFrame f, String action) {
        super(f, action);
        this.action = action;
        l1 = new JLabel("Product ID:");
        l2 = new JLabel("Product Name:");
        l3 = new JLabel("Category ID:");
        l4 = new JLabel("Category Name:");
        l5 = new JLabel("Quantity:");
        l6 = new JLabel("MRP:");
        t1 = new JTextField(10);
        t2 = new JTextField(20);
        t3 = new JTextField(10);
        t4 = new JTextField(20);
        t5 = new JTextField(10);
	    t6 = new JTextField(20);
        t4.setEditable(false);
        t1.addFocusListener(this);
        t3.addFocusListener(this);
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
        quant=Integer.parseInt(t5.getText());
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
            boolean result = DB.psearch(no);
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
                    no=DB.rsp.getInt(1);
                    name = DB.rsp.getString(2);
                    id = DB.rsp.getInt(3);
		    quant=DB.rsp.getInt(4);
                    mrp=DB.rsp.getFloat(5);
                    if (result == false) {
                        t1.requestFocus();
                        return;
                    }
                    result = DB.csearch(id);
                    cname = DB.rsc.getString(2);
		    
                    t2.setText(name);
                    t3.setText("" + id);
                    t4.setText(cname);
                    t5.setText(""+quant);
		    t6.setText(""+mrp);
                    if (action.equals("DEL")) {
                        t2.setEditable(false);
                        t3.setEditable(false);
                        t5.setEditable(false);
                    }
                } catch (Exception e3) {
                  System.out.println("Error 3");
                    
                }
            }
            b1.setEnabled(true);
        } 
        else 
        {
            try 
            {
                id = Integer.parseInt(t3.getText());
            } catch (Exception e4) {
                t3.requestFocus();
                return;
            }
            boolean rstate = DB.csearch(id);
            if (rstate == false) {
                t3.requestFocus();
                return;
            } else 
            {
                try {
                    cname = DB.rsc.getString(2);
                    t4.setText(cname);
                    b1.setEnabled(true);
                } catch (Exception e4) {}
            }
        }
    }

    public void update() 
   {
        name = t2.getText();
        int quant = Integer.parseInt(t5.getText()); 
        float mrp = Float.parseFloat(t6.getText()); 
        DB.no = no;
        DB.nm = name;
        DB.cnm = cname;
        DB.id = id;
        DB.quant=quant;
	DB.mrp=mrp;
        if (action.equals("ADD"))
            DB.add(quant,mrp);
        if (action.equals("MOD"))
            DB.mod(quant,mrp);
        if (action.equals("DEL"))
            DB.del();
    }
}

public class JProduct extends JFrame implements ActionListener {
    ProductForm sf;
    ProductDisplay sd;
    JButton b1, b2, b3, b4, b5;

    JProduct() {
        super("Product Record");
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
                sd = new ProductDisplay((JFrame) null, s);
            else
                sf = new ProductForm((JFrame) null, s);
        }
    }

    public static void main(String[] args) {
        JProduct a = new JProduct();
    }
}

class ProductDisplay extends JDialog implements ActionListener {
    ResultSet rs;
    JTable jt;
    DefaultTableModel dtm;
    JScrollPane jsp;
    String[][] arr = null;
    String[] chead = {"Product ID", "Product Name", "Category ID", "Category Name", "Quantity", "MRP"};
    JButton btn;

    ProductDisplay(JFrame f, String action) {
        super(f, action);
        dtm = new DefaultTableModel(arr, chead);
        int i = 0;
        try {
            rs = DB.psdisplay.executeQuery();
            while (rs.next()) {
                dtm.insertRow(i, new String[]{"" + rs.getInt(1), rs.getString(2), "" + rs.getInt(3), rs.getString(4), "" + rs.getInt(5), "" + rs.getFloat(6)});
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
        } catch (Exception e1) {}
        setSize(600, 300);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) 
    {
        try {
            jt.print();
        } catch (Exception e1) {
            
        }
    }
}
