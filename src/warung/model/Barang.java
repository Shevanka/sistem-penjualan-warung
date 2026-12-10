package warung.model;

import warung.exception.StokTidakCukupException;
import warung.util.Rupiah;

/**
 * Induk semua barang dagangan warung. Cara menghitung harga dan modal berbeda
 * untuk barang eceran, grosir, dan timbangan, jadi dibuat abstract.
 */
public abstract class Barang {

    private final String kode;
    private final String nama;
    private int hargaBeli;
    private int hargaJual;
    private int stok;
    private final int stokMinimum;

    protected Barang(String kode, String nama, int hargaBeli, int hargaJual, int stok, int stokMinimum) {
        if (kode == null || kode.isBlank() || nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Kode dan nama barang wajib diisi");
        }
        if (hargaBeli <= 0 || hargaJual <= 0) {
            throw new IllegalArgumentException("Harga beli dan harga jual harus lebih dari 0");
        }
        if (hargaJual < hargaBeli) {
            throw new IllegalArgumentException("Harga jual " + nama + " tidak boleh di bawah harga beli");
        }
        if (stok < 0 || stokMinimum < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.kode = kode.toUpperCase();
        this.nama = nama;
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
    }

    // ===== Method abstract =====

    /** Harga jual untuk sejumlah barang (pcs atau gram, tergantung jenis). */
    public abstract int hitungHarga(int jumlah);

    /** Modal (harga beli) untuk sejumlah barang, dipakai menghitung laba. */
    public abstract int hitungModal(int jumlah);

    public abstract String getJenis();

    /** Satuan jumlah, misalnya "pcs" atau "gram". */
    public abstract String getSatuan();

    // ===== Method yang bisa di-override =====

    public void validasiJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
    }

    public String getInfoStok() {
        return stok + " " + getSatuan();
    }

    public String getInfoHarga() {
        return Rupiah.format(hargaJual) + "/" + getSatuan();
    }

    // ===== Stok =====

    public boolean cukup(int jumlah) {
        return stok >= jumlah;
    }

    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        validasiJumlah(jumlah);
        if (stok < jumlah) {
            throw new StokTidakCukupException("Stok " + nama + " tinggal " + getInfoStok());
        }
        stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah tambahan stok harus lebih dari 0");
        }
        stok += jumlah;
    }

    public boolean isPerluKulakan() {
        return stok <= stokMinimum;
    }

    // ===== Getter & setter =====

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public int getHargaBeli() {
        return hargaBeli;
    }

    public int getHargaJual() {
        return hargaJual;
    }

    public void ubahHarga(int hargaBeliBaru, int hargaJualBaru) {
        if (hargaBeliBaru <= 0 || hargaJualBaru < hargaBeliBaru) {
            throw new IllegalArgumentException("Harga tidak valid");
        }
        this.hargaBeli = hargaBeliBaru;
        this.hargaJual = hargaJualBaru;
    }

    public int getStok() {
        return stok;
    }

    public int getStokMinimum() {
        return stokMinimum;
    }

    @Override
    public String toString() {
        return String.format("%-4s %-22s %-8s %-29s stok %s", kode, nama, getJenis(), getInfoHarga(), getInfoStok());
    }
}
