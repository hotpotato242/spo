package loader;

import java.io.IOException;
import java.io.Reader;

public class Utils {
    
    public static String readString(Reader r, int len) throws IOException {
        char[] buffer=new char[len];
        for (int i=0; i<len; i++) {
            int c=r.read();
            if (c<0) throw new IOException("Konec datoteke");
            buffer[i]=(char) c;
        }
        return new String(buffer);
    }

    public static int readByte(Reader r) throws IOException {
        return Integer.parseInt(readString(r,2),16);//beri heksadecimal zato 16
    }

    public static int readWord(Reader r) throws IOException {
        return Integer.parseInt(readString(r, 6), 16);
    }

    public static void skipLine(Reader r) throws IOException {
        String znak=null;
        while (!znak.equals("\n")) {
            znak=readString(r, 1);
        }
    }
}
