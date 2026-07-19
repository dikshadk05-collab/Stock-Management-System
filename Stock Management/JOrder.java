import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
class DB
{
    static Connection con;
    static PreparedStatement psi;
    static PreparedStatement psm;
    static PreparedStatement psd;
    static PreparedStatement pso;
    static PreparedStatement psp;
    static PreparedStatement psc;
    static PreparedStatement psdisplay;
    static ResultSet rso;
    static ResultSet rsp;
    static ResultSet rsc;
    static int no,id,pid,tamount,quantity,mrp,cid,batchno;
    static float cgst1,sgst1;
    static float cgst,sgst;
    static Date date,expirydate;
    static String pname;
    static String cname,city,address ,contactNo,gstNo;
    public static Object rst;
    static
    {
        try
        {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3307/stockmanagement", "root", "");
            psi = con.prepareStatement("insert into orders values(?,?,?,?,?,?,?)");
            psm = con.prepareStatement("update orders set date=?, product_id=?, id=?,total_amount=?,cgst=?,sgst=? where bill_no=?");
            psd = con.prepareStatement("delete from orders where bill_no=?");
            pso = con.prepareStatement("select * from orders where bill_no=?");
            psp = con.prepareStatement("select * from product where product_id=?");
            psc = con.prepareStatement("select * from customer where id=?");
            psdisplay = con.prepareStatement("select a.bill_no,a.date,a.product_id,b.product_name,b.batch_no,b.cid,b.expiry_date,b.quantity,b.cgst,b.sgst,b.mrp,a.id,c.name,c.contact_no,c.city,c.address,c.gst_no,a.total_amount,a.cgst,a.sgst from orders a,product b,customer c where a.product_id=b.product_id and a.id=c.id");
        }
        catch(Exception e){}
    }
    static void update(int a,Date b,int c,int d,int e,float f,float g)
    {
        no=a;
        date=b;
        pid=c;
        id=d;
        tamount=e;
        cgst1=f;
        sgst1=g;
    }
    static void add()
    {
        try
        {
                psi.setInt(1,no);
                psi.setDate(2,new java.sql.Date(date.getTime()));
                psi.setInt(3,pid);
                psi.setInt(4,id);
                psi.setInt(5,tamount);
                psi.setFloat(6, cgst1);
                psi.setFloat(7, sgst1);
                psi.executeUpdate();
                
                System.out.println("Row inserted");
                int option=JOptionPane.showConfirmDialog(null,"Do you want to continue adding products to this bill?","Continue?",JOptionPane.YES_NO_OPTION);
                if(option==JOptionPane.YES_OPTION)
                {
                    Order.t3.setText("");
                    Order.t3.requestFocus();
                    psi.setInt(1,no);
                    psi.setDate(2,new java.sql.Date(date.getTime()));
                    psi.setInt(3,pid);
                    psi.setInt(4,id);
                    psi.setInt(5,tamount);
                    psi.setFloat(6, cgst1);
                    psi.setFloat(7, sgst1);
                    psi.executeUpdate();
                }
                else
                {
                    JOptionPane.showMessageDialog(null, "Bill Complete");
                }
                
        }
        catch(Exception e){}
    }
    static void mod()
    {
            try
            {
                psm.setDate(1,new java.sql.Date(date.getTime()));
                psm.setInt(2,pid);
                psm.setInt(3,id);
                psm.setInt(4,tamount);
                psm.setFloat(5, cgst1);
                psm.setFloat(6, sgst1);
                psm.setInt(7,no);
                psm.executeUpdate();
                System.out.println("Row Modified");
            }
            catch(Exception e){}
    }
    static void del()
    {
            try
            {
                psd.setInt(1, no);
                psd.executeUpdate();
                System.out.println("Row deleted");
            } catch (Exception e) 
            {
                System.out.println("Error del");
            }
    }
    static boolean osearch(int n)
    {
           boolean result=false;
           try
           {
            pso.setInt(1,n);
            rso=pso.executeQuery();
            result=rso.next();
           }
           catch(Exception e){}
           return result; 
    }
    static boolean psearch(int n)
    {
            boolean result1=false;
            try 
            {
                psp.setInt(1,n);
                rsp=psp.executeQuery();
                result1=rsp.next();
		
            }
             catch (Exception e1) 
             {
               System.out.println("Product Search Error"+e1);
             }
              return result1; 
    }
    static boolean csearch(int n)
    {
            boolean result2=false;
            try
            {
                psc.setInt(1, n);
                rsc = psc.executeQuery();
                result2 = rsc.next();
		
            }
            catch (Exception e2){System.out.println("Customer Search Error"+e2);}
            return result2;
    }
    
}
class Order extends JDialog implements ActionListener, FocusListener 
{
    int no,id,pid,tamount,quantity,mrp,cid,batchno;
    Date date,expirydate;
    float cgst1,sgst1;
    float cgst,sgst;
    String pname,cname,city,address,contactNo,gstNo,action;
    JLabel l1 ,l2 ,l3,l4,l5,l6,l7,l8,l9,l10,l11,l12,l13,l14,l15,l16,l17,l18,l19,l20;
    JTextField t1,t2,t4,t5,t6,t7,t8,t9,t10,t11,t12,t13,t14,t15,t16,t17,t18,t19,t20;
    public static JTextField t3;
    JButton b1,b2;
    ResultSet rs;
    Order(JFrame f,String action)
    {
        super(f,action);
        this.action=action;             
        l1 =new JLabel("Bill No:");
        l2 = new JLabel("Date:");
        l3 = new JLabel("Product Id:");
        l4 = new JLabel("Product Name:");
        l5 = new JLabel("Batch No:");
        l6 = new JLabel("Category Id:");
        l7 = new JLabel("Expiry Date:");
        l8 = new JLabel("In Stock Quantity:");
        l9 = new JLabel("CGST:");
        l10 = new JLabel("SGST:");
        l11 = new JLabel("MRP:");
        l12 = new JLabel("Customer Id:");
        l13 = new JLabel("Customer Name:");
        l14 = new JLabel("Contact No:");
        l15 = new JLabel("City:");
        l16 = new JLabel("Address:");
        l17 = new JLabel("GSTNo:");
        l18 = new JLabel("Total Amount:");
        l19 = new JLabel("CGST:");
        l20 = new JLabel("SGST:");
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
        t14 = new JTextField(20);
        t15= new JTextField(10);
        t16 = new JTextField(20);
        t17 = new JTextField(10);
        t18 = new JTextField(20);
        t19 = new JTextField(10);
        t20 = new JTextField(20);
        t4.setEditable(false);
        t5.setEditable(false);
        t6.setEditable(false);
        t7.setEditable(false);
        t8.setEditable(false);
        t9.setEditable(false);
        t10.setEditable(false);
        t11.setEditable(false);
        t13.setEditable(false);
        t14.setEditable(false);
        t15.setEditable(false);
        t16.setEditable(false); 
        t17.setEditable(false); 
        t1.addFocusListener(this);               
        t3.addFocusListener(this);
        t12.addFocusListener(this);
        b1 = new JButton(action);
        b2 = new JButton("back");
        b1.addActionListener(this);
        b2.addActionListener(this);
        setLayout(new GridLayout(21, 2, 5, 5));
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
        add(l20);
        add(t20);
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
            if (b == b2) 
            {              
               setVisible(false);
            } 
            else 
            {
               update();
            }
        }
        catch(Exception e5)
    	{
	     	System.out.println("Error action performed"+e5);
            e5.printStackTrace();
	 }
    }
    public void focusGained(FocusEvent e) 
    {
        JTextField t = (JTextField)e.getSource();
        if (t == t1)
            b1.setEnabled(false);
        t2.setEditable(true);
        t3.setEditable(true);
        t12.setEditable(true);
    }
    public void focusLost(FocusEvent e)
    {
        JTextField t=(JTextField)e.getSource();
        if (t == t1)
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
            boolean result = DB.osearch(no);
            if (result==false)
            {
                if (action.equals("ADD"))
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
                    no=DB.rso.getInt(1);
                    date=DB.rso.getDate(2);
                    pid=DB.rso.getInt(3);
                    id=DB.rso.getInt(4);
                    tamount=DB.rso.getInt(5);
                    cgst1=DB.rso.getFloat(6);
                    sgst1=DB.rso.getFloat(7);
                    if(result==false)
                    {
                        t1.requestFocus();
                        return;
                    }
                    t2.setText(""+date);
                    t3.setText(""+pid);
                    t9.setText(""+id);
                    t18.setText(""+tamount);
                    t19.setText(""+cgst1);
                    t20.setText(""+sgst1);
                    if (action.equals("DEL"))
                    {
                        t2.setEditable(false);
                        t3.setEditable(false);
                        t10.setEditable(false);
                    }
                }
                catch(Exception e5){}
            }
            b1.setEnabled(true);
        }

        if(t==t3)	
		{
		    try
		    {
			if(t3.getText().equals(""))
			{
				return;
			}
			pid=Integer.parseInt(t3.getText());
			boolean result1=DB.psearch(pid);
           		System.out.println("Record Found"+result1);
			if(result1==false)
			{
				t3.requestFocus();
				return;
			}
			pname=DB.rsp.getString(2);
            batchno=DB.rsp.getInt(3);
            cid=DB.rsp.getInt(4);
            expirydate=DB.rsp.getDate(5);
			quantity=DB.rsp.getInt(6);
			cgst=DB.rsp.getFloat(7);
			sgst=DB.rsp.getFloat(8);
			mrp=DB.rsp.getInt(9);
			t4.setText(pname);
            t5.setText(""+batchno);
            t6.setText(""+cid);
            t7.setText(""+expirydate);
			t8.setText(""+quantity);
			t9.setText(""+cgst);
			t10.setText(""+sgst);
			t11.setText(""+mrp);
		    }
		    catch(Exception e6){}
	   	}
		if(t==t12)
		{
		   try
		   {
			   if(t12.getText().equals(""))
			   {
				  return;
			   }
			   id=Integer.parseInt(t12.getText());
			   boolean result2=DB.csearch(id);
               		   System.out.println("Record found"+result2);
			   if(result2==false)
			   {
				  t11.requestFocus();
				  return;
			   }
			   cname=DB.rsc.getString(2);
               contactNo=DB.rsc.getString(3);
                           city=DB.rsc.getString(4);
                           address=DB.rsc.getString(5);
                           gstNo=DB.rsc.getString(6);
                      	   t13.setText(cname);
                	   t14.setText(contactNo);
                	   t15.setText(city);
                	   t16.setText(address);
                	   t17.setText(gstNo);
		    }
		    catch(Exception e7){}
		
        }

    }
    public void update()
    {
	try
       {
         SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");
	        date=sdf.parse(t2.getText());
	 java.sql.Date sqlDate = new java.sql.Date(date.getTime());
	 System.out.println(""+date);
          pid=Integer.parseInt(t3.getText());
          pname=t4.getText();
          batchno=Integer.parseInt(t5.getText());
          cid=Integer.parseInt(t6.getText());
          SimpleDateFormat sdf1=new SimpleDateFormat("yyyy-MM-dd");
          expirydate=sdf1.parse(t7.getText());
          java.sql.Date sqlDate1 = new java.sql.Date(expirydate.getTime());
          quantity=Integer.parseInt(t8.getText());
          cgst=Float.parseFloat(t9.getText());
          sgst=Float.parseFloat(t10.getText());
           mrp=Integer.parseInt(t11.getText());
          id=Integer.parseInt(t12.getText());
          cname=t13.getText();
          contactNo=t14.getText();
          city=t15.getText();
          address=t16.getText();
          gstNo=t17.getText();
          tamount=Integer.parseInt(t18.getText());
          cgst1=Float.parseFloat(t19.getText());
          sgst1=Float.parseFloat(t20.getText());
          DB.no=no;
          DB.date=date;
          DB.pid=pid;
          DB.pname=pname;
          DB.batchno=batchno;
          DB.cid=cid;
          DB.expirydate=expirydate;
          DB.quantity=quantity;
          DB.cgst=cgst;
          DB.sgst=sgst;
          DB.mrp=mrp;
          DB.id=id;
          DB.cname=cname;
          DB.contactNo=contactNo;
          DB.city=city;
          DB.address=address;
          DB.gstNo=gstNo;
          DB.tamount=tamount;
          DB.cgst1=cgst1;
          DB.sgst1=sgst1;
          if(action.equals("ADD"))
              DB.add();
          if(action.equals("MOD"))
              DB.mod();
          if(action.equals("DEL"))
              DB.del();
	}
	catch(Exception e){System.out.println(""+e);}
      }   
}
public class JOrder extends JFrame implements ActionListener
{
    Order of;
    OrderDisplay odis;
    JButton b1,b2,b3,b4,b5;
    JOrder()
    {
        super("Order Record:");
        b1 = new JButton("ADD");
        b2= new JButton("MOD");
        b3=new JButton("DEL");
        b4=new JButton("EXIT");
        b5=new JButton("DISPLAY");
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
    public void actionPerformed(ActionEvent e) 
    {
        String s = e.getActionCommand();
        if (s.equals("EXIT"))
            System.exit(0);
        else 
        {
            if (s.equals("DISPLAY"))
                odis=new OrderDisplay((JFrame)null, s);
            else
                of = new Order((JFrame) null, s);
        }
    }
    public static void main(String[] args) {
        JOrder a = new JOrder();
    }
}
class OrderDisplay extends JDialog implements ActionListener
{
    ResultSet rs;
    JTable jt;
    DefaultTableModel dtm;
    JScrollPane jsp;
    String[][]arr=null;
    String []chead ={"Bill No","Date","Product ID ","Product Name","Batch No","Category ID","Expiry Date","InStock Quantity","CGST","SGST","MRP","Customer ID","Customer Name","Contact No","City","Address","gst No","Total Amount","CGST","SGST"};
    JButton btn;
    OrderDisplay(JFrame f,String action)
    {
        super(f,action);
        dtm=new DefaultTableModel(arr,chead);
        int i=0;
        try
        {
            rs=DB.psdisplay.executeQuery();
            while(rs.next())
            {
                dtm.insertRow(i, new String[]{""+rs.getInt(1),rs.getString(2),""+rs.getInt(3),""+rs.getInt(4),rs.getString(5),""+rs.getInt(6),rs.getString(7),""+rs.getInt(8),""+rs.getFloat(9),""+rs.getFloat(10),""+rs.getInt(11),""+rs.getInt(12),rs.getString(13),rs.getString(14),rs.getString(15),rs.getString(16),rs.getString(17),""+rs.getInt(18),""+rs.getFloat(19),""+rs.getFloat(20)});
                i++;
            }
            jt= new JTable(dtm);
            jsp=new JScrollPane(jt);
            btn=new JButton("Print");
            btn.addActionListener(this);
            setLayout(new FlowLayout());
            jsp.setBounds(10,10,280,300);
            btn.setBounds(320,320,80,20);
            add(jsp);
            add(btn);
        }
        catch(Exception e){
            e.printStackTrace();
            System.out.println("Error Display"+e);
        }
        setSize(600,300);
        setVisible(true);
    }
    public void actionPerformed(ActionEvent e)
    {
        try
        {
            jt.print();
        }
        catch(Exception e1){}
    }
}
