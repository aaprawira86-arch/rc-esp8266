# Robot Car Controller — NodeMCU ESP8266 + L298N

Isi paket:
- `firmware/RobotCar_ESP8266.ino`: firmware Access Point + HTTP control + failsafe.
- `android/`: source project Android Studio (Kotlin).
- `WIRING.md`: pemetaan pin dan catatan daya.

## Konfigurasi Wi-Fi bawaan
- SSID: `RobotCar-ESP`
- Password: `robotcar123`
- IP ESP8266: `192.168.4.1`

HP harus tersambung ke Wi-Fi robot. Jika Android memperingatkan "Wi-Fi tidak memiliki internet", pilih tetap terhubung.

## Memasang firmware
1. Buka Arduino IDE.
2. Pastikan board package ESP8266 terpasang.
3. Pilih board `NodeMCU 1.0 (ESP-12E Module)`.
4. Buka `firmware/RobotCar_ESP8266.ino`.
5. Pilih port COM lalu Upload.
6. Sambungkan HP ke Wi-Fi `RobotCar-ESP`.

Uji cepat melalui browser HP:
- `http://192.168.4.1/` untuk status.
- `http://192.168.4.1/drive?l=180&r=180` untuk maju.
- `http://192.168.4.1/stop` untuk berhenti.

## Membuka aplikasi Android
1. Ekstrak folder ini.
2. Buka folder `android` melalui Android Studio.
3. Tunggu Gradle Sync.
4. Jalankan ke HP Android melalui USB, atau pilih Build > Build APK(s).
5. APK hasil build biasanya ada di `android/app/build/outputs/apk/debug/app-debug.apk`.

Catatan: paket ini berisi source project Android, bukan APK yang sudah dikompilasi. Kompilasi APK dilakukan melalui Android Studio.

## Keselamatan
- Uji roda terangkat dari lantai terlebih dahulu.
- Pastikan tegangan dan arus baterai sesuai motor serta kemampuan L298N.
- Jangan menghubungkan baterai motor ke pin 3V3 NodeMCU.
- Satukan GND baterai, L298N, dan NodeMCU.
- Jika arah motor terbalik, tukar kabel motor terkait atau balik arah di konfigurasi firmware.


## Build APK otomatis melalui GitHub

1. Buat repository baru bernama `RobotCar-ESP8266` dan pilih **Public**.
2. Ekstrak ZIP ini di komputer.
3. Upload **seluruh isi folder** ini ke halaman utama repository, termasuk folder tersembunyi `.github`.
   - Pastikan `README.md`, `WIRING.md`, `firmware/`, `android/`, dan `.github/workflows/android-apk.yml` berada langsung di tingkat teratas repository.
4. Setelah commit ke branch `main`, buka tab **Actions** di GitHub.
5. Pilih workflow **Build Android APK** dan tunggu sampai proses selesai dengan status berhasil.
6. Buka proses workflow tersebut, lalu unduh artifact `RobotCar-ESP8266-debug-apk`.
7. Ekstrak artifact ZIP. File `app-debug.apk` di dalamnya dapat dipindahkan ke HP Android untuk instalasi.

Jika Actions belum aktif, buka **Settings → Actions → General** dan izinkan Actions untuk repository.

**Catatan:** APK yang dibuat adalah APK debug untuk pengujian, bukan APK rilis bertanda tangan untuk distribusi resmi. APK tersedia setelah workflow berhasil.
