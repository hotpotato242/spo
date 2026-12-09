package simulator;

public class Opcode {
    // load / store
    public static final int LDA = 0x00, LDX = 0x04, LDL = 0x08, LDB = 0x68,
                            LDS = 0x6C, LDT = 0x74, LDF = 0x70, LDCH = 0x50;
    public static final int STA = 0x0C, STX = 0x10, STL = 0x14, STB = 0x78,
                            STS = 0x7C, STT = 0x84, STF = 0x80, STCH = 0x54,
                            STSW = 0xE8;
    //aritmetika
    public static final int ADD = 0x18, SUB = 0x1C, MUL = 0x20, DIV = 0x24,
                            AND = 0x40, OR = 0x44, COMP = 0x28, TIX = 0x2C;

    // skoki
    public static final int J = 0x3C, JEQ = 0x30, JGT = 0x34, JLT = 0x38,
                            JSUB = 0x48, RSUB = 0x4C;

    // vhod / izhod
    public static final int RD = 0xD8, WD = 0xDC, TD = 0xE0;

    // format 2
    public static final int ADDR = 0x90, SUBR = 0x94, MULR = 0x98, DIVR = 0x9C,
                            COMPR = 0xA0, SHIFTL = 0xA4, SHIFTR = 0xA8, RMO = 0xAC,
                            SVC = 0xB0, CLEAR = 0xB4, TIXR = 0xB8;

    // float
    public static final int ADDF = 0x58, SUBF = 0x5C, MULF = 0x60, DIVF = 0x64,
                            COMPF = 0x88;

    // format 1
    public static final int FLOAT = 0xC0, FIX = 0xC4, NORM = 0xC8,
                            SIO = 0xF0, HIO = 0xF4, TIO = 0xF8;

    //sistemski
    public static final int LPS = 0xD0, STI = 0xD4, SSK = 0xEC;

}