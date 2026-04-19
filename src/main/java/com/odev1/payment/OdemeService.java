package com.odev1.payment;

import org.springframework.stereotype.Service;

@Service
public class OdemeService {

    public String odemeYap(String tip, double tutar) {
        if (tip == null || tip.isBlank()) {
            throw new IllegalArgumentException("Ödeme tipi boş olamaz");
        }
        try {
            String normalized = tip.trim();
            String className = "com.odev1.payment." +
                    normalized.substring(0, 1).toUpperCase() +
                    normalized.substring(1).toLowerCase() +
                    "Odeme";

            Class<?> clazz = Class.forName(className);

            if (!Odeme.class.isAssignableFrom(clazz)) {
                throw new IllegalArgumentException("Geçersiz ödeme tipi");
            }

            Odeme odeme = (Odeme) clazz.getDeclaredConstructor().newInstance();
            return odeme.ode(tutar);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Hatalı veya desteklenmeyen ödeme tipi: " + tip, e);
        }
    }
}
