# Navodila za zagon simulatorja SIC/XE

## Zagon

Za zagon uporabniškega vmesnika uporabimo skripto, ki jo zaženemo iz mape ass2 z ukazom:

```
./run.sh datoteka.obj
```
Kot argument podamo samo ime datoteke iz mape `obj_test_files`, brez poti.

## Uporaba
- **Step** - izvede en ukaz
- **Start** - samodejno izvajanje
- **Stop** - prekine izvajanje
- **Hitrost** - prikazuje trenutno hitrost. Lahko jo tudi povečamo ali zmanjšamo dokler je znotraj intervala 1-1000
- **Puščica ^ in ˇ** - premikanje po pomnilniku
- **Naslov** - premik na poljuben naslov
- **Undo** - korak nazaj pri izvajanju programa

Okno prikazuje vrednosti registrov, stanje izvajanja in hitrost, izvajanje pa se samo ustavi ko naleti na `halt J halt`.

Standardni vhod in izhod je v temrinalu iz katerega je bil simulator zagnan.