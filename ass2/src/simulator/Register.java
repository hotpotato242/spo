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
    //maskiranje s 24 bitno vrednostjo, v sic so registri 24 bitni
    public void set(int val) {this.value=val & 0xFFFFFF;}
}
