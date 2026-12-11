package simulator;

public class Register {
    
    private int value;

    public Register () {
        this.value=0;
    }

    public int getValue() {return value;}
    //maskiranje s 24 bitno vrednostjo, v sic so registri 24 bitni
    public void set(int val) {this.value=val & 0xFFFFFF;}
}
