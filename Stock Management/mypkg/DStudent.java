package mypkg;
import java.io.*;
import mypkg.Util;
public class DStudent 
{
    int rno;
    String nm;
    double mrk;
    boolean state;
    public DStudent()
    {
        rno=0;
        mrk=0.0;
        nm=new String();
        state=true;
    }
    public String toString()
    {
        String s="Roll no:"+rno+"\nName:"+nm+"\nMark:"+mrk+"\nState:"+state;
        return s;
    }
    public void display()
    {
        Util.display(toString());
    }
    public void setData(int n)
    {
        rno=n;
        nm=Util.sInput("Name:");
        mrk=Util.dInput("Mark:");
        state=true;
    }
    public int getNo()
    {
        return rno;
    }
    public String getName()
    {
        return nm;
    }
    public double getMark()
    {
        return mrk;
    }
    public boolean getState()
    {
        return state;
    }
    public void delete()
    {
        state=false;
    }
 
}
