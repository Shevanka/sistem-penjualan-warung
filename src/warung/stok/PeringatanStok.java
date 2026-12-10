package warung.stok;

import warung.model.Barang;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Menampilkan peringatan ke kasir saat stok menipis.
 */
public class PeringatanStok implements StokListener {

    private final List<String> riwayat = new ArrayList<>();

    @Override
    public void stokMenipis(Barang barang) {
        String pesan = "Stok " + barang.getNama() + " tinggal " + barang.getInfoStok() + ", segera kulakan!";
        riwayat.add(pesan);
        System.out.println("  [PERINGATAN] " + pesan);
    }

    public List<String> getRiwayat() {
        return Collections.unmodifiableList(riwayat);
    }
}
