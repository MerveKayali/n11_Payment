package com.odev1.payment;

public class KrediOdeme implements Odeme{
    @Override
    public String ode(double tutar){
        return "Kredi kartı ile ödeme yapıldı: " + tutar;
    }
}
