package com.odev1.payment;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OdemeController {

    private final OdemeService odemeService;

    public OdemeController(OdemeService odemeService) {
        this.odemeService = odemeService;
    }

    @PostMapping("/odeme")
    public OdemeYaniti odeme(@RequestBody OdemeIstegi istek) {
        String mesaj = odemeService.odemeYap(istek.tip(), istek.tutar());
        return new OdemeYaniti(mesaj);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<OdemeYaniti> gecersizIstek(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(new OdemeYaniti(e.getMessage()));
    }
}
