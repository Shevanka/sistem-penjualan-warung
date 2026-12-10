package warung.app;

import warung.diskon.DiskonLangganan;
import warung.diskon.DiskonMinimalBelanja;
import warung.diskon.StrategiDiskon;
import warung.diskon.TanpaDiskon;
import warung.exception.PembayaranDitolakException;
import warung.exception.StokTidakCukupException;
import warung.model.Barang;
import warung.model.BarangEceran;
import warung.model.BarangGrosir;
import warung.model.BarangTimbang;
import warung.model.CatatanKasbon;
import warung.model.ItemKeranjang;
import warung.model.Pelanggan;
import warung.model.PelangganLangganan;
import warung.model.PelangganUmum;
import warung.model.PesananKulakan;
import warung.model.Supplier;
import warung.model.Transaksi;
import warung.pembayaran.BayarKasbon;
import warung.pembayaran.BayarQris;
import warung.pembayaran.BayarTunai;
import warung.pembayaran.MetodeBayar;
import warung.service.Inventori;
import warung.service.Kasir;
import warung.service.LaporanHarian;
import warung.service.Nota;
import warung.stok.DaftarKulakan;
import warung.stok.PeringatanStok;
import warung.util.Rupiah;

import java.util.List;
import java.util.Scanner;

/**
 * Menu terminal Sistem Penjualan Warung.
 */
public class Main {

    private static final String NAMA_WARUNG = "Warung Berkah";

    private final Inventori inventori = Inventori.getInstance();
    private final LaporanHarian laporan = new LaporanHarian();
    private final Kasir kasir = new Kasir(NAMA_WARUNG, laporan);
    private final DaftarKulakan daftarKulakan = new DaftarKulakan();
    private final Supplier[] daftarSupplier = {
        new Supplier("CV Sumber Rejeki", "031-5551234"),
        new Supplier("Agen Gas Pak Darto", "081331112222")
    };
    private final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        Main app = new Main();
        app.muatDataAwal();
        app.jalankan();
    }

    private void muatDataAwal() {
        inventori.kosongkan();
        inventori.tambahListener(new PeringatanStok());
        inventori.tambahListener(daftarKulakan);
        // harga simulasi
        inventori.tambahBarang(new BarangGrosir("G01", "Indomie Goreng", 3000, 3500, 60, 20, 40, 3200));
        inventori.tambahBarang(new BarangGrosir("G02", "Aqua 600 ml", 2700, 3500, 48, 12, 24, 3000));
        inventori.tambahBarang(new BarangEceran("E01", "Teh Pucuk 350 ml", 3300, 4000, 24, 6));
        inventori.tambahBarang(new BarangEceran("E02", "Kopi Kapal Api sachet", 1100, 1500, 60, 20));
        inventori.tambahBarang(new BarangEceran("E03", "Gas LPG 3 kg", 19000, 22000, 5, 2));
        inventori.tambahBarang(new BarangEceran("E04", "Sabun Lifebuoy", 3200, 4000, 12, 4));
        inventori.tambahBarang(new BarangTimbang("T01", "Beras Premium", 12000, 14000, 25000, 5000));
        inventori.tambahBarang(new BarangTimbang("T02", "Telur Ayam", 27000, 30000, 5000, 2000));
        inventori.tambahBarang(new BarangTimbang("T03", "Gula Pasir", 16000, 18000, 4000, 2000));

        kasir.daftarkanLangganan("Bu Ani", "081234500001", 200000);
        PelangganLangganan joko = kasir.daftarkanLangganan("Pak Joko", "081234500002", 100000);
        joko.tambahUtang(85000, "Saldo awal");
    }

    private void jalankan() {
        boolean selesai = false;
        while (!selesai) {
            System.out.println();
            System.out.println("===== SISTEM PENJUALAN " + NAMA_WARUNG.toUpperCase() + " =====");
            System.out.println("1. Daftar barang");
            System.out.println("2. Transaksi penjualan");
            System.out.println("3. Kasbon pelanggan");
            System.out.println("4. Kulakan (restock)");
            System.out.println("5. Laporan harian");
            System.out.println("0. Keluar");
            int pilihan = bacaAngka("Pilih menu: ");
            try {
                switch (pilihan) {
                    case 1: tampilkanBarang(); break;
                    case 2: menuPenjualan(); break;
                    case 3: menuKasbon(); break;
                    case 4: menuKulakan(); break;
                    case 5: System.out.print(laporan.cetak()); break;
                    case 0:
                        System.out.println("Warung tutup. Terima kasih!");
                        selesai = true;
                        break;
                    default:
                        System.out.println("Pilihan tidak valid");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Gagal: " + e.getMessage());
            }
        }
    }

    // ===== 1. Daftar barang =====

    private void tampilkanBarang() {
        System.out.println("Kode Nama                   Jenis    Harga                         Stok");
        for (Barang b : inventori.getDaftarBarang()) {
            System.out.println(b); // toString() memanggil getJenis(), getInfoHarga(), getInfoStok() milik subclass
        }
    }

    // ===== 2. Alur penjualan =====

    private void menuPenjualan() {
        Pelanggan pelanggan = pilihPelanggan();
        if (pelanggan == null) {
            return;
        }
        Transaksi trx = kasir.mulaiTransaksi(pelanggan);
        System.out.println(trx.getNomor() + " untuk " + pelanggan + ". Ketik 0 pada kode barang jika selesai.");
        while (true) {
            String kode = bacaTeks("Kode barang: ");
            if (kode.equals("0")) {
                break;
            }
            if (kode.isEmpty()) {
                continue;
            }
            try {
                Barang barang = inventori.cari(kode);
                int jumlah = bacaAngka("Jumlah (" + barang.getSatuan() + "): ");
                ItemKeranjang item = kasir.tambahBarang(trx, kode, jumlah);
                System.out.println("  + " + item);
            } catch (StokTidakCukupException | IllegalArgumentException e) {
                System.out.println("  Gagal: " + e.getMessage());
            }
        }
        if (trx.isKosong()) {
            System.out.println("Keranjang kosong, transaksi dibatalkan.");
            return;
        }
        System.out.println("--- Keranjang " + trx.getNomor() + " ---");
        for (ItemKeranjang item : trx.getKeranjang()) {
            System.out.println("  " + item);
        }
        System.out.println("  Subtotal " + Rupiah.format(trx.getSubtotal()));

        StrategiDiskon diskon = pilihDiskon();
        boolean ulang = true;
        while (ulang) {
            MetodeBayar metode = pilihMetodeBayar();
            if (metode == null) {
                return;
            }
            try {
                Nota nota = kasir.bayar(trx, diskon, metode); // diskon & metode dikirim sebagai interface
                System.out.println(nota.cetak());
                ulang = false;
            } catch (PembayaranDitolakException | StokTidakCukupException e) {
                System.out.println("Pembayaran ditolak: " + e.getMessage());
                ulang = bacaTeks("Coba metode lain? (y/n): ").equalsIgnoreCase("y");
                if (!ulang) {
                    System.out.println("Transaksi " + trx.getNomor() + " dibatalkan.");
                }
            }
        }
    }

    private Pelanggan pilihPelanggan() {
        List<PelangganLangganan> langganan = kasir.getDaftarLangganan();
        System.out.println("0. Pembeli umum");
        for (int i = 0; i < langganan.size(); i++) {
            System.out.println((i + 1) + ". " + langganan.get(i).getNama() + " (langganan)");
        }
        int p = bacaAngka("Pilih pembeli: ");
        if (p == 0) {
            return new PelangganUmum();
        }
        if (p < 1 || p > langganan.size()) {
            System.out.println("Pembeli tidak valid");
            return null;
        }
        return langganan.get(p - 1);
    }

    private StrategiDiskon pilihDiskon() {
        StrategiDiskon[] pilihan = {
            new TanpaDiskon(),
            new DiskonLangganan(),
            new DiskonMinimalBelanja(100000, 5000)
        };
        for (int i = 0; i < pilihan.length; i++) {
            System.out.println((i + 1) + ". " + pilihan[i].getNama());
        }
        int d = bacaAngka("Pilih diskon: ");
        if (d < 1 || d > pilihan.length) {
            System.out.println("Pilihan tidak valid, dipakai tanpa diskon");
            return pilihan[0];
        }
        return pilihan[d - 1];
    }

    private MetodeBayar pilihMetodeBayar() {
        System.out.println("1. Tunai   2. QRIS   3. Kasbon");
        int m = bacaAngka("Metode bayar: ");
        switch (m) {
            case 1: return new BayarTunai(bacaAngka("Uang diterima: "));
            case 2: return new BayarQris();
            case 3: return new BayarKasbon();
            default:
                System.out.println("Metode tidak valid, transaksi dibatalkan");
                return null;
        }
    }

    // ===== 3. Alur kasbon =====

    private void menuKasbon() {
        List<PelangganLangganan> langganan = kasir.getDaftarLangganan();
        System.out.println("--- Buku Kasbon ---");
        for (int i = 0; i < langganan.size(); i++) {
            System.out.println((i + 1) + ". " + langganan.get(i).getRingkasanKasbon());
        }
        System.out.println("Total kasbon beredar: " + Rupiah.format(kasir.getTotalKasbonBeredar()));
        System.out.println("1. Lihat riwayat   2. Bayar cicilan   3. Daftar langganan baru   0. Kembali");
        int aksi = bacaAngka("Pilih aksi: ");
        if (aksi == 1 || aksi == 2) {
            int n = bacaAngka("Nomor pelanggan: ");
            if (n < 1 || n > langganan.size()) {
                System.out.println("Nomor tidak valid");
                return;
            }
            PelangganLangganan p = langganan.get(n - 1);
            if (aksi == 1) {
                System.out.println("Riwayat kasbon " + p.getNama() + ":");
                for (CatatanKasbon c : p.getRiwayatKasbon()) {
                    System.out.println("  " + c);
                }
            } else {
                int dibayar = kasir.terimaCicilan(p, bacaAngka("Nominal cicilan: "));
                System.out.println("Cicilan " + Rupiah.format(dibayar) + " diterima. Sisa utang "
                        + p.getNama() + " " + Rupiah.format(p.getSisaUtang()));
            }
        } else if (aksi == 3) {
            String nama = bacaTeks("Nama: ");
            String hp = bacaTeks("No. HP: ");
            int limit = bacaAngka("Limit kasbon: ");
            PelangganLangganan baru = kasir.daftarkanLangganan(nama, hp, limit);
            System.out.println(baru.getNama() + " terdaftar dengan limit " + Rupiah.format(baru.getLimitKasbon()));
        }
    }

    // ===== 4. Alur kulakan =====

    private void menuKulakan() {
        if (daftarKulakan.isKosong()) {
            System.out.println("Belum ada barang yang perlu dikulak.");
            return;
        }
        System.out.println("--- Daftar Kulakan ---");
        for (Barang b : daftarKulakan.getDaftar()) {
            String saran = (b instanceof BarangTimbang) ? Rupiah.kg(daftarKulakan.hitungSaranJumlah(b))
                    : daftarKulakan.hitungSaranJumlah(b) + " pcs";
            System.out.println("  " + b.getNama() + " (stok " + b.getInfoStok() + ") -> beli " + saran);
        }
        for (int i = 0; i < daftarSupplier.length; i++) {
            System.out.println((i + 1) + ". " + daftarSupplier[i]);
        }
        int s = bacaAngka("Kulakan ke supplier: ");
        if (s < 1 || s > daftarSupplier.length) {
            System.out.println("Supplier tidak valid");
            return;
        }
        PesananKulakan pesanan = daftarKulakan.buatPesanan(daftarSupplier[s - 1]);
        System.out.println(pesanan.cetak());
        if (bacaTeks("Barang sudah diterima? (y/n): ").equalsIgnoreCase("y")) {
            daftarKulakan.tandaiDiterima(pesanan, inventori);
            laporan.catatKulakan(pesanan);
            System.out.println("Stok diperbarui:");
            for (Barang b : pesanan.getIsi().keySet()) {
                System.out.println("  " + b.getNama() + " sekarang " + b.getInfoStok());
            }
        } else {
            System.out.println("Kulakan ditunda, daftar tetap disimpan.");
        }
    }

    // ===== Helper input =====

    private int bacaAngka(String pesan) {
        while (true) {
            System.out.print(pesan);
            if (!input.hasNextLine()) {
                return 0;
            }
            String baris = input.nextLine().trim();
            try {
                return Integer.parseInt(baris);
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka");
            }
        }
    }

    private String bacaTeks(String pesan) {
        System.out.print(pesan);
        if (!input.hasNextLine()) {
            return "0";
        }
        return input.nextLine().trim();
    }
}
