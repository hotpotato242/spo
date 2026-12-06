package simulator;

public class Register {
    
    private String name;
    private int numberOfRegister;
    private int value;

    public Register (String name, int numberOfRegister) {
        this.name=name;
        this.numberOfRegister=numberOfRegister;
        this.value=0;
    }

    public int getValue() {return value;}
    public void set(int val) {this.value=val;}
}
