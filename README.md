# LessonTimer (telefon + Wear OS)

Dwie aplikacje: `phone` (ustawianie planu) i `wear` (ekran + widżet na tarczę).
Plan zapisuje się na zegarku, więc potem działa bez telefonu i bez internetu.

## 1. Budowanie w GitHub Actions
1. Utwórz nowe repo na GitHubie i wrzuć do niego CAŁĄ zawartość tego folderu (z ukrytym `.github`).
   Na RPi5: `git init && git add -A && git commit -m init && git branch -M main && git remote add origin <URL> && git push -u origin main`
2. Zakładka **Actions** -> workflow **Build APK** (uruchamia się sam po pushu).
3. Po zakończeniu pobierz artefakt **lessontimer-apk** i rozpakuj: `phone-debug.apk` i `wear-debug.apk`.

## 2. Instalacja z Raspberry Pi 5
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

## 3. Użycie
1. Telefon: otwórz **Plan lekcji**, dodaj lekcje (dzień, start, koniec, nazwa). Zmiany same idą na zegarek (przycisk "Wyślij do zegarka" wysyła ponownie).
2. Zegarek: przytrzymaj tarczę -> Edytuj -> wybierz miejsce na widżet -> **Plan lekcji / Minuty do przerwy**.
3. Aplikacja **Plan lekcji** na zegarku pokazuje minuty, na co czekasz i nazwę następnej lekcji.
