package warung.model;

import warung.util.Rupiah;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Daftar barang yang dibeli dari supplier dalam satu kali kulakan.
 */
public class PesananKulakan {

    private final String nomor;
    private final Supplier supplier;
    private final Map<Barang, Integer> isi;

    public PesananKulakan(String nomor, Supplier supplier, Map<Barang, Integer> isi) {
        if (supplier == null || isi == null || isi.isEmpty()) {
            throw new IllegalArgumentException("Supplier dan isi kulakan wajib diisi");
        }
        this.nomor = nomor;
        this.supplier = supplier;
        this.isi = new LinkedHashMap<>(isi);
    }

    public int getTotalBiaya() {
        int total = 0;
        for (Map.Entry<Barang, Integer> e : isi.entrySet()) {
            total += e.getKey().hitungModal(e.getValue()); // dynamic dispatch: timbang dihitung per kg
        }
        return total;
    }

    public String getNomor() {
        return nomor;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public Map<Barang, Integer> getIsi() {
        return Collections.unmodifiableMap(isi);
    }

    public String cetak() {
        String n = System.lineSeparator();
        StringBuilder sb = new StringBuilder();
        sb.append("Kulakan ").append(nomor).append(" ke ").append(supplier.getNama()).append(n);
        for (Map.Entry<Barang, Integer> e : isi.entrySet()) {
            Barang b = e.getKey();
            String jumlah = (b instanceof BarangTimbang) ? Rupiah.kg(e.getValue()) : e.getValue() + " pcs";
            sb.append(String.format("  %-22s %10s %12s", b.getNama(), jumlah,
                    Rupiah.format(b.hitungModal(e.getValue())))).append(n);
        }
        sb.append(String.format("  %-33s %12s", "Total biaya kulakan", Rupiah.format(getTotalBiaya())));
        return sb.toString();
    }
}
