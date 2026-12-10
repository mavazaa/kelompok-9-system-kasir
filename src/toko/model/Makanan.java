package toko.model;

public class Makanan extends Produk {

    public Makanan(String kode, String nama, double harga) {
        super(kode, nama, harga);
    }

    @Override
    public double getPajak() {
        return getHarga() * 0.10;
    }
}
