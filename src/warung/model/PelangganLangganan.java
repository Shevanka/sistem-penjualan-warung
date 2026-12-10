package warung.model;

import warung.util.Rupiah;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tetangga/pelanggan tetap yang boleh kasbon sampai batas limit
 * dan mendapat potongan 5% saat memakai diskon langganan.
 */
public class PelangganLangganan extends Pelanggan {

    public static final int PERSEN_POTONGAN = 5;

    private final String noHp;
    private final int limitKasbon;
    private int sisaUtang;
    private final List<CatatanKasbon> riwayatKasbon = new ArrayList<>();

    public PelangganLangganan(String nama, String noHp, int limitKasbon) {
        super(nama);
        if (limitKasbon < 0) {
            throw new IllegalArgumentException("Limit kasbon tidak boleh negatif");
        }
        this.noHp = (noHp == null) ? "" : noHp.trim();
        this.limitKasbon = limitKasbon;
    }

    @Override
    public boolean bolehKasbon(int nominal) {
        return nominal > 0 && sisaUtang + nominal <= limitKasbon;
    }

    @Override
    public int getPersenPotongan() {
        return PERSEN_POTONGAN;
    }

    @Override
    public String getKategori() {
        return "Langganan";
    }

    /** Dipanggil oleh BayarKasbon setelah bolehKasbon() bernilai true. */
    public void tambahUtang(int nominal, String keterangan) {
        if (!bolehKasbon(nominal)) {
            throw new IllegalStateException("Kasbon " + getNama() + " melebihi limit");
        }
        sisaUtang += nominal;
        riwayatKasbon.add(new CatatanKasbon(CatatanKasbon.Jenis.UTANG, nominal, keterangan, sisaUtang));
    }

    /** Mencatat cicilan. Mengembalikan nominal yang benar-benar dipakai melunasi utang. */
    public int bayarUtang(int nominal) {
        if (nominal <= 0) {
            throw new IllegalArgumentException("Nominal cicilan harus lebih dari 0");
        }
        if (sisaUtang == 0) {
            throw new IllegalStateException(getNama() + " tidak punya utang");
        }
        int dibayar = Math.min(nominal, sisaUtang);
        sisaUtang -= dibayar;
        riwayatKasbon.add(new CatatanKasbon(CatatanKasbon.Jenis.CICILAN, dibayar, "Cicilan", sisaUtang));
        return dibayar;
    }

    public int getSisaLimit() {
        return limitKasbon - sisaUtang;
    }

    public String getNoHp() {
        return noHp;
    }

    public int getLimitKasbon() {
        return limitKasbon;
    }

    public int getSisaUtang() {
        return sisaUtang;
    }

    public List<CatatanKasbon> getRiwayatKasbon() {
        return Collections.unmodifiableList(riwayatKasbon);
    }

    public String getRingkasanKasbon() {
        return String.format("%-14s utang %9s  limit %9s  sisa limit %9s", getNama(),
                Rupiah.format(sisaUtang), Rupiah.format(limitKasbon), Rupiah.format(getSisaLimit()));
    }
}
