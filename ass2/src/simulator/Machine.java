package simulator;

import java.io.IOException;
import java.io.Reader;

import loader.Utils;
import simulator.devices.*;


public class Machine {
    private Register a,x,l,b,s,t,pc,sw;
    private double f;//floating point operacije 6
    private final Register[] registri;
    private Device[] devices;
    private Pomnilnik memory;
    private String progName;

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
        devices=new Device[256];
        devices[0]=new InputDevice(System.in);
        devices[1]=new OutputDevice(System.out);
        devices[2]=new OutputDevice(System.err);
        for (int i=3; i<devices.length; i++) {
            devices[i]=new FileDevice(String.format("%02X.dev",i));
        }
        memory=new Pomnilnik();

    }

    public int getReg(int reg) {return registri[reg].getValue();}
    public void setReg(int reg, int val) {registri[reg].set(val);}
    
    //vsi getterji in setterji za registreˇˇˇˇˇˇ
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
    //^^^^^^^^

    public Device getDevice(int num) {return devices[num];}
    public void setDevice(int num, Device device) {devices[num]=device;}

    public String getProgName() {return this.progName;}

    public boolean loadSection(Reader r) {
        try {
            String tip=Utils.readString(r, 1);//H
            if (!tip.equals("H")) return false;
            progName=Utils.readString(r, 6);//ime programa
            int zacetek=Utils.readWord(r);
            int dolzina=Utils.readWord(r);

            while (true) {
                tip=Utils.readString(r, 1);
                switch (tip) {
                    case "E" -> {
                        setPC(Utils.readWord(r));
                        return true;
                    }
                    case "T" -> {
                        int trenutniCodeAddress=Utils.readWord(r);
                        int len=Utils.readByte(r);
                        if (trenutniCodeAddress<zacetek || trenutniCodeAddress+len>zacetek+dolzina) return false;
                        for (int i=0; i<len; i++) {
                            memory.setByte(trenutniCodeAddress++, Utils.readByte(r));
                        }
                    }
                    case "M","R","D" -> Utils.skipLine(r);
                    case "\n", "\r" -> {}
                    default -> {System.err.println("Neznan zapis: "+tip); return false;}
                }
            }


        }  catch (IOException | NumberFormatException e) {
            System.err.println("Napaka pri nalaganju: "+e.getMessage());
            return false;
            //tukaj ujamemo IOexception zato ga ne rabimo potem vržt pri dekalraciji funkcije
            //moramo pa ujeti numberformat ker ga vrže parseInt, ampak ker je 
            //unchecked ga mi nerabimo eksplicitno throwati pri Utils funkcijah
            //ujeti ga je potrebno ce ne se program sesuje
        }  
            
    }

    //problem handlingˇˇˇˇˇˇˇ
    public void notImplemented(String mnemonic) {
        System.err.println("Ukaz ni implementiran "+mnemonic);
    }

    public void invalidOpcode(int opcode) {
        System.err.println(String.format("Neveljavna operacijska koda: 0x%02X",opcode));
    }

    public void invalidAddressing() {
        System.err.println("Neveljavno naslavljanje");
    }
    //^^^^^^^^^^^^^^

    public int fetch() {
        int tmp=getPC();
        setPC(tmp+1);
        return memory.getByte(tmp);
    }

    public void execute() {
        int opcode=fetch();
        if (execF1(opcode)) return;
        int operands=fetch();
        if (execF2(opcode, operands)) return;
        int ni=opcode & 0x03;
        if (execSICF3F4(opcode, ni, operands)) return;
        invalidOpcode(opcode);
    }

    public boolean execF1(int opcode) {
        return false;
    }

    public boolean execF2(int opcode, int operand) {
        return false;
    }

    public boolean execSICF3F4(int opcode, int ni, int operand) {
        return false;
    }
}