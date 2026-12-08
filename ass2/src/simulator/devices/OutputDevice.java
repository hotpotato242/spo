package simulator.devices;

import java.io.OutputStream;
import java.io.IOException;

public class OutputDevice extends Device {
    private final OutputStream out;
    
    public OutputDevice(OutputStream out) {        
        this.out=out;
    }

    @Override 
    public void write(byte value) {
        try {
            out.write(value & 0xFF);
            out.flush();
        } catch (IOException e){
            System.err.println("Napaka pri pisanju v napravo: "+e.getMessage());
        }
    }

}
