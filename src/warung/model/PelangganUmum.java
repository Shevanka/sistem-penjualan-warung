package warung.model;

/**
 * Pembeli yang tidak terdaftar. Tidak boleh kasbon dan tidak mendapat potongan.
 */
public class PelangganUmum extends Pelanggan {

    public PelangganUmum() {
        super("Pembeli Umum");
    }

    @Override
    public boolean bolehKasbon(int nominal) {
        return false;
    }

    @Override
    public int getPersenPotongan() {
        return 0;
    }

    @Override
    public String getKategori() {
        return "Umum";
    }
}
