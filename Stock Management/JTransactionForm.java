import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Date;
import java.text.SimpleDateFormat;
class DB  
{
    static Connection con;
    static PreparedStatement psi; //insert query
    static PreparedStatement psm; //modify row;
    static PreparedStatement psd; //deletion
    static PreparedStatement pso2; //search transaction
    static PreparedStatement pso;
    static PreparedStatement psp;
    static PreparedStatement psdisplay;
    static ResultSet rso;
    static ResultSet rso2;
    static ResultSet rsp;
    static int no, pid1,quantity,mrp,quant,id,tamount,pid2,batchno;
    static Float rate,amount,cgst1,sgst1,cgst2,sgst2;
    static Date date,expiryDate;
    static String name,type;
    
    static {
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3307/stockmanagement", "root", "");
            psi = con.prepareStatement("insert into transaction values(?,?,?,?,?,?)");
            psm = con.prepareStatement("update transaction set product_id=?, quantity=?,rate=?,amount=?,type=? where bill_no=?");
            psd = con.prepareStatement("delete from transaction where bill_no=?");
            pso2 = con.prepareStatement("select * from transaction where bill_no=?");
	    pso = con.prepareStatement("select * from orders where bill_no=?");
	    psp = con.prepareStatement("select * from product where product_id=?");
            psdisplay = con.prepareStatement("select a.bill_no,b.date,b.product_id,b.id,b.total_amount,b.cgst,b.sgst,a.product_id,c.product_name,c.quantity,c.cgst,c.sgst,c.mrp,a.quantity,a.rate,a.amount,a.type from transaction a,orders b,product c where a.bill_no=b.bill_no and a.product_id=c.product_id");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void update(int a,int b ,int c,Float d,Float e,String f) 
  {
        no=a;
        pid1=b;
        quantity = c;
        rate = d;
        amount = e;
	type=f;
    }

    static void add() {
        try {
            psi.setInt(1, no);
            psi.setInt(2, pid1);
            psi.setInt(3, quantity);
            psi.setFloat(4, rate);
            psi.setFloat(5, amount);
	    psi.setString(6, type);
            psi.executeUpdate();
            System.out.println("Row inserted");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void mod() {
        try {
            psm.setInt(1, pid1);
            psm.setInt(2, quantity);
            psm.setFloat(3, rate);
            psm.setFloat(4, amount);
            psm.setInt(5, no);
	    psm.setString(6, type);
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
    
    static boolean osearch2(int n) {
        boolean result = false;
        try {
            pso2.setInt(1, n);
            rso2 = pso2.executeQuery();
            result = rso2.next();
        } catch (Exception e) {
            System.out.println("Error csearch");
        }
        return result;
    }
    
    static boolean osearch(int n) {
        boolean result = false;
        try {
            pso.setInt(1, n);
            rso = pso.executeQuery();
            result = rso.next();
        } catch (Exception e) {
            System.out.println("Error csearch");
        }
        return result;
    }
    
    static boolean psearch(int n) {
        boolean result = false;
        try {
            psp.setInt(1, n);
            rsp = psp.executeQuery();
            result = rsp.next();
        } catch (Exception e) {
            System.out.println("Error csearch");
        }
        return result;
    }
}

class TransactionForm extends JDialog implements ActionListener, FocusListener 
{
    int no,pid1,quantity,id,mrp,quant,pid2,tamount,batchno;
    String name,action,type;
    Float cgst1,sgst1,cgst2,sgst2,rate,amount;
    Date date,expiryDate;
    JLabel l1, l2, l3, l4, l5, l6,l7, l8, l9, l10, l11, l12,l13,l14,l15,l16,l17,l18,l19;
    JTextField t1, t2, t3, t4, t5, t6,t7, t8, t9, t10, t11, t12,t13,t14,t15,t16,t17,t18,t19;
    JButton b1, b2;
    ResultSet rs;
    Boolean result1,result2;
    TransactionForm(JFrame f, String action) {
        super(f, action);
        this.action = action;
        l1 = new JLabel("Bill no:");
        l2 = new JLabel("Date:");
        l3 = new JLabel("Product id:");
        l4 = new JLabel("Customer id:");
        l5 = new JLabel("Total Amount:");
        l6 = new JLabel("CGST:");
	l7 = new JLabel("SGST:");
	l8 = new JLabel("Product id:");
	l9 = new JLabel("Product Name:");
    l10 = new JLabel("Batch No:");
    l11 = new JLabel("Expiry Date:");
	l12 = new JLabel("In Stock Quantity:");
	l13 = new JLabel("CGST:");
	l14 = new JLabel("SGST:");
	l15 = new JLabel("MRP:");
	l16 = new JLabel("Ordered Quantity:");
	l17 = new JLabel("Rate:");
	l18 = new JLabel("Amount:");
	l19 = new JLabel("Type:");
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
        t11 = new JTextField(10);
        t12 = new JTextField(20);
        t13= new JTextField(10);
        t14= new JTextField(20);
        t15= new JTextField(10);
        t16= new JTextField(20);
	t17= new JTextField(10);
    t18= new JTextField(20);
	t19= new JTextField(10);
	t2.setEditable(false);
	t3.setEditable(false);
	t4.setEditable(false);
        t5.setEditable(false);
        t6.setEditable(false);
        t7.setEditable(false);
        t9.setEditable(false);
        t10.setEditable(false);
        t11.setEditable(false);
        t12.setEditable(false);
        t13.setEditable(false);
        t14.setEditable(false);
        t15.setEditable(false);
        t1.addFocusListener(this);
 	    t8.addFocusListener(this);
        b1 = new JButton(action);
        b2 = new JButton("back");
        b1.addActionListener(this);
        b2.addActionListener(this);
        setLayout(new GridLayout(20, 2, 5, 5));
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
	add(l7);
	add(t7);
        add(l8);
        add(t8);
        add(l9);
        add(t9);
        add(l10);
        add(t10);
        add(l11);
        add(t11);
        add(l12);
        add(t12);
        add(l13);
        add(t13);
        add(l14);	
        add(t14);
        add(l15);
        add(t15);
	add(l16);
        add(t16);
	add(l17);
        add(t17);
        add(l18);
        add(t18);
	add(l19);
        add(t19);
        add(b1);
        add(b2);
        setSize(500, 600);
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
        catch(Exception e5){System.out.println("Error action performed");e5.printStackTrace();}
    }

    public void focusGained(FocusEvent e) 
    {
        JTextField t = (JTextField) e.getSource();
        if (t == t1)
            b1.setEnabled(false);
        t1.setEditable(true);
        t8.setEditable(true);
    }

    public void focusLost(FocusEvent e) 
   {
        JTextField t = (JTextField) e.getSource();
        if(t == t1)
        {
            try 
            {
                no = Integer.parseInt(t1.getText());
            } 
            catch (Exception e1) 
            {
                t1.requestFocus();
                return;
            }
            System.out.println("Bill No: " + no);
            boolean result = DB.osearch2(no);
            System.out.println("Result found"+result);
            if (result == false) 
            {
                if(action.equals("ADD"))
                     ;
                else
                {
                    t1.requestFocus();
                    return;
                }
            } 
            else 
            {
                if (action.equals("ADD")) 
                {
                    t1.requestFocus();
                    return;
                }
                try 
                {
                    no=DB.rso2.getInt(1);
                    pid2=DB.rso2.getInt(2);
                    quantity=DB.rso2.getInt(3);
                    rate=DB.rso2.getFloat(4);
                    amount=DB.rso2.getFloat(5);
		            type=DB.rso2.getString(6);
                    if(result==false)
                    {
                        t1.requestFocus();
                        return;
                    }
                    t3.setText(""+pid2);
                    t14.setText(""+quantity);
                    t15.setText(""+rate);
                    t16.setText(""+amount);
		    t17.setText(""+type);
                    if (action.equals("DEL"))
                    {
                        t2.setEditable(false);
                        t8.setEditable(false);
                        t14.setEditable(false);
                        t15.setEditable(false);
                        t16.setEditable(false);
			t17.setEditable(false);
                    }
                } 
                catch (Exception e3) 
                {
                    System.out.println("Error fetching order details: " + e3);
                }
            }
            b1.setEnabled(true);
        }
        if(t==t1)
        {
            try
            {
                if(t1.getText().equals(""))
                {
                    return;
                }
                no=Integer.parseInt(t1.getText());
                boolean result1=DB.osearch(no);
                System.out.println("Record Found"+result1);
                if(result1==false)
                {
                    t1.requestFocus();
                    return;
                }
                date=DB.rso.getDate(2);
                pid1=DB.rso.getInt(3);
                id=DB.rso.getInt(4);
                tamount=DB.rso.getInt(5);
                cgst2=DB.rso.getFloat(6);
                sgst2=DB.rso.getFloat(7);
                t2.setText(""+date);
                t3.setText(""+pid1);
                t4.setText(""+id);
                t5.setText(""+tamount);
                t6.setText(""+cgst2);
                t7.setText(""+sgst2);
            }
            catch(Exception e5){}
        }
        if(t == t8)
        {
            try 
            {
                pid1 = Integer.parseInt(t8.getText());
            } 
            catch (Exception e4) 
            {
                t8.requestFocus();
                return;
            }
            boolean result = DB.psearch(pid1);
            if (result == false) 
            {
                t8.requestFocus();
                return;
            } 
            else 
            {
                try 
                {
                    name = DB.rsp.getString(2);
                    batchno=DB.rsp.getInt(3);
                    expiryDate=DB.rsp.getDate(5);
                    quant = DB.rsp.getInt(6);
                    cgst1 = DB.rsp.getFloat(7);
                    sgst1 = DB.rsp.getFloat(8);
                    mrp = DB.rsp.getInt(9);
        
                    t9.setText(name);
                    t10.setText(""+batchno);
                    t11.setText(""+expiryDate);
                    t12.setText("" + quant);
                    t13.setText("" + cgst1);
                    t14.setText("" + sgst1);
                    t15.setText("" + mrp);
        
                    b1.setEnabled(true);
                } 
                catch (Exception e5) 
                {
                    System.out.println("Error fetching product details: " + e5);
                }
            }
        }
        
    }

    public void update() 
    {
        try {
          Date date = new SimpleDateFormat("yyyy-MM-dd").parse(t2.getText());  
        
         int pid2=Integer.parseInt(t3.getText());
         int id=Integer.parseInt(t4.getText());
         int tamount=Integer.parseInt(t5.getText());
         Float cgst2=Float.parseFloat(t6.getText());
        Float sgst2=Float.parseFloat(t7.getText());
            pid1=Integer.parseInt(t8.getText());
        name=t9.getText();
        batchno=Integer.parseInt(t10.getText());
        expiryDate = new SimpleDateFormat("yyyy-MM-dd").parse(t11.getText());  
        int quant=Integer.parseInt(t12.getText());
        cgst1=Float.parseFloat(t13.getText());
        sgst1=Float.parseFloat(t14.getText());
        mrp=Integer.parseInt(t15.getText());
            quantity=Integer.parseInt(t16.getText());
        Float rate=Float.parseFloat(t17.getText());
        Float amount=Float.parseFloat(t18.getText());
	type=t19.getText();
            DB.no = no;
        DB.date=date;
        DB.pid2=pid2;
        DB.id=id;
        DB.tamount=tamount;
        DB.cgst2=cgst2;
        DB.sgst2=sgst2;
        DB.pid1=pid1;
        DB.name = name;
        DB.batchno=batchno;
        DB.expiryDate=expiryDate;
        DB.quant=quant;
        DB.cgst1=cgst1;
        DB.sgst1=sgst1;
        DB.mrp=mrp;
        DB.quantity=quantity;
        DB.rate=rate;
        DB.amount=amount;
	DB.type=type;
        if (action.equals("ADD"))
            DB.add();
        if (action.equals("MOD"))
            DB.mod();
        if (action.equals("DEL"))
            DB.del();
       } catch (Exception e) {}
    }
}

public class JTransactionForm extends JFrame implements ActionListener {
    TransactionForm sf;
    TransactionDisplay sd;
    JButton b1, b2, b3, b4, b5;

    JTransactionForm() {
        super("Item Record");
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
                sd = new TransactionDisplay((JFrame) null, s);
            else
                sf = new TransactionForm((JFrame) null, s);
        }
    }

    public static void main(String[] args) {
        JTransactionForm a = new JTransactionForm();
    }
}

class TransactionDisplay extends JDialog implements ActionListener {
    ResultSet rs;
    JTable jt;
    DefaultTableModel dtm;
    JScrollPane jsp;
    String[][] arr = null;
    String[] chead = {"Bill No", "Date", "Product Id", "Customer ID", "Total Amount", "CGST", "SGST", "Product ID", "Product Name","Batch No","Expiry Date", "In Stock Quantity", "CGST", "SGST", "MRP", "Order Quantity", "Rate", "Amount","Type"};
    JButton btn;

    TransactionDisplay(JFrame f, String action) {
        super(f, action);
        dtm = new DefaultTableModel(arr, chead);
        int i = 0;
        try {
            rs = DB.psdisplay.executeQuery();
            while (rs.next()) {
                dtm.insertRow(i, new String[]{"" + rs.getInt(1),""+ rs.getString(2),""+ rs.getInt(3),""+ rs.getInt(4),""+ rs.getInt(5),""+ rs.getFloat(6),""+ rs.getFloat(7),""+ rs.getInt(8),""+ rs.getInt(9),""+ rs.getString(10),""+ rs.getString(11),""+ rs.getInt(12),""+ rs.getFloat(13),""+ rs.getFloat(14),""+ rs.getInt(15),""+ rs.getInt(16),""+ rs.getFloat(17),""+ rs.getFloat(18)+rs.getString(19)});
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
