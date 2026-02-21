# Akıllı Hatırlatıcı (Android)

Bu proje Android için hazırlanmış bir hatırlatıcı uygulamasıdır.

## Özellikler
- Ders, ödev, toplantı, alarm ve diğer kategoriler.
- Tarih/saat seçimi ile planlama.
- AlarmManager ile zamanında bildirim gönderimi.
- Basit ve modern kart tasarımı.
- Oluşturulan hatırlatmaları listede görme ve silme.

## APK alma
1. Android Studio ile `android-reminder-app` klasörünü açın.
2. Gradle senkronu tamamlandıktan sonra:
   - Debug APK: `Build > Build Bundle(s) / APK(s) > Build APK(s)`
3. APK çıktısı genelde şu dizinde oluşur:
   - `app/build/outputs/apk/debug/app-debug.apk`

## Terminalden derleme
```bash
cd android-reminder-app
./gradlew assembleDebug
```
