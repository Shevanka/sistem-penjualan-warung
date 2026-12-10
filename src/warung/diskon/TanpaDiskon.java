package warung.diskon;

import warung.model.Transaksi;

public class TanpaDiskon implements StrategiDiskon {

    @Override
    public int hitungPotongan(Transaksi transaksi) {
        return 0;
    }

    @Override
    public String getNama() {
        return "Tanpa diskon";
    }
}
