# Birou notarial — varianta 7

Aplicație Android în Java pentru evidența clienților, serviciilor și operațiilor notariale. Interfața este în română. Datele demonstrative și tarifele sunt fictive. Baza SQLite se creează la prima lansare.

## Pornire pe Android

Deschide `distributie/BirouNotarial.apk` pe un telefon Android 7.0 sau ulterior sau trage APK-ul peste fereastra unui emulator pornit. Pe ecranul principal apar două operații, cu un total inițial de **320,00 MDL**. Meniul cu trei puncte deschide registrele **Clienți**, **Servicii** și **Operații notariale**.

## Deschiderea proiectului în Android Studio

1. Dezarhivează dosarul `BirouNotarial`. În Android Studio alege **Open** și selectează dosarul care conține `settings.gradle`.
2. Folosește JDK 17, Android SDK Platform 34 și Build Tools 34.0.0. Gradle 8.7 și Android Gradle Plugin 8.5.2 sunt configurate în proiect. Prima sincronizare necesită internet. Pe Windows, comanda `.\gradlew.bat --version` obține și verifică wrapperul oficial dacă lipsește. Android Studio permite selectarea JDK-ului în setările Gradle.
3. Pornește un dispozitiv virtual API 24 sau ulterior. Selectează configurația **app** și apasă **Run**. Din terminal, `.\gradlew.bat assembleDebug` produce `app/build/outputs/apk/debug/app-debug.apk`. Pe macOS/Linux, folosește `sh gradlew assembleDebug`.
4. APK-ul livrat are o semnătură de proiect. Pentru a păstra datele deja introduse în el, folosește un emulator separat pentru buildul semnat cu cheia de debug din Android Studio.

## Exemplu de susținere

1. În **Clienți**, adaugă „Client Demo”, telefon `060000003`. În **Servicii**, adaugă „Serviciu Demo”, tarif `100,05` MDL.
2. În **Operații notariale**, apasă **Adaugă**, alege clientul și serviciul, data din calendar, două exemplare și ambele opțiuni. Păstrează starea **În lucru**. Salvează.
3. Caută `Client Demo`, apasă **Aplică filtrul** și deschide rândul. Fișa arată **270,10 MDL**. Editează operația, introdu trei exemplare și selectează **Finalizată**. Fișa actualizată arată **370,15 MDL**.
4. Activează **Doar operații în lucru** și verifică dispariția operației finalizate. Dezactivează filtrul. Oprește aplicația din setările Android și redeschide-o. Verifică valoarea și starea salvate.
5. Încearcă să ștergi serviciul deja folosit. Revino la operație, apasă **Șterge**, întâi **Renunță**, apoi repetă și confirmă. Acum poți șterge clientul și serviciul de probă.

## Capturi de pe dispozitiv

Pe Windows, cu emulatorul pornit sau un telefon deblocat cu depanare USB autorizată, rulează din rădăcina proiectului:

```powershell
powershell -ExecutionPolicy Bypass -File .\Demonstrare.ps1
```

Scriptul instalează APK-ul dacă pachetul lipsește, îl lansează, deschide formularul și prima operație, apoi salvează **trei capturi PNG** și **Anexa.html**, gata de imprimare în PDF. Registrul trebuie să conțină cel puțin o operație. Dacă ai mai multe dispozitive, adaugă `-Serial emulator-5554`, înlocuind identificatorul cu cel din `adb devices`. Poți indica și `-AdbPath`.

## Repere în cod

| Fișier | Ce poți explica |
|---|---|
| MainActivity.java | Selectarea registrului, lista din colecție, căutarea, filtrarea și suma înregistrărilor vizibile |
| Screen.java | Elemente comune, parametrii Intent și trimiterea rezultatului prin setResult |
| EditorActivity.java | Validarea numelui, telefonului, tarifului, numărului de exemplare și salvarea datelor |
| DetailActivity.java | Recepția ID-ului, fișa detaliată, modificarea și confirmarea ștergerii |
| RegistryDb.java | Tabele, chei străine, tariful istoric, interogările și operațiile parametrizate |
| res/layout și assets/fisa.css | Structura comună, rândul listei și aspectul fișei din WebView |

În mediul de pregătire au fost verificate logica executabilă DEX cu SQLite, semnătura APK și integritatea arhivei. Lansarea pe Android și capturile native se verifică pe emulator sau telefon.