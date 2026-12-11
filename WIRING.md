# Wiring NodeMCU ESP8266 – L298N – 2 motor

| NodeMCU | L298N | Keterangan |
|---|---|---|
| D1 / GPIO5 | ENA | PWM motor kiri |
| D5 / GPIO14 | IN1 | arah motor kiri |
| D6 / GPIO12 | IN2 | arah motor kiri |
| D2 / GPIO4 | ENB | PWM motor kanan |
| D7 / GPIO13 | IN3 | arah motor kanan |
| D0 / GPIO16 | IN4 | arah motor kanan |
| GND | GND | ground bersama |

## Motor dan catu daya
- Motor kiri ke OUT1 dan OUT2.
- Motor kanan ke OUT3 dan OUT4.
- Positif baterai motor ke terminal `12V`/`VIN` L298N (pastikan sesuai rentang modul dan motor).
- Negatif baterai ke GND L298N.
- Hubungkan GND L298N ke GND NodeMCU.
- NodeMCU dapat diberi daya melalui USB/power bank, atau melalui regulator 5 V stabil ke pin VIN/5V sesuai tipe board.

**Jumper ENA dan ENB harus dilepas** agar pin PWM NodeMCU dapat mengatur kecepatan. Jangan memberi daya motor dari pin 3V3. Jangan menganggap terminal 5V L298N selalu aman sebagai keluaran regulator; konfigurasi jumper/regulator berbeda antar modul.

## Catatan pin
Pemetaan menghindari GPIO0, GPIO2, dan GPIO15 yang menentukan mode boot ESP8266. D0/GPIO16 digunakan hanya sebagai sinyal arah, bukan PWM.
