# Toiduskanner

## Kirjeldus

Toiduskanner on Androidi rakendus, mis näitab toidupaki ribakoodi järgi toote andmeid. Ribakoodi saab skannida telefoni kaameraga või sisestada käsitsi. Tootelehel on toote nimi, bränd, koostis, allergeenid ja toitumisinfo 100 g kohta. Vaadatud tooted salvestuvad ajalukku, mis jääb telefoni alles ka pärast rakenduse sulgemist.

Rakendus on mobiilrakenduste arendamise kursuse rühmatöö. Sellel on kolm osa:

- Skanner: kaamerapilt, kaamera loa küsimine ja ribakoodi käsitsi sisestamine
- Tooteleht: andmete küsimine Open Food Factsist ja nende näitamine
- Ajalugu: vaadatud toodete nimekiri, mis salvestub telefoni, toote pisipilt, otsing, sorteerimine (uuemad enne või A-Z), ühe toote ja kogu ajaloo kustutamine

## Ekraanid

![Skanner](ekraanipildid/skanner.png)
![Tooteleht](ekraanipildid/tooteleht.png)
![Ajalugu](ekraanipildid/ajalugu.png)

## SDK

- minSdk 24 (Android 7.0)
- targetSdk ja compileSdk 37
- Kotlin 2.4.21, Java 21
- Android Gradle Plugin 9.4.1, Gradle 9.6.0

## API-d ja teegid

- Open Food Facts API v2: `https://world.openfoodfacts.org/api/v2/product/{ribakood}.json`, vastus on JSON
- HttpURLConnection ja org.json (Androidi enda klassid) võrgupäringuks ja vastuse lugemiseks
- Jetpack Compose (BOM 2026.02.01) ja Material 3 kasutajaliidese jaoks
- Navigation Compose 2.10.2 ekraanide vahel liikumiseks
- CameraX 1.7.0 kaamerapildi jaoks
- Coil 3.6.3 toote pisipildi laadimiseks ja vahemällu salvestamiseks
- SharedPreferences ajaloo salvestamiseks telefoni
- ML Kit ribakoodi tuvastamiseks (tulemas)

## Kompileerimine ja paigaldamine

1. Paigalda Android Studio.
2. Klooni projekt: `git clone https://github.com/Danistol/toiduskanner-app.git`
3. Ava kaust Android Studios ja oota, kuni Gradle sünkroniseerimine lõpeb.
4. Vali seade: emulaator (Device Manager) või telefon, kus on USB silumine sisse lülitatud.
5. Vajuta Run.

Rakendus vajab internetiühendust ja kaamera luba. Emulaatoris saab ribakoodi käsitsi sisestada, näiteks `3017620422003` (Nutella) või `5449000000996` (Coca-Cola).

## Teadaolevad puudused

- Skanner ei loe veel ribakoode kaamerapildist, ML Kit on tulemas. Seni sisestatakse kood käsitsi.
- Tootepilti näidatakse ainult ajaloo nimekirjas, tootelehel mitte.
- Koostis võib olla toote algkeeles (näiteks hispaania keeles), kui eestikeelset teksti pole.
- Allergeenid on inglise keeles.
- Kui internetti pole, ütleb rakendus "Toodet ei leitud", ka siis kui toode on olemas.
- Käsitsi sisestatud ribakoodi pikkust ei kontrollita.

## Tegijad

- Vaiko (vaikotuul): skanner
- Daniil (Danistol): tooteleht
- Tanel (W1ttyRat): ajalugu