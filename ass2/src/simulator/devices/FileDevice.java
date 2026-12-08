package simulator.devices;

import java.io.IOException;
import java.io.RandomAccessFile;

public class FileDevice extends Device {
    private final String name;
    private RandomAccessFile file;//dokler ni ofjen je null

    public FileDevice(String name) {
        this.name=name;
    }

    private RandomAccessFile open() throws IOException {
        if (file==null) {
            file=new RandomAccessFile(name, "rw");
        }
        return file;
    }

    @Override
    public byte read() {
        try {
            int b=open().read();
            return (byte) (b<0?0:b);
        } catch (IOException e) {
            System.err.println("Napaka pri branju iz naprave: "+e.getMessage());
            return 0;
        }
    }

    @Override 
    public void write(byte value) {
        try {
            open().write(value & 0xFF);
        } catch (IOException e){
            System.err.println("Napaka pri pisanju v napravo: "+e.getMessage());
        }
    }
}
