package toko.service;

import toko.model.ItemBelanja;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Transaksi {
    private List<ItemBelanja> items = new ArrayList<>();
    private Diskon diskon;
    private double bayar;

    public Transaksi(Diskon diskon) { this.diskon = diskon; }

    public void tambah(ItemBelanja item) { items.add(item); }
    public void setBayar(double bayar) { this.bayar = bayar; }

    public double getSubtotal() {
        double t = 0;
        for (ItemBelanja i : items) t += i.getSubtotal();
        return t;
    }

    public double getDiskon() { return diskon.hitung(getSubtotal()); }

    public double getTotalPajak() {
        double t = 0;
        for (ItemBelanja i : items) t += i.getPajak();
        return t;
    }

    public double getTotal() { return getSubtotal() - getDiskon() + getTotalPajak(); }
    public double getKembalian() { return bayar - getTotal(); }

    private String rp(double v) {
        return String.format(Locale.forLanguageTag("id-ID"), "%,.0f", v);
    }

    private String baris(String label, double nilai) {
        return String.format("%-18s%12s%n", label, rp(nilai));
    }

    public String cetakStruk() {
        StringBuilder sb = new StringBuilder();
        String tgl = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        sb.append("========== TOKO Qaromah ==========\n");
        sb.append(tgl).append("\n");
        sb.append("--------------------------------\n");
        for (ItemBelanja i : items) {
            sb.append(String.format("%-12s %2d x %10s%n",
                    i.getProduk().getNama(), i.getQty(), rp(i.getProduk().getHarga())));
            sb.append(String.format("%30s%n", rp(i.getSubtotal())));
        }
        sb.append("--------------------------------\n");
        sb.append(baris("Subtotal", getSubtotal()));
        sb.append(baris("Diskon", getDiskon()));
        sb.append(baris("Pajak", getTotalPajak()));
        sb.append(baris("TOTAL", getTotal()));
        sb.append(baris("Bayar", bayar));
        sb.append(baris("Kembali", getKembalian()));
        sb.append("================================\n");
        sb.append("   Terima kasih sudah belanja!\n");
        return sb.toString();
    }
}