package org.datarize.show_reservation.support;

import org.datarize.show_reservation.infrastructure.jpa.ReservationJpaRepository;
import org.datarize.show_reservation.infrastructure.jpa.SeatJpaRepository;
import org.datarize.show_reservation.infrastructure.jpa.ShowJpaRepository;
import org.datarize.show_reservation.infrastructure.jpa.UserJpaRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import io.restassured.module.mockmvc.RestAssuredMockMvc;

@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public abstract class ControllerTestSupport extends IntegrationTestSupport {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ReservationJpaRepository reservationJpaRepository;

    @Autowired
    protected SeatJpaRepository seatJpaRepository;

    @Autowired
    protected UserJpaRepository userJpaRepository;

    @Autowired
    protected ShowJpaRepository showJpaRepository;

    @BeforeEach
    void setUpMockMvc() {
        RestAssuredMockMvc.mockMvc(mockMvc);
    }

    @AfterEach
    void tearDown() {
        reservationJpaRepository.deleteAllInBatch();
        seatJpaRepository.deleteAllInBatch();
        userJpaRepository.deleteAllInBatch();
        showJpaRepository.deleteAllInBatch();
    }
}
