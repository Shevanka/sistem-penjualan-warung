package warung.service;

import warung.model.ItemKeranjang;
import warung.model.PesananKulakan;
import warung.model.Transaksi;
import warung.util.Rupiah;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Rekap tutup warung: omzet, laba kotor, uang kas, kasbon, dan kulakan hari ini.
 */
public class LaporanHarian {

    private final List<Transaksi> daftarTransaksi = new ArrayList<>();
    private final List<PesananKulakan> daftarKulakan = new ArrayList<>();
    private int cicilanMasuk = 0;

    public void catatPenjualan(Transaksi transaksi) {
        daftarTransaksi.add(transaksi);
    }

    public void catatKulakan(PesananKulakan pesanan) {
        daftarKulakan.add(pesanan);
    }

    public void catatCicilan(int nominal) {
        cicilanMasuk += nominal;
    }

    public int getOmzet() {
        int total = 0;
        for (Transaksi t : daftarTransaksi) {
            total += t.getTotal();
        }
        return total;
    }

    public int getLabaKotor() {
        int total = 0;
        for (Transaksi t : daftarTransaksi) {
            total += t.getLaba();
        }
        return total;
    }

    public int getPenjualanKasbon() {
        int total = 0;
        for (Transaksi t : daftarTransaksi) {
            if (!t.getMetodeBayar().isUangMasuk()) {
                total += t.getTotal();
            }
        }
        return total;
    }

    public int getBiayaKulakan() {
        int total = 0;
        for (PesananKulakan p : daftarKulakan) {
            total += p.getTotalBiaya();
        }
        return total;
    }

    /** Uang yang benar-benar masuk: penjualan tunai/QRIS + cicilan kasbon. */
    public int getUangMasuk() {
        return getOmzet() - getPenjualanKasbon() + cicilanMasuk;
    }

    public int getCicilanMasuk() {
        return cicilanMasuk;
    }

    /** Omzet per barang, diurutkan dari yang terbesar. */
    public Map<String, Integer> getOmzetPerBarang() {
        Map<String, Integer> omzet = new LinkedHashMap<>();
        for (Transaksi t : daftarTransaksi) {
            for (ItemKeranjang item : t.getKeranjang()) {
                omzet.merge(item.getBarang().getNama(), item.getSubtotal(), Integer::sum);
            }
        }
        List<Map.Entry<String, Integer>> urut = new ArrayList<>(omzet.entrySet());
        urut.sort((a, b) -> b.getValue() - a.getValue());
        Map<String, Integer> hasil = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : urut) {
            hasil.put(e.getKey(), e.getValue());
        }
        return hasil;
    }

    public List<Transaksi> getDaftarTransaksi() {
        return Collections.unmodifiableList(daftarTransaksi);
    }

    public String cetak() {
        String n = System.lineSeparator();
        StringBuilder sb = new StringBuilder();
        sb.append("=============== LAPORAN HARIAN WARUNG ===============").append(n);
        sb.append(baris("Jumlah transaksi", daftarTransaksi.size() + "")).append(n);
        sb.append(baris("Omzet penjualan", Rupiah.format(getOmzet()))).append(n);
        sb.append(baris("  - dibayar tunai/QRIS", Rupiah.format(getOmzet() - getPenjualanKasbon()))).append(n);
        sb.append(baris("  - dicatat kasbon", Rupiah.format(getPenjualanKasbon()))).append(n);
        sb.append(baris("Laba kotor", Rupiah.format(getLabaKotor()))).append(n);
        sb.append(baris("Cicilan kasbon masuk", Rupiah.format(cicilanMasuk))).append(n);
        sb.append(baris("Uang masuk", Rupiah.format(getUangMasuk()))).append(n);
        sb.append(baris("Biaya kulakan", Rupiah.format(getBiayaKulakan()))).append(n);
        sb.append(baris("Saldo kas hari ini", Rupiah.format(getUangMasuk() - getBiayaKulakan()))).append(n);
        sb.append("-- Omzet per barang (sebelum diskon) --").append(n);
        for (Map.Entry<String, Integer> e : getOmzetPerBarang().entrySet()) {
            sb.append(String.format("  %-24s %12s", e.getKey(), Rupiah.format(e.getValue()))).append(n);
        }
        return sb.toString();
    }

    private String baris(String label, String nilai) {
        return String.format("%-26s : %s", label, nilai);
    }
}
