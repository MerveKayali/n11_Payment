package com.odev1.payment;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
@Profile("cli")
public class Runner implements CommandLineRunner {

    private final OdemeService odemeService;

    public Runner(OdemeService odemeService) {
        this.odemeService = odemeService;
    }

    @Override
    public void run(String... args) {

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("Ödeme tipi gir (1 çıkış): ");
            String tip = scanner.nextLine();

            if (tip.equals("1")) break;

            System.out.println(odemeService.odemeYap(tip, 1000));
        }
    }
}
