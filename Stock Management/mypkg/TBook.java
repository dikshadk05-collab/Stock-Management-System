package mypkg;
import mypkg.Util;
import java.io.*;
import mypkg.DataIO;
public class TBook implements Serializable,DataIO 
{
    int no;
    String nm;
    public TBook()
    {
        no=0;
        nm=new String();
    }
    public String toString()
    {
        String s="Book Data\n ID:"+no+"\nName:"+nm;
        return s;
    }
    public void display()
    {
        Util.display(toString());
    }
    public void setData(int n)
    {
        no=n;
        nm=Util.sInput("Book Name:");
    }
    public int getNo()
    {
        return no;
    }
    public String getName()
    {
        return nm;
    }
}
