package simulator;

import java.io.IOException;
import java.io.Reader;
import java.util.Timer;
import java.util.TimerTask;
import java.util.List;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;

import loader.Utils;
import simulator.devices.*;


public class Machine {
    private Register a,x,l,b,s,t,pc,sw;
    private double f;//floating point operacije 6
    private final Register[] registri;
    private Device[] devices;
    private Pomnilnik memory;
    private String progName;

    private static final int LT=0x00;
    private static final int EQ=0x40;
    private static final int GT=0x80;

    private Timer timer;
    private int speed=1;

    //za undo 
    private record Stanje(int[] reg, double f, List<int[]> bajti) {}
    private final Deque<Stanje> zgodovina=new ArrayDeque<>();
    private static final int[] REG={0,1,2,3,4,5,8,9};

    

    public Machine() {
        a=new Register ();
        x=new Register ();
        l=new Register ();
        b=new Register ();
        s=new Register ();
        t=new Register ();
        pc=new Register ();
        sw=new Register ();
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

    //6-7 z leve
    public int getCC() {return getSW() & 0xC0;} 
    public void setCC(int value) {
        setSW((getSW() & ~0xC0) | value);//pobrises in nato nastavis
    }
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
    private void notImplemented(String mnemonic) {
        System.err.println("Ukaz ni implementiran "+mnemonic);
    }

    private void invalidOpcode(int opcode) {
        System.err.println(String.format("Neveljavna operacijska koda: 0x%02X",opcode));
    }

    private void invalidAddressing() {
        System.err.println("Neveljavno naslavljanje");
    }

    private void nonExistantSICCommand(String mnemonic) {
        System.err.println("SIC nima tega ukaza: "+mnemonic);
    }
    //^^^^^^^^^^^^^^

    private int fetch() {
        int tmp=getPC();
        setPC(tmp+1);
        return memory.getByte(tmp);
    }

    public void execute() {
        try {
            int opcode=fetch();
            if (execF1(opcode)) return;
            int operands=fetch();
            if (execF2(opcode, operands)) return;
            int ni=opcode & 0x03;
            if (execSICF3F4(opcode, ni, operands)) return;
            invalidOpcode(opcode);
        } catch (InvalidAddressException e) {
            System.err.println(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            //za registre izven ali pa v tabeli kjer je null
            System.err.println("Neveljaven register");
        }
    }

    private boolean execF1(int opcode) {
        switch (opcode) {
            case Opcode.FLOAT -> {doFloat(); return true;}
            case Opcode.FIX -> {doFix(); return true;}
            case Opcode.NORM -> {doNorm();return true;}
            case Opcode.SIO, Opcode.HIO, Opcode.TIO -> {
                notImplemented(Opcode.CODES.get(opcode));
                return true;
            }
            default-> {return false;}
        } 
    }

    private boolean execF2(int opcode, int operand) {
        int op1=(operand & 0xF0)>>4;
        int op2=(operand & 0x0F);
        switch (opcode) {
            case Opcode.ADDR -> {doAddr(op1,op2);return true;}
            case Opcode.SUBR -> {doSubr(op1,op2);return true;}
            case Opcode.MULR -> {doMulr(op1,op2);return true;}
            case Opcode.DIVR -> {doDivr(op1,op2);return true;}
            case Opcode.COMPR -> {doCompr(op1,op2);return true;}
            case Opcode.SHIFTL -> {doShiftl(op1,op2);return true;}
            case Opcode.SHIFTR -> {doShiftr(op1,op2);return true;}
            case Opcode.RMO -> {doRmo(op1,op2);return true;}
            case Opcode.SVC -> {notImplemented("SVC");return true;}
            case Opcode.CLEAR -> {doClear(op1);return true;}
            case Opcode.TIXR -> {doTixr(op1);return true;}
            default -> {return false;}
        }
    }

    private boolean execSICF3F4(int opcode, int ni, int secondFetch) {
        String type=null;
        int address=0;
        if (ni==0x0) {type="SIC";address=calculateAddress(secondFetch,"SIC");}
        else if (((secondFetch & 0x10)>>4)==0x01) {type="F4";address=calculateAddress(secondFetch,"F4");}
        else {type="F3";address=calculateAddress(secondFetch,"F3");}
        if (address==-1) {return true;}//napaka
        //pri F4 morata biti b in p 0 0
        if (type.equals("F4") && ((secondFetch & 0x60)>>5)!=0x00) {
            invalidAddressing(); return true;
        }
        //n i bitaˇˇˇˇˇˇˇˇˇˇˇˇˇ
        //pri immediate in posrednem indeksiranje ni mogoce
        if ((ni==0x1 || ni==0x2) && (secondFetch & 0x80)!=0) {invalidAddressing(); return true;}
        //ce je posredno opravimo en get ze prej da bo potem enako ko neposredno
        if (ni==0x2) {address=memory.getWord(address) & 0xFFFFF;}
        //stores and jumps ne morejo bit immediate
        switch (opcode & 0xFC) {
            case Opcode.STA, Opcode.STX, Opcode.STL, Opcode.STB, Opcode.STS, Opcode.STT,
                 Opcode.STCH, Opcode.STF, Opcode.STSW, Opcode.J, Opcode.JEQ, Opcode.JGT, Opcode.JLT,
                 Opcode.JSUB -> {
                if (ni==0x1) {invalidAddressing(); return true;}
            }
            default -> {}
        }
        //^^^^^^^^

        //klici wordOperand ali byteOperand, funkciji vrneta pravilen operand
        //based on ni bits
        switch (opcode & 0xFC) { // brez bitov n in i
            case Opcode.LDA -> {doLda(wordOperand(address, ni));}
            case Opcode.LDX -> {doLdx(wordOperand(address, ni));}
            case Opcode.LDL -> {doLdl(wordOperand(address, ni));}
            case Opcode.LDB -> {
                if (type.equals("SIC")) {nonExistantSICCommand(Opcode.CODES.get(opcode));return true;}
                doLdb(wordOperand(address, ni));
            }
            case Opcode.LDS -> {
                if (type.equals("SIC")) {nonExistantSICCommand(Opcode.CODES.get(opcode));return true;}
                doLds(wordOperand(address, ni));
            }
            case Opcode.LDT -> {
                if (type.equals("SIC")) {nonExistantSICCommand(Opcode.CODES.get(opcode));return true;}
                doLdt(wordOperand(address, ni));
            }
            case Opcode.LDCH -> {doLdch(byteOperand(address, ni));}
            case Opcode.STA -> {doSta(address);}
            case Opcode.STX -> {doStx(address);}
            case Opcode.STL -> {doStl(address);}
            case Opcode.STB -> {
                if (type.equals("SIC")) {nonExistantSICCommand(Opcode.CODES.get(opcode));return true;}
                doStb(address);
            }
            case Opcode.STS -> {
                if (type.equals("SIC")) {nonExistantSICCommand(Opcode.CODES.get(opcode));return true;}
                doSts(address);
            }
            case Opcode.STT -> {
                if (type.equals("SIC")) {nonExistantSICCommand(Opcode.CODES.get(opcode));return true;}
                doStt(address);
            }
            case Opcode.STCH -> {doStch(address);}
            case Opcode.STSW -> {doStsw(address);}
            case Opcode.ADD -> {doAdd(wordOperand(address, ni));}
            case Opcode.SUB -> {doSub(wordOperand(address, ni));}
            case Opcode.MUL -> {doMul(wordOperand(address, ni));}
            case Opcode.DIV -> {doDiv(wordOperand(address, ni));}
            case Opcode.AND -> {doAnd(wordOperand(address, ni));}
            case Opcode.OR -> {doOr(wordOperand(address, ni));}
            case Opcode.COMP -> {doComp(wordOperand(address, ni));}
            case Opcode.TIX -> {doTix(wordOperand(address, ni));}
            case Opcode.J -> {doJ(address);}
            case Opcode.JEQ -> {doJeq(address);}
            case Opcode.JGT -> {doJgt(address);}
            case Opcode.JLT -> {doJlt(address);}
            case Opcode.JSUB -> {doJsub(address);}
            case Opcode.RSUB -> {doRsub();}
            case Opcode.RD -> {doRd(byteOperand(address, ni));}
            case Opcode.WD -> {doWd(byteOperand(address, ni));}
            case Opcode.TD -> {doTd(byteOperand(address, ni));}
            case Opcode.LDF,Opcode.ADDF, Opcode.SUBF, Opcode.MULF, Opcode.DIVF,
                 Opcode.COMPF -> {
                    if (type.equals("SIC")) {nonExistantSICCommand(Opcode.CODES.get(opcode));return true;}
                    doFloatOp(opcode & 0xFC, floatOperand(address,ni));
                }
            case Opcode.STF -> {
                if (type.equals("SIC")) {nonExistantSICCommand(Opcode.CODES.get(opcode));return true;}
                memory.setFloat(address,getF());
            }
            case Opcode.LPS, Opcode.STI, Opcode.SSK -> {
                notImplemented(Opcode.CODES.get(opcode & 0xFC));
            }
            default -> {return false;}
        }
        return true;
    }

    //problem: če X=-3 je to 0xFFFFFD če zelis zamik za -3 na naslovu naprimer 0x1000
    //bo sum teh dveh vrednosti izven pomnilnika, & z masko resi ta problem
    //ti dobis pravo vrednost le za 2^24 preveliko, zato jo moras odrezati 
    //tako kot uporaba modula, naslovi so 20 bitni zato 5 F
    private int calculateAddress(int secondFetch, String type) {
        int thirdFetch=fetch();
        if (type.equals("SIC")) {
            int addr=((secondFetch & 0x7F)<<8) | thirdFetch;
            if ((secondFetch & 0x80)!=0) {addr+=getX();}
            return addr & 0xFFFFF; 
        }
        //UN najprej
        int tmp_bp=(secondFetch & 0x60)>>5;
        int tmp_x=(secondFetch & 0x80)>>7;
        int addr=0;
        //torej xbp 111 ali 011, neveljavno
        if (tmp_bp==0x03) {invalidAddressing(); return -1;}
        else if (tmp_bp==0x01) {addr+=getPC();}
        else if (tmp_bp==0x02) {addr+=getB();}
        //pristej x ce je set
        if (tmp_x==0x01) {addr+=getX();}
        //pristej offset 
        int offset=(secondFetch & 0x0F)<<8;
        offset |= thirdFetch;
        if (type.equals("F4")) {
            int fourthFetch=fetch();
            offset=offset<<8;
            offset |= fourthFetch;
        } else if (tmp_bp==0x01 && offset>=0x800) {offset-=0x1000;}
        //PC rel je od -2048 do 2047, B 0 do 4096
        addr+=offset;
        return addr & 0xFFFFF;
    }

    private int wordOperand(int address, int ni) {
        return ni==0x01?address:memory.getWord(address);
    }

    private int byteOperand(int address, int ni) {
        return ni==0x01?address & 0xFF:memory.getByte(address);
    }
    //java vsako vrednost shranjeno v registrih vidi kot pozitivno
    //ker ti imas 0000 0000 1111 1111 1111 1111 1111 1111
    //zato moras zamakniti levo za en bajt ter nazaj da se pravilen
    //predznak razširi po celotnem intu 
    private static int signed(int value) {return (value<<8)>>8;}
    private void compare(int left, int right) {
        int tmp=Integer.compare(signed(left), signed(right));
        setCC(tmp<0?LT:tmp==0?EQ:GT);
    }



    private void doFloat() {setF(signed(getA()));} 
    private void doFix() {setA((int)getF() & 0xFFFFFF);}
    private void doAddr(int r1, int r2) {setReg(r2, getReg(r2)+getReg(r1));}
    private void doSubr(int r1, int r2) {setReg(r2, getReg(r2)-getReg(r1));}
    private void doMulr(int r1, int r2) {setReg(r2, getReg(r2)*getReg(r1));}
    private void doDivr(int r1, int r2) {
        if (getReg(r1)==0x0) {System.err.println("Deljenje z 0"); return;}
        setReg(r2, signed(getReg(r2))/signed(getReg(r1)));
    }
    private void doCompr(int r1, int r2) {compare(getReg(r1), getReg(r2));}
    //v ukazu je zapisano n-1, SHIFTL je krožni pomik
    //r2 je n-1 da 4 biti torej 0-15, nocemo zapraviti ene vrednosti za 0
    //zato je taksen dogovor
    private void doShiftl(int r1, int n) {
        int k=n+1;
        int v=getReg(r1);
        setReg(r1, (v<<k) | (v>>>(24-k)));
    }
    //tukaj smo prej naredili signed torej se bo razsiril pravilen predznak
    private void doShiftr(int r1, int n) {setReg(r1, signed(getReg(r1))>>(n+1));}
    private void doRmo(int r1, int r2) {setReg(r2,getReg(r1));}
    private void doClear(int r1) {setReg(r1,0x0);}

    private void doTixr(int r1) {
        setX(getX()+1);
        compare(getX(),getReg(r1));
    }

    private void doLda(int operand) {setA(operand);}
    private void doLdx(int operand) {setX(operand);}
    private void doLdl(int operand) {setL(operand);}
    private void doLdb(int operand) {setB(operand);}
    private void doLds(int operand) {setS(operand);}
    private void doLdt(int operand) {setT(operand);}
    private void doLdch(int operand) {setA((getA() & 0xFFFF00) | (operand & 0xFF));}

    private void doSta(int address) {memory.setWord(address, getA());}
    private void doStx(int address) {memory.setWord(address, getX());}
    private void doStl(int address) {memory.setWord(address, getL());}
    private void doStb(int address) {memory.setWord(address, getB());}
    private void doSts(int address) {memory.setWord(address, getS());}
    private void doStt(int address) {memory.setWord(address, getT());}
    private void doStch(int address) {memory.setByte(address, getA());}
    private void doStsw(int address) {memory.setWord(address, getSW());}

    private void doAdd(int operand) {setA(getA()+operand);}
    private void doSub(int operand) {setA(getA()-operand);}
    private void doMul(int operand) {setA(getA()*operand);}
    //pri mnozenju se prenos prenasa navzgor zato odrez z masko deluje
    //pri deljenju pa od zgoraj navzdol zato moras upostevati predznaceno
    private void doDiv(int operand) {
        if (operand==0) {System.err.println("Deljenje z 0"); return;}    
        setA(signed(getA())/signed(operand));
    }
    private void doAnd(int operand) {setA(getA() & operand);}
    private void doOr(int operand) {setA(getA() | operand);}
    private void doComp(int operand) {compare(getA(), operand);}
    private void doTix(int operand) {
        setX(getX()+1);
        compare(getX(),operand);
    }
    private void doJ(int address) {setPC(address);}
    private void doJeq(int address) {if (getCC()==EQ) setPC(address);}
    private void doJgt(int address) {if (getCC()==GT) setPC(address);}
    private void doJlt(int address) {if (getCC()==LT) setPC(address);}
    private void doJsub(int address) {
        setL(getPC());
        setPC(address);
    }
    private void doRsub() {setPC(getL());}
    //pazi: devices byte vrne predznacen byte, ki bo pokvaril vse zgornje bite A
    private void doRd(int operand) {setA((getA() & 0xFFFF00) | (devices[operand].read() & 0xFF));}
    private void doWd(int operand) {devices[operand].write((byte)(getA() & 0xFF));}
    private void doTd(int operand) {setCC(devices[operand].test()?LT:EQ);}


    // Zažene oz. nadaljuje samodejno izvajanje.
    public void start() {
        if (isRunning()) return;
        TimerTask task=new TimerTask() {
            @Override 
            public void run() {
                for (int i=0; i<speed; i++) {
                    int prej=getPC();
                    step(); 
                    if (getPC()==prej) {stop(); return;}//halt J halt
                } 
            }
        };
        timer=new Timer();
        timer.scheduleAtFixedRate(task,0,1);
    } 
    
    // Zaustavi samodejno izvajanje.
    public void stop() {
        if (!isRunning()) return;
        timer.cancel();
        timer=null;//da nebo is running vracal true
    }
    
    // Pove, ali je samodejno izvajanje trenutno v teku.
    public boolean isRunning() {return timer!=null;}

    //herzi so v tem primeru enaki kolicini ukazov na sekundo 
    //1 kHz=100 ukazov
    public int getSpeed() {return speed;}
    public void setSpeed(int kHz) {speed=Math.max(1,kHz);}
    
    public void step() {
        int[] reg=new int[REG.length];
        for (int i=0; i<reg.length; i++) {reg[i]=getReg(REG[i]);}
        //prepises registre
        double oldF=getF();
        List<int[]> bajti=new ArrayList<>();

        memory.setLog(bajti);//memory log kaze sedaj na bajte, zapise vse spremembe v tem koraku
        execute();
        memory.setLog(null);//ga odstranis
        zgodovina.push(new Stanje(reg,oldF,bajti));
        if (zgodovina.size()>1000) zgodovina.removeLast();//neka omejitev
    }

    public void undo() {
        if (isRunning() || zgodovina.isEmpty()) return;
        Stanje st=zgodovina.pop();
        for (int i=st.bajti().size()-1; i>=0; i--) {
            int[] sprememba=st.bajti().get(i);
            memory.setByte(sprememba[0], sprememba[1]);
        }
        for (int i=0; i<REG.length; i++) {
            setReg(REG[i], st.reg()[i]);
        }
        setF(st.f());
        //f() zato ker to so getterji recorda, ki jih samodejno ustvari 
    }

    //za ui
    public int getByte(int addr) {return memory.getByte(addr);}

    //za float operacije
    private double floatOperand(int address, int ni) {
        return ni==0x01? address:memory.getFloat(address);
    }


    //tukaj ne rabis signed. Ti spravis shranjeno 6B stevilo z getFloat na vrh
    //64 bitnega zapisa double najbolj levi bit predstavlaj ze pravilen predznak
    private void doFloatOp(int opcode,double operand) {
        switch (opcode) {
            case Opcode.LDF -> setF(operand);
            case Opcode.ADDF -> setF(getF()+operand);
            case Opcode.SUBF -> setF(getF()-operand);
            case Opcode.MULF -> setF(getF()*operand);
            case Opcode.DIVF -> {
                if (operand==0) System.err.println("Deljenje z 0");
                else setF(getF()/operand);
            }
            case Opcode.COMPF -> setCC(getF()<operand?LT:getF()==operand?EQ:GT);
        }
    }
    private void doNorm() {}//ker je f double je vedno normaliziran
}
