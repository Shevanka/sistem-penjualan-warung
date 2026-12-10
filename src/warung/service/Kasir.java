package warung.service;

import warung.diskon.StrategiDiskon;
import warung.exception.PembayaranDitolakException;
import warung.exception.StokTidakCukupException;
import warung.model.ItemKeranjang;
import warung.model.Pelanggan;
import warung.model.PelangganLangganan;
import warung.model.Transaksi;
import warung.pembayaran.MetodeBayar;

import java.util.ArrayList;
import java.util.List;

/**
 * Menjalankan alur penjualan dan kasbon di meja kasir warung.
 */
public class Kasir {

    private final String namaWarung;
    private final Inventori inventori;
    private final LaporanHarian laporan;
    private final List<PelangganLangganan> daftarLangganan = new ArrayList<>();
    private int nomorUrut = 0;

    public Kasir(String namaWarung, LaporanHarian laporan) {
        this.namaWarung = namaWarung;
        this.inventori = Inventori.getInstance(); // objek yang sama dengan yang dipakai bagian lain
        this.laporan = laporan;
    }

    // ===== Pelanggan langganan =====

    public PelangganLangganan daftarkanLangganan(String nama, String noHp, int limitKasbon) {
        for (PelangganLangganan p : daftarLangganan) {
            if (p.getNama().equalsIgnoreCase(nama.trim())) {
                throw new IllegalArgumentException(nama + " sudah terdaftar");
            }
        }
        PelangganLangganan baru = new PelangganLangganan(nama, noHp, limitKasbon);
        daftarLangganan.add(baru);
        return baru;
    }

    public List<PelangganLangganan> getDaftarLangganan() {
        return new ArrayList<>(daftarLangganan);
    }

    // ===== Alur 1: Penjualan =====

    public Transaksi mulaiTransaksi(Pelanggan pelanggan) {
        nomorUrut++;
        return new Transaksi(String.format("TRX-%03d", nomorUrut), pelanggan);
    }

    public ItemKeranjang tambahBarang(Transaksi transaksi, String kode, int jumlah) throws StokTidakCukupException {
        return transaksi.tambah(inventori.cari(kode), jumlah);
    }

    /**
     * Menyelesaikan transaksi. Diskon dan metode bayar diterima sebagai interface,
     * jadi Kasir tidak perlu tahu jenis aslinya.
     */
    public Nota bayar(Transaksi transaksi, StrategiDiskon diskon, MetodeBayar metode)
            throws PembayaranDitolakException, StokTidakCukupException {
        if (transaksi.isKosong()) {
            throw new IllegalStateException("Keranjang masih kosong");
        }
        transaksi.setDiskon(diskon);

        // cek stok sekali lagi sebelum uang diterima
        for (ItemKeranjang item : transaksi.getKeranjang()) {
            if (!item.getBarang().cukup(item.getJumlah())) {
                throw new StokTidakCukupException("Stok " + item.getBarang().getNama() + " sudah tidak cukup");
            }
        }

        metode.bayar(transaksi, transaksi.getTotal()); // gagal -> exception, stok tidak berubah

        for (ItemKeranjang item : transaksi.getKeranjang()) {
            inventori.kurangiStok(item.getBarang(), item.getJumlah()); // bisa memicu observer stok
        }
        transaksi.selesaikan(metode);
        laporan.catatPenjualan(transaksi);
        return new Nota(namaWarung, transaksi);
    }

    // ===== Alur 2: Kasbon =====

    public int terimaCicilan(PelangganLangganan pelanggan, int nominal) {
        int dibayar = pelanggan.bayarUtang(nominal);
        laporan.catatCicilan(dibayar);
        return dibayar;
    }

    public int getTotalKasbonBeredar() {
        int total = 0;
        for (PelangganLangganan p : daftarLangganan) {
            total += p.getSisaUtang();
        }
        return total;
    }
}
