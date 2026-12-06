package simulator;


public class Machine {
    private Register a,x,l,b,s,t,pc,sw;
    private Register f;
    

    public Machine() {
        a=new Register ("A",0);
        x=new Register ("X",1);
        l=new Register ("L",2);
        b=new Register ("B",3);
        s=new Register ("S",4);
        t=new Register ("T",5);
        pc=new Register ("PC",8);
        sw=new Register ("SW",9);
        f=new Register ("F",6);
    }

    public int getReg(int reg) {
        return 0;
    }

    public void setReg(int reg, int val) {
        
    } 
}