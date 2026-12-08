package simulator;

public class InvalidAddressException extends RuntimeException {
    public InvalidAddressException(int addr) {
        super(String.format("Neveljaven naslov: 0x%X", addr));
    }
}
