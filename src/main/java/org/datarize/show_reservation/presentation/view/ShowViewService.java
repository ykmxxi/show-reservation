package org.datarize.show_reservation.presentation.view;

import java.util.List;

import org.datarize.show_reservation.application.response.ShowResponse;
import org.datarize.show_reservation.domain.Show;
import org.datarize.show_reservation.domain.repository.ShowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShowViewService {

    private final ShowRepository showRepository;

    public List<ShowResponse> findAllShows() {
        return showRepository.findAll().stream()
                .map(ShowResponse::from)
                .toList();
    }

    public ShowResponse findShowById(Long showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new IllegalArgumentException("공연을 찾을 수 없습니다."));
        return ShowResponse.from(show);
    }
}
