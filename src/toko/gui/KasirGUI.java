
package toko.gui;

import toko.model.*;
import toko.service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KasirGUI extends JFrame {

    private JComboBox<Produk> cmbProduk;
    private JTextField txtQty, txtBayar;
    private JComboBox<String> cmbDiskon;
    private JTable tabel;
    private DefaultTableModel model;
    private JTextArea areaStruk;

    private JLabel lblSubtotal, lblDiskon, lblPajak, lblTotal;

    private List<ItemBelanja> keranjang = new ArrayList<>();

    public KasirGUI() {

        setTitle("Kasir Toko Qaromah");
        setSize(720, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Panel atas: pilih produk
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));

        cmbProduk = new JComboBox<>(new Produk[]{
                new Makanan("M01", "Roti Bakar", 10000),
                new Makanan("M02", "Nasi Goreng", 15000),
                new Minuman("N01", "Kopi Susu", 16000),
                new Minuman("N02", "Teh Manis", 6000)
        });

        txtQty = new JTextField("1", 4);
        JButton btnTambah = new JButton("Tambah");

        atas.add(new JLabel("Produk:"));
        atas.add(cmbProduk);
        atas.add(new JLabel("Qty:"));
        atas.add(txtQty);
        atas.add(btnTambah);

        add(atas, BorderLayout.NORTH);

        // Tengah: tabel keranjang
        model = new DefaultTableModel(
                new String[]{"Nama", "Qty", "Harga", "Subtotal"}, 0
        );

        tabel = new JTable(model);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        // Panel bawah
        JPanel bawah = new JPanel(new BorderLayout(5, 5));

        // Rincian pembayaran
        JPanel rincian = new JPanel(new GridLayout(4, 2, 5, 5));
        rincian.setBorder(
                BorderFactory.createTitledBorder("Rincian Pembayaran")
        );

        lblSubtotal = new JLabel("Rp 0");
        lblDiskon = new JLabel("Rp 0");
        lblPajak = new JLabel("Rp 0");
        lblTotal = new JLabel("Rp 0");

        rincian.add(new JLabel("Subtotal:"));
        rincian.add(lblSubtotal);

        rincian.add(new JLabel("Diskon:"));
        rincian.add(lblDiskon);

        rincian.add(new JLabel("Pajak:"));
        rincian.add(lblPajak);

        rincian.add(new JLabel("Total:"));
        rincian.add(lblTotal);

        // Panel kontrol
        JPanel kontrol = new JPanel(new FlowLayout(FlowLayout.LEFT));

        cmbDiskon = new JComboBox<>(
                new String[]{"Tanpa Diskon", "Member"}
        );

        txtBayar = new JTextField(10);

        JButton btnCetak = new JButton("Cetak Struk");
        JButton btnReset = new JButton("Reset");

        kontrol.add(new JLabel("Diskon:"));
        kontrol.add(cmbDiskon);
        kontrol.add(new JLabel("Bayar:"));
        kontrol.add(txtBayar);
        kontrol.add(btnCetak);
        kontrol.add(btnReset);

        // Area struk
        areaStruk = new JTextArea(14, 32);
        areaStruk.setFont(
                new Font("Monospaced", Font.PLAIN, 13)
        );
        areaStruk.setEditable(false);

        JPanel bagianBawah = new JPanel(new BorderLayout(5, 5));

        bagianBawah.add(rincian, BorderLayout.NORTH);
        bagianBawah.add(kontrol, BorderLayout.CENTER);
        bagianBawah.add(
                new JScrollPane(areaStruk),
                BorderLayout.SOUTH
        );

        bawah.add(bagianBawah, BorderLayout.CENTER);

        add(bawah, BorderLayout.SOUTH);

        // Event tombol
        btnTambah.addActionListener(e -> tambahItem());
        btnCetak.addActionListener(e -> cetakStruk());
        btnReset.addActionListener(e -> reset());

        cmbDiskon.addActionListener(e -> updateRincian());

    }

    // Format angka menjadi rupiah
    private String formatRupiah(double nilai) {

        return String.format(
                Locale.forLanguageTag("id-ID"),
                "%,.0f",
                nilai
        );
    }

    // Menambahkan produk
    private void tambahItem() {

        try {

            int qty = Integer.parseInt(
                    txtQty.getText().trim()
            );

            if (qty <= 0) {
                throw new NumberFormatException();
            }

            Produk p = (Produk) cmbProduk.getSelectedItem();

            if (p == null) return;

            ItemBelanja item = new ItemBelanja(p, qty);

            keranjang.add(item);

            model.addRow(new Object[]{
                    p.getNama(),
                    qty,
                    formatRupiah(p.getHarga()),
                    formatRupiah(item.getSubtotal())
            });

            updateRincian();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Qty harus angka lebih dari 0"
            );

        }
    }

    // Menghitung rincian pembayaran
    private void updateRincian() {

        double subtotal = 0;
        double pajak = 0;

        for (ItemBelanja item : keranjang) {

            subtotal += item.getSubtotal();
            pajak += item.getPajak();

        }

        Diskon diskon = cmbDiskon.getSelectedIndex() == 1
                ? new DiskonMember()
                : new TanpaDiskon();

        double potongan = diskon.hitung(subtotal);

        double total = subtotal - potongan + pajak;

        lblSubtotal.setText("Rp " + formatRupiah(subtotal));
        lblDiskon.setText("Rp " + formatRupiah(potongan));
        lblPajak.setText("Rp " + formatRupiah(pajak));
        lblTotal.setText("Rp " + formatRupiah(total));

    }

    // Proses cetak struk
    private void cetakStruk() {

        if (keranjang.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Keranjang masih kosong"
            );

            return;
        }

        try {

            // Membaca pembayaran dengan atau tanpa titik
            String inputBayar = txtBayar.getText()
                    .trim()
                    .replace(".", "")
                    .replace(",", "");

            double bayar = Double.parseDouble(inputBayar);

            // Memilih diskon
            Diskon diskon = cmbDiskon.getSelectedIndex() == 1
                    ? new DiskonMember()
                    : new TanpaDiskon();

            Transaksi t = new Transaksi(diskon);

            for (ItemBelanja i : keranjang) {
                t.tambah(i);
            }

            t.setBayar(bayar);

            if (bayar < t.getTotal()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Uang bayar kurang"
                );

                return;
            }

            // Menampilkan struk
            String struk = t.cetakStruk();

            areaStruk.setText(struk);

            // Menyimpan struk ke file
            new StrukWriter().simpanKeFile(
                    struk,
                    "struk.txt"
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Transaksi berhasil!\nStruk berhasil disimpan."
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Bayar harus berupa angka"
            );

        } catch (java.io.IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan file struk"
            );

        }
    }

    // Reset transaksi
    private void reset() {

        keranjang.clear();

        model.setRowCount(0);

        areaStruk.setText("");

        txtBayar.setText("");

        txtQty.setText("1");

        cmbDiskon.setSelectedIndex(0);

        updateRincian();

    }
}
