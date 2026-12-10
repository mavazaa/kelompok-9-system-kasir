package toko.service;

import toko.model.ItemBelanja;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Transaksi {
    private ArrayList<ItemBelanja> items = new ArrayList<>();
    private Diskon diskon;
    private double bayar;

    public Transaksi(Diskon diskon) {
        this.diskon = diskon;
    }

    public void tambah(ItemBelanja item) {
        items.add(item);
    }

    public void setBayar(double bayar) {
        this.bayar = bayar;
    }

    public double getSubtotal() {
        double total = 0;
        for (ItemBelanja i : items) {
            total += i.getSubtotal();
        }
        return total;
    }

    public double getDiskon() {
        return diskon.hitung(getSubtotal());
    }

    public double getTotalPajak() {
        double total = 0;
        for (ItemBelanja i : items) {
            total += i.getPajak();
        }
        return total;
    }

    public double getTotal() {
        return getSubtotal() - getDiskon() + getTotalPajak();
    }

    public double getKembalian() {
        return bayar - getTotal();
    }

    // mengubah angka menjadi format rupiah, contoh: Rp 10.000
    public String rp(double nilai) {
        String angka = String.format("%,d", (long) nilai);
        return "Rp " + angka.replace(",", ".");
    }

    public String cetakStruk() {
        // mengambil tanggal dan jam saat struk dicetak
        LocalDateTime sekarang = LocalDateTime.now();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String tanggal = sekarang.format(format);

        String struk = "===== TOKO QAROMAH =====\n";
        struk += tanggal + "\n";
        struk += "------------------------\n";

        for (ItemBelanja i : items) {
            struk += i.getProduk().getNama() + " x" + i.getQty()
                    + " = " + rp(i.getSubtotal()) + "\n";
        }

        struk += "------------------------\n";
        struk += "Subtotal : " + rp(getSubtotal()) + "\n";
        struk += "Diskon   : " + rp(getDiskon()) + "\n";
        struk += "Pajak    : " + rp(getTotalPajak()) + "\n";
        struk += "TOTAL    : " + rp(getTotal()) + "\n";
        struk += "Bayar    : " + rp(bayar) + "\n";
        struk += "Kembali  : " + rp(getKembalian()) + "\n";
        struk += "------------------------\n";
        struk += "Terima kasih sudah belanja!\n";
        return struk;
    }
}