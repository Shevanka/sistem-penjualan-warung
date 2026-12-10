package warung.model;

/**
 * Induk pelanggan warung. Pelanggan umum dan pelanggan langganan
 * berbeda dalam hal kasbon dan potongan harga.
 */
public abstract class Pelanggan {

    private final String nama;

    protected Pelanggan(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi");
        }
        this.nama = nama.trim();
    }

    public String getNama() {
        return nama;
    }

    /** Apakah pelanggan boleh ngutang sebesar nominal ini. */
    public abstract boolean bolehKasbon(int nominal);

    /** Persen potongan khusus pelanggan. */
    public abstract int getPersenPotongan();

    public abstract String getKategori();

    @Override
    public String toString() {
        return nama + " (" + getKategori() + ")";
    }
}
