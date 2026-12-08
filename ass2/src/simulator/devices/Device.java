package simulator.devices;

public class Device {
    private String name;
    
    public Device() {
    }
    
    public boolean test() {return true;}
    public byte read() {return 0;}
    public void write(byte value) {}
}
