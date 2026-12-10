package warung.model;

import warung.util.Rupiah;

/**
 * Satu baris di buku kasbon: utang baru atau cicilan, beserta sisa utang setelahnya.
 */
public class CatatanKasbon {

    public enum Jenis { UTANG, CICILAN }

    private final Jenis jenis;
    private final int nominal;
    private final String keterangan;
    private final int sisaSetelahnya;

    public CatatanKasbon(Jenis jenis, int nominal, String keterangan, int sisaSetelahnya) {
        this.jenis = jenis;
        this.nominal = nominal;
        this.keterangan = keterangan;
        this.sisaSetelahnya = sisaSetelahnya;
    }

    public Jenis getJenis() {
        return jenis;
    }

    public int getNominal() {
        return nominal;
    }

    public int getSisaSetelahnya() {
        return sisaSetelahnya;
    }

    @Override
    public String toString() {
        String tanda = (jenis == Jenis.UTANG) ? "+" : "-";
        return String.format("%-8s %-10s %s%-10s sisa %s", jenis, keterangan, tanda, Rupiah.format(nominal),
                Rupiah.format(sisaSetelahnya));
    }
}
