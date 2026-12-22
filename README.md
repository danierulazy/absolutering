# The 14 Absolute Rings — Tahap 1

## Build `.jar`
Butuh internet (unduhan pertama cukup besar).

**Di PC:** pasang JDK 17, lalu `gradlew.bat build` (Windows) atau `./gradlew build`.
Hasil: `build/libs/absoluterings-1.20.1-0.1.0.jar`

**Tanpa setup lokal:** upload isi folder ini (termasuk `.github`) ke repo GitHub,
buka tab Actions, lalu unduh artifact `absoluterings-jar`.

## Pasang
Forge 1.20.1 (47.x). Taruh jar mod dan **GeckoLib 4.4.x (Forge 1.20.1)** di folder `mods`.
Uji dari source: `./gradlew runClient`.

## Kontrol
`R` GUI cincin, `V` gestur merapal. Cincin ada di tab Creative.

## Checklist uji
1. Tangan kosong first-person: 5 jari terlihat dan bergerak halus.
2. F5: jari muncul di kedua tangan; coba skin Steve dan Alex (slim).
3. Pasang 14 cincin; yang sejenis tidak bisa dipasang dua kali.
4. Pegang pedang/blok: tangan mengepal (posisi first-person mungkin perlu disetel).
5. Mati, respawn, pindah dimensi, relog: cincin tetap ada.
6. LAN/server: pemain lain melihat cincinmu.

## Batasan Tahap 1
- Cincin masih berbentuk dasar (pita, garis aksen, batu inti, halo, partikel).
  Simbol, ornamen unik, dan lambang rahasia belum dibuat.
- Model `.geo.json` belum ada; GeckoLib baru disiapkan untuk Guardian.
- Saat memegang item first-person, lengan hanya muncul jika tangan itu memakai cincin,
  dan belum menggenggam item secara presisi.
- Mod lain yang mengubah model pemain/first-person dapat bentrok.
