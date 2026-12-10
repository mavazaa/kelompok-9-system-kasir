package toko.service;

public class DiskonMember implements Diskon {

    @Override
    public double hitung(double subtotal) {

        return subtotal * 0.10;
    }
}
