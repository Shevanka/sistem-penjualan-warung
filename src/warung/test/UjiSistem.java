package warung.test;

import warung.diskon.DiskonLangganan;
import warung.diskon.DiskonMinimalBelanja;
import warung.diskon.TanpaDiskon;
import warung.exception.PembayaranDitolakException;
import warung.exception.StokTidakCukupException;
import warung.model.Barang;
import warung.model.BarangEceran;
import warung.model.BarangGrosir;
import warung.model.BarangTimbang;
import warung.model.PelangganLangganan;
import warung.model.PelangganUmum;
import warung.model.PesananKulakan;
import warung.model.Supplier;
import warung.model.Transaksi;
import warung.pembayaran.BayarKasbon;
import warung.pembayaran.BayarQris;
import warung.pembayaran.BayarTunai;
import warung.service.Inventori;
import warung.service.Kasir;
import warung.service.LaporanHarian;
import warung.stok.DaftarKulakan;
import warung.stok.PeringatanStok;

/**
 * Pengujian otomatis tanpa library tambahan. Setiap uji menyiapkan data baru.
 */
public class UjiSistem {

    private static int lulus = 0;
    private static int gagal = 0;

    private static Inventori inventori;
    private static LaporanHarian laporan;
    private static Kasir kasir;
    private static DaftarKulakan daftarKulakan;
    private static PeringatanStok peringatan;
    private static PelangganLangganan ani;
    private static PelangganLangganan joko;

    public static void main(String[] args) throws Exception {
        System.out.println("=== PENGUJIAN SISTEM PENJUALAN WARUNG ===");
        u01Singleton();
        u02HargaGrosir();
        u03HargaTimbang();
        u04KeranjangDigabung();
        u05StokTidakCukup();
        u06StrategiDiskon();
        u07TunaiKurang();
        u08TunaiBerhasil();
        u09Kasbon();
        u10Cicilan();
        u11ObserverStok();
        u12Kulakan();
        u13Laporan();
        u14TransaksiTerkunci();
        u15ModalTimbang();
        System.out.println("------------------------------------------");
        System.out.println("Hasil: " + lulus + " lulus, " + gagal + " gagal");
        if (gagal > 0) {
            System.exit(1);
        }
    }

    private static void siapkan() {
        inventori = Inventori.getInstance();
        inventori.kosongkan();
        peringatan = new PeringatanStok();
        daftarKulakan = new DaftarKulakan();
        inventori.tambahListener(peringatan);
        inventori.tambahListener(daftarKulakan);
        inventori.tambahBarang(new BarangGrosir("G01", "Indomie Goreng", 3000, 3500, 60, 20, 40, 3200));
        inventori.tambahBarang(new BarangEceran("E03", "Gas LPG 3 kg", 19000, 22000, 5, 2));
        inventori.tambahBarang(new BarangEceran("E04", "Sabun Lifebuoy", 3200, 4000, 12, 4));
        inventori.tambahBarang(new BarangTimbang("T01", "Beras Premium", 12000, 14000, 25000, 5000));
        inventori.tambahBarang(new BarangTimbang("T02", "Telur Ayam", 27000, 30000, 5000, 2000));
        laporan = new LaporanHarian();
        kasir = new Kasir("Warung Uji", laporan);
        ani = kasir.daftarkanLangganan("Bu Ani", "081234500001", 200000);
        joko = kasir.daftarkanLangganan("Pak Joko", "081234500002", 100000);
        joko.tambahUtang(85000, "Saldo awal");
    }

    private static void cek(String nama, boolean kondisi) {
        if (kondisi) {
            lulus++;
            System.out.println("[LULUS] " + nama);
        } else {
            gagal++;
            System.out.println("[GAGAL] " + nama);
        }
    }

    private static void u01Singleton() {
        cek("U01 Inventori.getInstance() selalu objek yang sama",
                Inventori.getInstance() == Inventori.getInstance());
    }

    private static void u02HargaGrosir() {
        siapkan();
        Barang mie = inventori.cari("G01");
        cek("U02 Indomie 39 pcs Rp136.500, 40 pcs harga grosir Rp128.000",
                mie.hitungHarga(39) == 136500 && mie.hitungHarga(40) == 128000);
    }

    private static void u03HargaTimbang() {
        siapkan();
        Barang beras = inventori.cari("T01");
        boolean tolak300 = false;
        boolean tolak100 = false;
        try { beras.validasiJumlah(300); } catch (IllegalArgumentException e) { tolak300 = true; }
        try { beras.validasiJumlah(100); } catch (IllegalArgumentException e) { tolak100 = true; }
        cek("U03 Beras 1.500 gram Rp21.000, 300 gram dan 100 gram ditolak",
                beras.hitungHarga(1500) == 21000 && tolak300 && tolak100);
    }

    private static void u04KeranjangDigabung() throws Exception {
        siapkan();
        Transaksi t = kasir.mulaiTransaksi(new PelangganUmum());
        kasir.tambahBarang(t, "G01", 10);
        kasir.tambahBarang(t, "G01", 30);
        cek("U04 Indomie 10 + 30 digabung jadi 1 baris 40 pcs seharga Rp128.000",
                t.getKeranjang().size() == 1 && t.getKeranjang().get(0).getJumlah() == 40
                && t.getSubtotal() == 128000);
    }

    private static void u05StokTidakCukup() {
        siapkan();
        Transaksi t = kasir.mulaiTransaksi(new PelangganUmum());
        boolean ditolak = false;
        try {
            kasir.tambahBarang(t, "E03", 6);
        } catch (StokTidakCukupException e) {
            ditolak = true;
        }
        cek("U05 Gas LPG 6 pcs ditolak karena stok 5", ditolak && t.isKosong());
    }

    private static void u06StrategiDiskon() throws Exception {
        siapkan();
        Transaksi umum = kasir.mulaiTransaksi(new PelangganUmum());
        kasir.tambahBarang(umum, "G01", 40);   // 128.000
        kasir.tambahBarang(umum, "T01", 1000); // 14.000
        kasir.tambahBarang(umum, "E04", 2);    // 8.000 -> subtotal 150.000
        Transaksi langganan = kasir.mulaiTransaksi(ani);
        kasir.tambahBarang(langganan, "G01", 40);
        kasir.tambahBarang(langganan, "T01", 1000);
        kasir.tambahBarang(langganan, "E04", 2);
        cek("U06 Diskon: tanpa 0, promo min 100rb 5.000, langganan umum 0, langganan Bu Ani 7.500",
                new TanpaDiskon().hitungPotongan(umum) == 0
                && new DiskonMinimalBelanja(100000, 5000).hitungPotongan(umum) == 5000
                && new DiskonLangganan().hitungPotongan(umum) == 0
                && new DiskonLangganan().hitungPotongan(langganan) == 7500);
    }

    private static void u07TunaiKurang() throws Exception {
        siapkan();
        Transaksi t = kasir.mulaiTransaksi(new PelangganUmum());
        kasir.tambahBarang(t, "E03", 1);
        boolean ditolak = false;
        try {
            kasir.bayar(t, new TanpaDiskon(), new BayarTunai(20000));
        } catch (PembayaranDitolakException e) {
            ditolak = true;
        }
        cek("U07 Tunai Rp20.000 untuk Rp22.000 ditolak, stok dan laporan tidak berubah",
                ditolak && inventori.cari("E03").getStok() == 5
                && t.getStatus() == Transaksi.Status.DRAFT && laporan.getDaftarTransaksi().isEmpty());
    }

    private static void u08TunaiBerhasil() throws Exception {
        siapkan();
        Transaksi t = kasir.mulaiTransaksi(new PelangganUmum());
        kasir.tambahBarang(t, "E03", 1);
        BayarTunai tunai = new BayarTunai(50000);
        kasir.bayar(t, new TanpaDiskon(), tunai);
        cek("U08 Tunai Rp50.000: kembali Rp28.000, stok gas 4, status LUNAS",
                tunai.getKembalian() == 28000 && inventori.cari("E03").getStok() == 4
                && t.getStatus() == Transaksi.Status.LUNAS);
    }

    private static void u09Kasbon() throws Exception {
        siapkan();
        Transaksi umum = kasir.mulaiTransaksi(new PelangganUmum());
        kasir.tambahBarang(umum, "E04", 1);
        boolean umumDitolak = false;
        try { kasir.bayar(umum, new TanpaDiskon(), new BayarKasbon()); }
        catch (PembayaranDitolakException e) { umumDitolak = true; }

        Transaksi tJoko = kasir.mulaiTransaksi(joko);
        kasir.tambahBarang(tJoko, "E03", 1);   // 22.000, utang 85.000 + 22.000 > 100.000
        boolean lewatLimit = false;
        try { kasir.bayar(tJoko, new TanpaDiskon(), new BayarKasbon()); }
        catch (PembayaranDitolakException e) { lewatLimit = true; }

        Transaksi tAni = kasir.mulaiTransaksi(ani);
        kasir.tambahBarang(tAni, "E03", 2);    // 44.000
        kasir.bayar(tAni, new TanpaDiskon(), new BayarKasbon());
        cek("U09 Kasbon: umum ditolak, Pak Joko lewat limit ditolak, Bu Ani Rp44.000 tercatat",
                umumDitolak && lewatLimit && joko.getSisaUtang() == 85000
                && ani.getSisaUtang() == 44000 && tAni.getStatus() == Transaksi.Status.KASBON);
    }

    private static void u10Cicilan() {
        siapkan();
        int dibayar1 = kasir.terimaCicilan(joko, 50000);
        int dibayar2 = kasir.terimaCicilan(joko, 50000); // sisa hanya 35.000
        cek("U10 Cicilan Pak Joko 50rb lalu 50rb: yang dipakai 50.000 + 35.000, utang lunas",
                dibayar1 == 50000 && dibayar2 == 35000 && joko.getSisaUtang() == 0
                && laporan.getCicilanMasuk() == 85000 && joko.getRiwayatKasbon().size() == 3);
    }

    private static void u11ObserverStok() throws Exception {
        siapkan();
        Transaksi t1 = kasir.mulaiTransaksi(new PelangganUmum());
        kasir.tambahBarang(t1, "E03", 3);  // stok 5 -> 2 (= minimum)
        kasir.bayar(t1, new TanpaDiskon(), new BayarQris());
        Transaksi t2 = kasir.mulaiTransaksi(new PelangganUmum());
        kasir.tambahBarang(t2, "E03", 1);  // stok 2 -> 1, observer dipanggil lagi
        kasir.bayar(t2, new TanpaDiskon(), new BayarQris());
        cek("U11 Observer: 2 peringatan stok gas, gas masuk daftar kulakan sekali saja",
                peringatan.getRiwayat().size() == 2 && daftarKulakan.getDaftar().size() == 1
                && daftarKulakan.getDaftar().get(0).getKode().equals("E03"));
    }

    private static void u12Kulakan() throws Exception {
        siapkan();
        Transaksi t = kasir.mulaiTransaksi(new PelangganUmum());
        kasir.tambahBarang(t, "E03", 3);
        kasir.bayar(t, new TanpaDiskon(), new BayarQris());
        PesananKulakan p = daftarKulakan.buatPesanan(new Supplier("Agen Gas", "08123"));
        daftarKulakan.tandaiDiterima(p, inventori);
        cek("U12 Kulakan gas: saran 4 pcs, biaya Rp76.000, stok jadi 6, daftar kosong",
                p.getIsi().get(inventori.cari("E03")) == 4 && p.getTotalBiaya() == 76000
                && inventori.cari("E03").getStok() == 6 && daftarKulakan.isKosong());
    }

    private static void u13Laporan() throws Exception {
        siapkan();
        Transaksi t1 = kasir.mulaiTransaksi(new PelangganUmum());
        kasir.tambahBarang(t1, "G01", 40);   // 128.000, modal 120.000
        kasir.bayar(t1, new DiskonMinimalBelanja(100000, 5000), new BayarTunai(150000)); // total 123.000
        Transaksi t2 = kasir.mulaiTransaksi(ani);
        kasir.tambahBarang(t2, "T02", 1000); // 30.000, modal 27.000
        kasir.bayar(t2, new TanpaDiskon(), new BayarKasbon());
        kasir.terimaCicilan(joko, 20000);
        cek("U13 Laporan: omzet 153.000, laba 6.000, kasbon 30.000, uang masuk 143.000",
                laporan.getOmzet() == 153000 && laporan.getLabaKotor() == 6000
                && laporan.getPenjualanKasbon() == 30000 && laporan.getUangMasuk() == 143000);
    }

    private static void u14TransaksiTerkunci() throws Exception {
        siapkan();
        Transaksi t = kasir.mulaiTransaksi(new PelangganUmum());
        kasir.tambahBarang(t, "E04", 1);
        kasir.bayar(t, new TanpaDiskon(), new BayarQris());
        boolean tambahDitolak = false;
        boolean bayarUlangDitolak = false;
        try { kasir.tambahBarang(t, "E04", 1); } catch (IllegalStateException e) { tambahDitolak = true; }
        try { kasir.bayar(t, new TanpaDiskon(), new BayarQris()); } catch (IllegalStateException e) { bayarUlangDitolak = true; }
        cek("U14 Transaksi yang sudah dibayar tidak bisa ditambah atau dibayar ulang",
                tambahDitolak && bayarUlangDitolak);
    }

    private static void u15ModalTimbang() {
        siapkan();
        Barang[] barang = {inventori.cari("T02"), inventori.cari("E04"), inventori.cari("G01")};
        int[] jumlah = {500, 3, 40};
        int[] diharapkan = {13500, 9600, 120000};
        boolean benar = true;
        for (int i = 0; i < barang.length; i++) {
            if (barang[i].hitungModal(jumlah[i]) != diharapkan[i]) { // tipe variabel Barang
                benar = false;
            }
        }
        cek("U15 Dynamic dispatch hitungModal(): telur 500 g 13.500, sabun 3 pcs 9.600, mie 40 pcs 120.000",
                benar);
    }
}
