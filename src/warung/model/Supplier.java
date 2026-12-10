package warung.model;

/**
 * Pemasok barang tempat warung kulakan.
 */
public class Supplier {

    private final String nama;
    private final String noHp;

    public Supplier(String nama, String noHp) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama supplier wajib diisi");
        }
        this.nama = nama;
        this.noHp = noHp;
    }

    public String getNama() {
        return nama;
    }

    public String getNoHp() {
        return noHp;
    }

    @Override
    public String toString() {
        return nama + " (" + noHp + ")";
    }
}
