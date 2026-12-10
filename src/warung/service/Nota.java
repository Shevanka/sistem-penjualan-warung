package warung.service;

import warung.model.ItemKeranjang;
import warung.model.Transaksi;
import warung.util.Rupiah;

import java.time.format.DateTimeFormatter;

/**
 * Nota belanja yang diberikan ke pembeli.
 */
public class Nota {

    private static final String GARIS = "----------------------------------------------------";
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String namaWarung;
    private final Transaksi transaksi;

    public Nota(String namaWarung, Transaksi transaksi) {
        this.namaWarung = namaWarung;
        this.transaksi = transaksi;
    }

    public String cetak() {
        String n = System.lineSeparator();
        Transaksi t = transaksi;
        StringBuilder sb = new StringBuilder();
        sb.append(GARIS).append(n);
        sb.append("  NOTA ").append(namaWarung.toUpperCase()).append(n);
        sb.append("  ").append(t.getNomor()).append("  ").append(t.getWaktu().format(FORMAT)).append(n);
        sb.append("  Pembeli: ").append(t.getPelanggan()).append(n);
        sb.append(GARIS).append(n);
        for (ItemKeranjang item : t.getKeranjang()) {
            sb.append("  ").append(item).append(n);
        }
        sb.append(GARIS).append(n);
        sb.append(baris("Subtotal", t.getSubtotal())).append(n);
        if (t.getPotongan() > 0) {
            sb.append(String.format("  %-37s %12s", t.getDiskon().getNama(),
                    "-" + Rupiah.format(t.getPotongan()))).append(n);
        }
        sb.append(baris("TOTAL", t.getTotal())).append(n);
        sb.append("  Bayar  : ").append(t.getMetodeBayar().getNama()).append(n);
        sb.append("  ").append(t.getMetodeBayar().getKeterangan()).append(n);
        sb.append(GARIS);
        return sb.toString();
    }

    private String baris(String label, int nominal) {
        return String.format("  %-37s %12s", label, Rupiah.format(nominal));
    }

    public Transaksi getTransaksi() {
        return transaksi;
    }
}
