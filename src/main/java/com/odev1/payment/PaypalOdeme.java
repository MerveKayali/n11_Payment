package com.odev1.payment;

public class PaypalOdeme implements Odeme {
    @Override
    public String ode(double tutar) {
        return "PayPal ile ödeme yapıldı: " + tutar;
    }
}