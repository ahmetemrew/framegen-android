# FrameForge

FrameForge, Android cihazlarda çalışan, videoları daha akıcı hale getiren ve çözünürlüklerini artıran yerel bir video işleme uygulamasıdır.

## Özellikler

- **AI Frame Interpolation:** RIFE (NCNN) modeli ile gerçek ara kareler üreterek FPS artırma.
- **Hızlı Klasik Mod:** FFmpeg `minterpolate` ile hızlı FPS artırma.
- **Video Upscale:** 360p → 480p/720p/1080p/1440p/2160p seçenekleri.
- **Çoklu Tema:** Sistem, Açık, Koyu ve OLED tema modları.
- **Toplu İşlem:** Birden fazla video sıraya ekleme.
- **Yerel İşleme:** Hiçbir video sunucuya gönderilmez.

## Teknolojiler

- Kotlin & Jetpack Compose
- FFmpegKit
- NCNN + RIFE v4.6
- Android DataStore

## Kurulum

Android Studio'da projeyi açın ve Gradle sync sonrası `Build > Build Bundle(s) / APK(s)` ile derleyin.

## Lisans

Bu proje özel lisans altındadır. Detaylar için `LICENSE` dosyasına bakın.
