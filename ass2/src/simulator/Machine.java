package simulator;


public class Machine {
    private Register a,x,l,b,s,t,pc,sw;
    private double f;//floating point operacije 6
    private final Register[] registri;

    public Machine() {
        a=new Register ("A",0);
        x=new Register ("X",1);
        l=new Register ("L",2);
        b=new Register ("B",3);
        s=new Register ("S",4);
        t=new Register ("T",5);
        pc=new Register ("PC",8);
        sw=new Register ("SW",9);
        f=0.0;
        registri=new Register[]{a,x,l,b,s,t,null,null,pc,sw};
    }

    public int getReg(int reg) {return registri[reg].getValue();}
    public void setReg(int reg, int val) {registri[reg].set(val);}
    
    //vsi getterji in setterji ˇˇˇˇˇˇ
    public int getA() {return getReg(0);}
    public void setA(int val) {setReg(0, val);}
    public int getX() {return getReg(1);}
    public void setX(int val) {setReg(1, val);}
    public int getL() {return getReg(2);}
    public void setL(int val) {setReg(2, val);}
    public int getB() {return getReg(3);}
    public void setB(int val) {setReg(3, val);}
    public int getS() {return getReg(4);}
    public void setS(int val) {setReg(4, val);}
    public int getT() {return getReg(5);}
    public void setT(int val) {setReg(5, val);}
    public int getPC() {return getReg(8);}
    public void setPC(int val) {setReg(8, val);}
    public int getSW() {return getReg(9);}
    public void setSW(int val) {setReg(9, val);}

    public double getF() {return f;}
    public void setF(double val) {f=val;}
}