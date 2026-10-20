# LessonTimer (telefon + Wear OS)

Dwie aplikacje: `phone` (ustawianie planu) i `wear` (ekran + widżet na tarczę).
Plan zapisuje się na zegarku, więc potem działa bez telefonu i bez internetu.

## 1. Instalacja
```
sudo apt install adb
# telefon (kabel USB, debugowanie USB włączone)
adb install phone-debug.apk
# zegarek: Ustawienia -> Opcje programisty -> Debugowanie przez Wi-Fi (zegarek i RPi w tej samej sieci)
adb pair IP:PORT_PAROWANIA      # kod z zegarka
adb connect IP:PORT
adb -s IP:PORT install wear-debug.apk
```
Ważne: zainstaluj OBIE aplikacje z tego samego builda (muszą mieć ten sam podpis).

## 2. Użycie
1. Telefon: otwórz **Plan lekcji**, dodaj lekcje (dzień, start, koniec, nazwa). Zmiany same idą na zegarek (przycisk "Wyślij do zegarka" wysyła ponownie).
2. Zegarek: przytrzymaj tarczę -> Edytuj -> wybierz miejsce na widżet -> **Plan lekcji / Minuty do przerwy**.
3. Aplikacja **Plan lekcji** na zegarku pokazuje minuty, na co czekasz i nazwę następnej lekcji.
