package org.datarize.show_reservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ShowReservationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShowReservationApplication.class, args);
    }
}
