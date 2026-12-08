package simulator.devices;

import java.io.InputStream;
import java.io.IOException;

public class InputDevice extends Device {
    private final InputStream in;

    public InputDevice(InputStream in) {
        this.in=in;
    }

    @Override
    public byte read() {
        try {
            int b=in.read();
            return (byte) (b<0?0:b);
        } catch (IOException e) {
            System.err.println("Napaka pri branju iz naprave: "+e.getMessage());
            return 0;
        }
        //če je konec vrnemo 0, ker ob koncu stream vrne -1
        //zapisala bi se -1 v register torej 0xFF, kar pa ni dobro
    }
}
