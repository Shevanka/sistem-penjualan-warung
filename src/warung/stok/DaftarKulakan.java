package warung.stok;

import warung.model.Barang;
import warung.model.BarangTimbang;
import warung.model.PesananKulakan;
import warung.model.Supplier;
import warung.service.Inventori;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Catatan belanja kulakan. Barang otomatis masuk ke daftar ini setiap kali
 * stoknya menipis (sebagai observer Inventori).
 */
public class DaftarKulakan implements StokListener {

    private final Set<Barang> daftar = new LinkedHashSet<>();
    private int nomorUrut = 0;

    @Override
    public void stokMenipis(Barang barang) {
        daftar.add(barang); // Set: barang yang sama tidak tercatat dua kali
    }

    /** Saran jumlah kulakan: stok dikembalikan ke 3x batas minimum. */
    public int hitungSaranJumlah(Barang barang) {
        int kebutuhan = barang.getStokMinimum() * 3 - barang.getStok();
        if (barang instanceof BarangTimbang) {
            kebutuhan = ((kebutuhan + 999) / 1000) * 1000; // dibulatkan ke atas per 1 kg
        }
        return Math.max(kebutuhan, 1);
    }

    public PesananKulakan buatPesanan(Supplier supplier) {
        if (daftar.isEmpty()) {
            throw new IllegalStateException("Daftar kulakan masih kosong");
        }
        Map<Barang, Integer> isi = new LinkedHashMap<>();
        for (Barang b : daftar) {
            isi.put(b, hitungSaranJumlah(b));
        }
        nomorUrut++;
        return new PesananKulakan(String.format("KLK-%03d", nomorUrut), supplier, isi);
    }

    /** Barang yang sudah diterima dicoret dari daftar. */
    public void tandaiDiterima(PesananKulakan pesanan, Inventori inventori) {
        inventori.terimaKulakan(pesanan);
        daftar.removeAll(pesanan.getIsi().keySet());
    }

    public List<Barang> getDaftar() {
        return new ArrayList<>(daftar);
    }

    public boolean isKosong() {
        return daftar.isEmpty();
    }
}
