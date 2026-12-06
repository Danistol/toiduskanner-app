# Toiduskanner

## Kirjeldus

Toiduskanner on Androidi rakendus, mis näitab toidupaki ribakoodi järgi toote andmeid. Ribakoodi saab skannida telefoni kaameraga või sisestada käsitsi. Tootelehel on toote pilt, nimi, bränd, Nutri-Score, allergeenid, koostis ja toiteväärtus 100 g kohta. Vaadatud tooted salvestuvad ajalukku, mis jääb telefoni alles ka pärast rakenduse sulgemist.

Rakendus on mobiilrakenduste arendamise kursuse rühmatöö. Sellel on kolm osa:

- Skanner: kaamerapilt, kaamera loa küsimine ja ribakoodi käsitsi sisestamine
- Tooteleht: andmete ja pildi küsimine Open Food Factsist ning nende näitamine, eraldi teated olukordadeks, kui internetti pole või toodet ei leitud
- Ajalugu: vaadatud toodete nimekiri, mis salvestub telefoni, toote pisipilt, otsing, sorteerimine (uuemad enne või A-Z), ühe toote ja kogu ajaloo kustutamine

Rakendusel on kaks värviteemat, hele ja tume. Teemat saab vahetada ülemise riba nupuga ja valik jääb meelde.

## Ekraanid

![Skanner](ekraanipildid/skanner.png)
![Tooteleht](ekraanipildid/tooteleht.png)
![Tooteleht tumeda teemaga](ekraanipildid/tooteleht_tume.png)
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
- Activity Compose 1.8.0 Compose'i käivitamiseks ja kaamera loa küsimiseks
- AndroidX Lifecycle ja ViewModel jagatud oleku hoidmiseks
- Kotlini korutiinid ja StateFlow taustatöö ja oleku jaoks
- CameraX 1.7.0 kaamerapildi jaoks
- Coil 3.6.3 tootepildi ja pisipildi laadimiseks ning vahemällu salvestamiseks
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
- Käsitsi sisestatud ribakoodi pikkust ei kontrollita.
- Koostis on eesti keeles, kui see on Open Food Factsis olemas, muidu inglise või toote algkeeles.

## Tegijad

- Vaiko (vaikotuul): skanner
- Daniil (Danistol): tooteleht, värviteemad
- Tanel (W1ttyRat): ajalugu