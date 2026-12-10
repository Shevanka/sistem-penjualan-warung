package warung.stok;

import warung.model.Barang;

/**
 * Observer: dipanggil Inventori ketika stok sebuah barang sudah mencapai batas minimum.
 */
public interface StokListener {

    void stokMenipis(Barang barang);
}
