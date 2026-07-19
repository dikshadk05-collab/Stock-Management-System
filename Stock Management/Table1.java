import java.lang.Thread.State;
import java.sql.*;
public class Table1 
{
    public static void main(String [] args)
    {
        try
        {
            Connection con=DriverManager.getConnection("jdbc:mysql://localhost:3307/stockmanagement","root", "");
            Statement st=con.createStatement();
            String sql="create table Category(CID int PRIMARY KEY,CNM varchar(50))";
            st.executeUpdate(sql);
            System.out.println("Created Table");
        }
        catch(Exception e)
        {
            System.out.println(""+e);
        }
    }
}
