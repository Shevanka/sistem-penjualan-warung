package warung.model;

import warung.diskon.StrategiDiskon;
import warung.diskon.TanpaDiskon;
import warung.exception.StokTidakCukupException;
import warung.pembayaran.MetodeBayar;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Satu transaksi penjualan. Menyimpan keranjang belanja (composition dengan ItemKeranjang),
 * strategi diskon yang dipakai, dan metode bayar setelah transaksi selesai.
 */
public class Transaksi {

    public enum Status { DRAFT, LUNAS, KASBON }

    private final String nomor;
    private final Pelanggan pelanggan;
    private final List<ItemKeranjang> keranjang = new ArrayList<>();
    private StrategiDiskon diskon = new TanpaDiskon();
    private MetodeBayar metodeBayar;
    private Status status = Status.DRAFT;
    private LocalDateTime waktu;

    public Transaksi(String nomor, Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan wajib diisi");
        }
        this.nomor = nomor;
        this.pelanggan = pelanggan;
    }

    // ===== Keranjang =====

    /**
     * Menambah barang ke keranjang. Barang yang sama digabung jadi satu baris
     * supaya harga grosir dihitung dari jumlah totalnya.
     */
    public ItemKeranjang tambah(Barang barang, int jumlah) throws StokTidakCukupException {
        pastikanMasihDraft();
        int index = cariIndex(barang);
        int total = (index >= 0) ? keranjang.get(index).getJumlah() + jumlah : jumlah;
        barang.validasiJumlah(jumlah);
        if (!barang.cukup(total)) {
            throw new StokTidakCukupException("Stok " + barang.getNama() + " tinggal " + barang.getInfoStok());
        }
        ItemKeranjang item = new ItemKeranjang(barang, total);
        if (index >= 0) {
            keranjang.set(index, item);
        } else {
            keranjang.add(item);
        }
        return item;
    }

    public void hapus(String kodeBarang) {
        pastikanMasihDraft();
        boolean terhapus = keranjang.removeIf(i -> i.getBarang().getKode().equalsIgnoreCase(kodeBarang.trim()));
        if (!terhapus) {
            throw new IllegalArgumentException("Barang " + kodeBarang + " tidak ada di keranjang");
        }
    }

    private int cariIndex(Barang barang) {
        for (int i = 0; i < keranjang.size(); i++) {
            if (keranjang.get(i).getBarang() == barang) {
                return i;
            }
        }
        return -1;
    }

    // ===== Perhitungan =====

    public int getSubtotal() {
        int total = 0;
        for (ItemKeranjang item : keranjang) {
            total += item.getSubtotal();
        }
        return total;
    }

    public int getPotongan() {
        int potongan = diskon.hitungPotongan(this); // Strategy: hasil tergantung objek diskon
        return Math.max(0, Math.min(potongan, getSubtotal()));
    }

    public int getTotal() {
        return getSubtotal() - getPotongan();
    }

    public int getModal() {
        int modal = 0;
        for (ItemKeranjang item : keranjang) {
            modal += item.getModal();
        }
        return modal;
    }

    public int getLaba() {
        return getTotal() - getModal();
    }

    // ===== Status =====

    public void setDiskon(StrategiDiskon diskon) {
        pastikanMasihDraft();
        this.diskon = (diskon == null) ? new TanpaDiskon() : diskon;
    }

    /** Dipanggil Kasir setelah pembayaran diterima. */
    public void selesaikan(MetodeBayar metode) {
        pastikanMasihDraft();
        this.metodeBayar = metode;
        this.status = metode.isUangMasuk() ? Status.LUNAS : Status.KASBON;
        this.waktu = LocalDateTime.now();
    }

    private void pastikanMasihDraft() {
        if (status != Status.DRAFT) {
            throw new IllegalStateException("Transaksi " + nomor + " sudah selesai dan tidak bisa diubah");
        }
    }

    // ===== Getter =====

    public String getNomor() {
        return nomor;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public List<ItemKeranjang> getKeranjang() {
        return Collections.unmodifiableList(keranjang);
    }

    public boolean isKosong() {
        return keranjang.isEmpty();
    }

    public StrategiDiskon getDiskon() {
        return diskon;
    }

    public MetodeBayar getMetodeBayar() {
        return metodeBayar;
    }

    public Status getStatus() {
        return status;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }
}
