package simulator;
import java.util.List;

public class Pomnilnik {
    private static final int MAX_ADDRESS=(1<<20)-1;
    private byte[] memory;
    private List<int[]> log;

    public Pomnilnik() {
        memory=new byte[MAX_ADDRESS+1];
    }

    private void check(int addr) {
        if (addr<0 || addr>MAX_ADDRESS) throw new InvalidAddressException(addr);
    }

    public int getByte(int addr) {
        check(addr);
        return memory[addr] & 0xFF;
    }

    public void setByte(int addr, int val) {
        check(addr);
        if (log!=null) log.add(new int[]{addr,memory[addr] & 0xFF});
        memory[addr]=(byte) (val & 0xFF);
    }

    public int getWord(int addr) {
        //big endian
        return (getByte(addr)<<16) | (getByte(addr+1)<<8 | getByte(addr+2));
    }

    public void setWord(int addr, int val) {
        check(addr); check(addr+2);
        setByte(addr, (val & 0xFF0000)>>16);
        setByte(addr+1, (val & 0xFF00)>>8);
        setByte(addr+2, (val & 0xFF));
    }

    public double getFloat(int addr) {
        long bits = 0;
        for (int i = 0; i < 6; i++) {
            bits = (bits<<8) | getByte(addr+i);   
        }
        //imaš 48 bitni zapis dobljen iz pomnilnika
        //sedaj moraš zapisati v float obliko ta IEEE zapis
        //zamakneš na 64 bitov, ker tako velik je long tukaj
        //naj ima mantisa zadnjih 16 ničel
        return Double.longBitsToDouble(bits << 16);   
    }

    public void setFloat(int addr, double val) {
        check(addr); check(addr+5);
        long bits = Double.doubleToLongBits(val) >>> 16;   // zgornjih 48 bitov
        for (int i = 0; i < 6; i++) {
            setByte(addr+i, (int)(bits>>>(40-8*i)));
        }
        //>>> zato da se na levi dodajajo 0, nepredznaceni premik
    }

    public List<int[]> getLog() {
        return log;
    }
    public void setLog(List<int[]> log) {
        this.log=log;
    }
}
