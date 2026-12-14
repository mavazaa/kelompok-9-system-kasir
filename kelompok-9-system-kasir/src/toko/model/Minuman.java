package toko.model;

public class Minuman extends Produk {

    public Minuman(String kode, String nama, double harga) {
        super(kode, nama, harga);
    }

    @Override
    public double getPajak() {
        return getHarga() * 0.05;
    }
}
