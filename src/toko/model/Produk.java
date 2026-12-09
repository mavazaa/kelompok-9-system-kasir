package toko.model;

public abstract class Produk {
    protected String kode;
    protected String nama;
    protected double harga;

    public Produk(String kode, String nama, double harga) {
        this.kode = kode;
        this.nama = nama;
        this.harga = harga;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public double getHarga() { return harga; }

    public abstract double getPajak(); // pajak per 1 unit

    @Override
    public String toString() { return nama; } // dipakai JComboBox
}