
# Stroj SIC/XE

V tem sklopu vaj bomo implementirali simulator računalnika SIC/XE. Na vajah bomo postopoma razvili osnovne funkcije, v domači nalogi pa boste dodali še kakšno. Simulator lako zasnujete tudi po svoje. Za dodatne točke ga spišite v jeziku, ki ga asistent ne zna, za čast in slavo pa v jeziku, ki ga asistent ne pozna.

---

## Registri

Definirajte razred **Machine**, ki bo predstavljal osnovo simulatorja stroja SIC/XE. V njem bomo implementirali registre, pomnilnik in vhodno/izhodne naprave.

Podprite vse programsko vidne registre stroja SIC/XE (torej A, X, L, B, S, T, F) in registra **PC** (angl. program counter) ter **SW** (angl. status word). Potrebujete ustrezne atribute in metode za dostop:

```java
int getA()
void setA(int val)
```

Za register F lahko uporabite tip double, sicer pa se zaenkrat z njim ne obremenujte (za simulacijo večine programov ga ne potrebujemo). Za register SW nas pravzaprav zanimata le bita **CC** (angl. condition code), ki hranita rezultat zadnje primerjave. Vseeno ga lahko implementiramo kot ostale celoštevilske registre, pri čemer vrednosti 0x0, 0x40 in 0x80 predstavljajo rezultate »manjše«, »enako« in »večje«.

Podprite še dostop do vrednosti po indeksu registra z metodama

```java
int getReg(int reg)
void setReg(int reg, int val)
```

To bomo potrebovali pri implementaciji ukazov ADDR, SUBR, SHIFTL itd. Registri A, X, L, B, S, T, F so zaporedoma oštevilčeni z 0, ..., 6; registra PC in SW pa z 8 oziroma 9.

---

## Pomnilnik

Podprite pomnilnik z naključnim dostopom. Kako velik je naslovni prostor stroja? Definirajte konstanto **MAX_ADDRESS**, ki predstavlja največji naslov.

Kako boste hranili pomnilniške celice? Definirajte ustrezno podatkovno strukturo in metode za dostop do pomnilnika po bajtih:

```java
int getByte(int addr)
void setByte(int addr, int val)
```

**Pozor!** V Javi je byte predznačeno število, mi pa želimo nepredznačena števila (zato vračamo int). Kaj storiti, če addr ni znotraj naslovnega prostora?

Definirajte še metodi za dostop do pomnilnika po besedah (angl. words). Kako dolga je beseda v arhitekturi SIC/XE?

```java
int getWord(int addr)
void setWord(int addr, int val)
```

★ Definirajte še metodi za dostop do pomnilnka po floatih. Kako velik je float v SIC/XE?

```java
double getFloat(int addr)
void setFloat(int addr, double val)
```

*Namig*: v Javi znata biti koristni metodi Double.doubleToLongBits() in Double.longBitsToDouble(…).

---

## Naprave

Podprite vhodno/izhodne naprave. Definirajte razred Device z metodami za ukaze TD, RD in WD:

```java
boolean test()
byte read()
void write(byte value)
```

Razred Device predstavlja primitivno napravo, ki ne dela nič, zato naj metode naredijo le najnujnejše: test vrne true, read vrne 0, write pa ne zapiše ničesar.

Stroj SIC/XE podpira 256 naprav. Podprite jih v razredu Machine. Potrebujete tabelo naprav in metodi

```java
Device getDevice(int num)
void setDevice(int num, Device device)
```

Napišite razred **InputDevice**, ki podpira bralno napravo. Naprava naj bere s pomočjo objekta InputStream, ki ga podamo konstruktorju. Potrebno je povoziti le metodo read. Na enak način definirajte še razred **OutputDevice**, pri katerem povozite le metodo write.

Razširite razred **Machine**, da se ob inicializaciji ustvarijo naprave s številkami 0, 1, 2, ki predstavljajo standardni vhod, standardni izhod in standardni izhod za napake.

Napišite razred **FileDevice**, ki je vezana na datoteko (ime podamo v konstruktorju). Branje in pisanje v to napravo torej ustreza branju in pisanju v dano datoteko. *Namig*: RandomAccessFile. Popravite inicializacijo Machine, da naprave s številko večjo od 2 predstavljajo te vrste naprav.

---

## Operacijske kode

Napišite razred **Opcode**, namenjen podpori (de-)kodiranja operacijskih kod (angl. opcodes) ukazov. V njem definirajte konstante za vse operacije stroja SIC/XE, npr.

```java
public static final int LDA = 0x00;
public static final int LDX = 0x04;
```

V programu tako enostavno pridete do operacijskih kod z npr. **Opcode.LDA**. V ta razred boste kasneje lahko dodali tudi pomožne rutine za delo z posameznimi biti operacijskih kod.



# Izvajalnik ukazov

## Obravnava težav

Pri izvajanju ukazov lahko pride do različnih težav. Napišite metode (v razredu Machine), ki obravnavajo morebitne težave. V primeru težave naj se na standardni izhod za napake izpiše ustrezno obvestilo.

Primeri metod:

```java
// Ni ravno težava stroja, bolj težava programerja. :)
void notImplemented(String mnemonic)

// Izvajalnik je naletel na operacijsko kodo ukaza, ki ni veljavna.
void invalidOpcode(int opcode)

// Neveljavno naslavljanje.
void invalidAddressing()
```

Po potrebi boste podobne metod kasneje še dodali za obravno drugih težav.

---

## Izvajalnik

Napišite metodo

```java
int fetch()
```

ki naloži in vrne en bajt z naslova v PC ter ga poveča za ena.

Napišite metodo

```java
void execute()
```

ki dekodira ukaz in morebitne operande z naslova v PC ter ga izvede.

Potrebovali bomo metode za izvajalnike ukazov posameznih formatov:

```java
boolean execF1(int opcode)
boolean execF2(int opcode, int operand)
boolean execSICF3F4(int opcode, int ni, int operand)
```

Vse tri metode prejmejo operacijsko kodo (angl. opcode) ukaza, morebitni operand, zadnja pa še bita ni, da lahko ugotovimo vrsto naslavljanja.

---

## Simulacija procesorjeve ure

Dodajte podpora za simulacijo procesorjeve ure, t.j. za samodejno izvajanje ukazov. Pri tem lahko uporabite Javin razred **Timer**. Napišite metode

```java
// Zažene oz. nadaljuje samodejno izvajanje.
void start() 

// Zaustavi samodejno izvajanje.
void stop()

// Pove, ali je samodejno izvajanje trenutno v teku.
boolean isRunning()
```

Timer nastavite na npr. eno milisekundo. Razmislite, koliko kHz to pravzaprav predstavlja. Da pohitrite izvajanje, lahko uporabite naslednji preprosti trik.

Ob vsaki aktivaciji časovnika, izvedete npr. deset ukazov namesto enega. Podprite branje in nastavljanje hitrosti z metodama

```java
void getSpeed()
void setSpeed(int kHz)
```


# Nalagalnik

## Format OBJ

Prevedite nekaj programov v zbirniku SIC/XE, ki smo jih napisali v začetku vaj. Oglejte si nastale datoteke .obj:

    - Katere zapise vsebujejo?
    - Kateri je začetni naslov programa?
    - Na katere naslove se naloži koda?
    - Kateri naslov je prvi naslov za izvajanje?

---

## Nalagalnik v Javi


### Pomožne metode

Za nalaganje datoteke .obj potrebujemo metode za branje niza, enega bajta in ene besede. Lahko jih napišemo (kot statične metode) v nekem pomožnem razredu, npr. **Utils**. Branje je smiselno izvesti preko razreda **Reader**; kasneje bomo to uporabili, da bomo lahko brali iz datoteke, niza ipd. Napišite torej naslednje metode:

```java
String readString(Reader r, int len)
int readByte(Reader r)
int readWord(Reader r)
```

### Nalaganje sekcije

Datoteka .obj pravzaprav predstavlja kontrolno sekcijo (angl. control section). V razredu Machine podprite njeno nalaganje. Potrebujemo metodo, npr.:

```java
boolean loadSection(Reader r)
```

Napišite **absolutni** nalagalnik, t.j. koda naj se naloži na naslov, ki je podan v datoteki. Po nalaganju ne pozabite ustrezno nastaviti registra PC.

## ★ Nalagalnik v SIC/XE zbirniku

Oglejte si primer nalagalnika v zbirniku SIC/XE.

    Kam se program naloži?
    Iz katere naprave bere kodo?
    V kakšni obliki je zapisana koda?

Prenesite datoteko F1.dev s programom, ki ga zna zgornji nalagalnik naložiti in zagnati. Preizkusite! Za kateri program gre?

Poskusite katerega od svojih programov naložiti na ta način. Datoteko .obj lahko predelate, da bo kompatibilna z zgornjim nalagalnikom. Bodite pozorni na ukaze, kot sta RESB in RESW, ki ne generirajo zapisov T. Namesto teh morate sami vstaviti ustrezno število ničel.


# Druga domača naloga

## (7) Prvi del

Dokončaj svoj simulator računalnika SIC/XE z vaj. Pomagaj si s knjigo in zapiski ter prosojnicami na učilnici. Implementiraj vsaj naslednje funkcionalnosti:

    - registri;
    - pomnilnik;
    - naprave – 0, 1 in 2 naj predstavljajo standardni vhod, izhod in napake;
    - vse načine naslavljanja;
    - vse formate ukazov;
    - ukaze za celoštevilsko aritmetiko in bitne operacije;
    - ukaze za skoke;
    - ukaze load in store; in
    - samodejno izvajanje (z metodami start, stop in step).

**Opomba**: ukazov s plavajočo vejico (angl. float) ni treba implementirati. Prav tako lahko spustite sistemske ukaze, kot so SIO in HIO.

Za simulator lahko (ni pa nujno) ustvariš grafični vmesnik. V vsakem primeru naj simulator omogoča nadzor izvajanja in zna izpisati vrednosti registrov. Preizkusi simulator na programih, ki smo jih pisali na vajah.

Napiši še skripto **run.sh**, ki prevede in požene tvoj simulator in datoteko **readme.md** s kratkimi navodili za uporabo.

## (5) Drugi del

Svojemu simulatorju dodaj še kakšno funkcionalnost. Nekaj predlogov (nikakor ni izčrpen seznam):

    - ukazi s plavajočo vejico;
    - dodatne naprave;
    - večjedrni SIC/XE;
    - prikaz zbirne kode (ang. disassembly);
    - prikaz pomnilnika;
    - orodja za razhroščevanje (watches, breakpoints);
    - »undo« oziroma skok na prejšnje stanje.

## Zagovor

Izvorno kodo shrani v svojo shrambo git v imenik ass2. Vključi vse izvorne datoteke, skripto za izvajanje run.sh in navodila v readme.md. Preveri, da lahko program prevedeš in poženeš, če narediš svežo kopijo shrambe. Javni naslov, na katerem je shramba dostopna, oddajte spodaj.

Svoje izdelke boste predstavili na vajah. Pokazali boste, kako prevesti in uporabljati simulator ter kakšen zanimiv del izvorne kode.

