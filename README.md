# Sistem Penjualan Warung (Java CLI)

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white) ![Tanpa library](https://img.shields.io/badge/dependencies-none-3c9a5f) ![Uji](https://img.shields.io/badge/uji-15%20lulus-3c9a5f) ![License](https://img.shields.io/badge/license-MIT-blue)

> **English summary:** A terminal point-of-sale app for a small Indonesian grocery shop (*warung*), written in plain Java to practise OOP: abstract classes, interfaces, polymorphism, and the Singleton, Strategy, and Observer patterns. It covers retail/wholesale/by-weight pricing, discounts, cash/QRIS/store-credit payments, low-stock alerts with automatic restock lists, and a daily report. A built-in test runner checks 15 scenarios.

Aplikasi terminal untuk warung kelontong: penjualan dengan harga eceran/grosir/timbangan, diskon, pembayaran tunai/QRIS/kasbon, buku kasbon pelanggan langganan, peringatan stok menipis dengan daftar kulakan otomatis, dan laporan harian.

Proyek UAS Praktikum Pemrograman Berorientasi Obyek, D4 Teknik Informatika PENS 2026. Harga dan stok adalah data simulasi.

## Link YouTube

[https://www.youtube.com/@ShevankaKurniawan](https://youtu.be/L4EaRyxp1WE)

## Alur bisnis

| Alur | Isi |
| --- | --- |
| 1. Penjualan | Keranjang belanja, barang sama digabung (harga grosir otomatis), diskon, bayar tunai/QRIS/kasbon, nota |
| 2. Kasbon | Hanya pelanggan langganan, dibatasi limit, riwayat utang dan cicilan |
| 3. Stok dan kulakan | Peringatan saat stok mencapai batas minimum, daftar kulakan otomatis, pesanan ke supplier, stok bertambah |
| Laporan | Omzet, laba kotor, kasbon, cicilan, biaya kulakan, saldo kas, omzet per barang |

## Konsep OOP

- **Abstract class & inheritance**: `Barang` -> `BarangEceran`, `BarangGrosir`, `BarangTimbang`; `Pelanggan` -> `PelangganUmum`, `PelangganLangganan`
- **Interface**: `StrategiDiskon`, `MetodeBayar`, `StokListener`
- **Polymorphism**: `hitungHarga()`, `hitungModal()`, `validasiJumlah()`, `bolehKasbon()`, `hitungPotongan()`, `bayar()`, `stokMenipis()`
- **Design pattern**: Singleton (`Inventori`), Strategy (diskon), Observer (stok menipis)
- **Relationship**: composition (`Transaksi`-`ItemKeranjang`, `PelangganLangganan`-`CatatanKasbon`), aggregation, association, dependency

### Class diagram

![Class diagram](docs/class-diagram.svg)

Sumber PlantUML: [`docs/class-diagram.puml`](docs/class-diagram.puml) · versi PNG: [`docs/class-diagram.png`](docs/class-diagram.png)

## Menjalankan

Butuh JDK 17+ (diuji dengan OpenJDK 21), tanpa library tambahan.

**Windows (Command Prompt)**

```bat
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
java -cp out warung.app.Main
java -cp out warung.test.UjiSistem
```

**Linux / macOS / Git Bash**

```bash
javac -d out $(find src -name "*.java")
java -cp out warung.app.Main
java -cp out warung.test.UjiSistem
```

Hasil pengujian yang diharapkan: `Hasil: 15 lulus, 0 gagal`.

<details>
<summary>Contoh output <code>UjiSistem</code></summary>

```
=== PENGUJIAN SISTEM PENJUALAN WARUNG ===
[LULUS] U01 Inventori.getInstance() selalu objek yang sama
[LULUS] U02 Indomie 39 pcs Rp136.500, 40 pcs harga grosir Rp128.000
[LULUS] U03 Beras 1.500 gram Rp21.000, 300 gram dan 100 gram ditolak
[LULUS] U04 Indomie 10 + 30 digabung jadi 1 baris 40 pcs seharga Rp128.000
[LULUS] U05 Gas LPG 6 pcs ditolak karena stok 5
...
[LULUS] U13 Laporan: omzet 153.000, laba 6.000, kasbon 30.000, uang masuk 143.000
[LULUS] U14 Transaksi yang sudah dibayar tidak bisa ditambah atau dibayar ulang
[LULUS] U15 Dynamic dispatch hitungModal(): telur 500 g 13.500, sabun 3 pcs 9.600, mie 40 pcs 120.000
------------------------------------------
Hasil: 15 lulus, 0 gagal
```

</details>

## Skenario demo (input persis)

1. **Penjualan**: `1`, `2`, `0`, `G01` `10`, `G01` `30`, `T01` `1000`, `T03` `300` (ditolak), `E04` `2`, `0`, diskon `3`, bayar `1` `100000` (ditolak), `y`, `1` `150000` -> peringatan stok Indomie
2. **Kasbon**: `2`, `2` (Pak Joko), `E03` `1`, `E02` `4`, `0`, `2`, `3` (ditolak limit), `y`, `2` (QRIS); lalu `2`, `1` (Bu Ani), `E03` `2`, `T02` `1000`, `0`, `2`, `3` -> kasbon diterima + peringatan gas; `3` `1` `1` (riwayat Bu Ani); `3` `2` `2` `50000` (cicilan Pak Joko)
3. **Kulakan**: `4`, `1`, `y`, lalu `1` untuk melihat stok baru
4. **Laporan**: `5`, lalu `x`, `9`, `0`

## Struktur

```
src/warung/
  app/         Main
  model/       Barang, BarangEceran, BarangGrosir, BarangTimbang, Pelanggan, PelangganUmum,
               PelangganLangganan, CatatanKasbon, ItemKeranjang, Transaksi, Supplier, PesananKulakan
  diskon/      StrategiDiskon, TanpaDiskon, DiskonLangganan, DiskonMinimalBelanja
  pembayaran/  MetodeBayar, BayarTunai, BayarQris, BayarKasbon
  stok/        StokListener, PeringatanStok, DaftarKulakan
  service/     Inventori, Kasir, Nota, LaporanHarian
  exception/   StokTidakCukupException, PembayaranDitolakException
  util/        Rupiah
  test/        UjiSistem
docs/          class diagram (puml, png, svg)
```

## Lisensi

[MIT](LICENSE) © 2026 Shevanka Bagus Dwiyudi Kurniawan
