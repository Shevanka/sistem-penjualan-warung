package warung.service;

import warung.exception.StokTidakCukupException;
import warung.model.Barang;
import warung.model.PesananKulakan;
import warung.stok.StokListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Singleton Pattern: warung hanya punya satu tempat penyimpanan barang,
 * jadi semua bagian program memakai objek Inventori yang sama.
 * Inventori juga menjadi Subject bagi StokListener (Observer Pattern).
 */
public class Inventori {

    private static Inventori instance;

    private final List<Barang> daftarBarang = new ArrayList<>();
    private final List<StokListener> daftarListener = new ArrayList<>();

    private Inventori() {
        // constructor private supaya tidak bisa dibuat dengan new dari luar
    }

    public static Inventori getInstance() {
        if (instance == null) {
            instance = new Inventori();
        }
        return instance;
    }

    /** Mengosongkan isi inventori, dipakai saat memuat data awal dan saat pengujian. */
    public void kosongkan() {
        daftarBarang.clear();
        daftarListener.clear();
    }

    public void tambahBarang(Barang barang) {
        for (Barang b : daftarBarang) {
            if (b.getKode().equals(barang.getKode())) {
                throw new IllegalArgumentException("Kode " + barang.getKode() + " sudah dipakai");
            }
        }
        daftarBarang.add(barang);
    }

    public Barang cari(String kode) {
        for (Barang b : daftarBarang) {
            if (b.getKode().equalsIgnoreCase(kode.trim())) {
                return b;
            }
        }
        throw new IllegalArgumentException("Barang dengan kode " + kode + " tidak ada");
    }

    public void tambahListener(StokListener listener) {
        daftarListener.add(listener);
    }

    /** Mengurangi stok lalu memberi tahu semua listener jika stok mencapai batas minimum. */
    public void kurangiStok(Barang barang, int jumlah) throws StokTidakCukupException {
        barang.kurangiStok(jumlah);
        if (barang.isPerluKulakan()) {
            for (StokListener listener : daftarListener) {
                listener.stokMenipis(barang); // dynamic dispatch ke tiap observer
            }
        }
    }

    public void terimaKulakan(PesananKulakan pesanan) {
        for (Map.Entry<Barang, Integer> e : pesanan.getIsi().entrySet()) {
            e.getKey().tambahStok(e.getValue());
        }
    }

    public List<Barang> getDaftarBarang() {
        return Collections.unmodifiableList(daftarBarang);
    }
}
