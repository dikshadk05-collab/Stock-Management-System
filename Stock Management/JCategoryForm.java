import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
class DB  
{
    static Connection con;
    static PreparedStatement psi;//insert query
    static PreparedStatement psm;//modify row;
    static PreparedStatement psd;//deletetion
    static PreparedStatement psc;//searhc category
    static PreparedStatement psdisplay;
    static ResultSet rsc;
    static int id;
    static String cnm;
    static
    {
      try
      {
        con= DriverManager.getConnection("jdbc:mysql://localhost:3307/stockmanagement", "root", "");
        psi=con.prepareStatement("INSERT INTO category VALUES (?,?)");
        psm=con.prepareStatement("UPDATE category SET cnm=? WHERE cid=?");
        psd=con.prepareStatement("DELETE FROM category WHERE cid=?");
        psc=con.prepareStatement("SELECT * FROM category WHERE cid=?");
        psdisplay=con.prepareStatement("SELECT * FROM category");
      }
      catch(Exception e)
      {System.out.println("Error DB"+e);}
    }
    static void update(int a,String b)
    {
       id=a;
       cnm=b;
    }
    static void add()
    {
        try
        {
            
            psi.setInt(1,id);
            psi.setString(2,cnm);
            psi.executeUpdate();
            System.out.println("Row inserted");
        }
        catch(Exception e)
        {
          System.out.println("Add error");
        }
    }
    static void mod()
    {
        try
        {
           
            psm.setString(1,cnm);
            psm.setInt(2,id);
            psm.executeUpdate();
            System.out.println("Row Modified");
        }
        catch(Exception e){System.out.println("Modify error");}
    }
    static void del()
    {
        try
        {
            psd.setInt(1,id);
            psd.executeUpdate();
            System.out.println("Row deleted");
        }
        catch(Exception e){System.out.println("Delete error");}
    }
    static boolean csearch(int i)
    {
        boolean result=false;
        try
        {
           psc.setInt(1,i);
           rsc=psc.executeQuery();
           result=rsc.next();
        }
        catch(Exception e){System.out.println("Search error");}
        return result;
    }
    
}
class CategoryForm extends JDialog implements ActionListener,FocusListener
{
    int id;
    String cnm,action;
    JLabel l1,l2;
    JTextField t1,t2,t3,t4;
    JButton b1,b2;
    ResultSet rs;
    CategoryForm(JFrame f,String action)
    {
        super(f,action);
        this.action=action;
        l1=new JLabel("Category ID:");
        l2=new JLabel("Category name:");
        t1=new JTextField(10);
        t2=new JTextField(20);
        t1.addFocusListener(this);
        b1=new JButton(action);
        b2=new JButton("back");
        b1.addActionListener(this);
        b2.addActionListener(this);
        setLayout(new GridLayout(5,2,5,5));
        add(l1);
        add(t1);
        add(l2);
        add(t2);
        add(b1);
        add(b2);
        setSize(400,400);
        setVisible(true);
    }
    public void actionPerformed(ActionEvent e)
    {
        JButton b=(JButton)e.getSource();
        if(b==b2)
           setVisible(false);
        else
           update();
    }
    public void focusGained(FocusEvent e)
    {
         JTextField t=(JTextField)e.getSource();
         if(t==t1)
            b1.setEnabled(false);
         t2.setEditable(true);
    }
    public void focusLost(FocusEvent e)
    {
        JTextField t=(JTextField)e.getSource();
        if(t==t1)//if focus Lost from id
        {
          try
          {
            id=Integer.parseInt(""+t1.getText());
          }           
          catch(Exception e1)
          {
            System.out.println("Error 1"+e1);
            t1.requestFocus();
            return;
          }
          boolean result=DB.csearch(id);
          if(result==false)//record not found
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
            if(action.equals("ADD"))
            {
                t1.requestFocus();
                return;
            }
            try
            {
                
                id=DB.rsc.getInt(1);
                cnm=DB.rsc.getString(2);
                
                if(result==false)
                {
                    t1.requestFocus();
                    return;
                }
                result=DB.csearch(id);
                cnm=DB.rsc.getString(2);
                t1.setText(""+id);
                t2.setText(cnm);
                
                if(action.equals("DEL"))
                {
                    t1.setEditable(false);
                    t2.setEditable(false);
                }
            }
            catch(Exception e3){}
          }
          b1.setEnabled(true);
        }
        
        else
        {
            try
            {
                id=Integer.parseInt(t1.getText());
            }
            catch(Exception e4){
                t1.requestFocus();
                return;
            }
            boolean rstate=DB.csearch(id);
            if(rstate==false)
            {
                t1.requestFocus();
                return;
            }
            else
            {
                try
                {
                cnm=DB.rsc.getString(2);
                t2.setText(cnm);
                b1.setEnabled(true);
                }
                catch(Exception e4){}
            }
        }
    }
    public void update()
    {
        DB.id=Integer.parseInt(t1.getText());
        DB.cnm=t2.getText();
       if(action.equals("ADD"))
           DB.add();
        if(action.equals("MOD"))
           DB.mod();
        if(action.equals("DEL"))
           DB.del();
    }
}
public class JCategoryForm extends JFrame implements ActionListener
{
    CategoryForm cf;
    CategoryDisplay cd;
    JButton b1,b2,b3,b4,b5;
    JCategoryForm()
    {
        super("Category Record");
        b1=new JButton("ADD");
        b2=new JButton("MOD");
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
        setSize(300,300);
        setVisible(true);
    }
    public void actionPerformed(ActionEvent e)
    {
        String s=e.getActionCommand();
        if(s.equals("EXIT"))
           System.exit(0);
        else
        {
            if(s.equals("DISPLAY"))
               cd=new CategoryDisplay((JFrame) null, s);
            else
               cf=new CategoryForm((JFrame) null, s);
        }
    }
    public static void main(String [] args)
    {
        JCategoryForm a=new JCategoryForm();
    }
}
class CategoryDisplay extends JDialog implements ActionListener
{
    ResultSet rs;
    JTable jt;
    DefaultTableModel dtm;
    JScrollPane jsp;
    String [][] arr=null;
    String [] chead={"Category id","Category Name"};
    JButton btn;
    CategoryDisplay(JFrame f,String action)
    {
       super(f,action);
       dtm=new DefaultTableModel(arr,chead);
       int i=0;
       try
       {
         rs=DB.psdisplay.executeQuery();
         while(rs.next())
         {
            dtm.insertRow(i, new String []{""+rs.getInt(1),rs.getString(2)});
            i++;
         }
         jt=new JTable(dtm);
         jsp=new JScrollPane(jt);
         btn=new JButton("Print");
         btn.addActionListener(this);
         setLayout(new FlowLayout());
         jsp.setBounds(10,10,280,300);
         btn.setBounds(320,320,80,20);
         add(jsp);
         add(btn);
       }
       catch(Exception e1){}
       setSize(600,300);
       setVisible(true);
    }
    public void actionPerformed(ActionEvent e)
    {
        try{
            jt.print();
        }
        catch(Exception e1){}

    }
}
