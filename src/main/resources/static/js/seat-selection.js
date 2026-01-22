document.addEventListener('DOMContentLoaded', function() {
    const MAX_SEATS = 5;
    const HOLD_DURATION_SECONDS = 300;

    let selectedSeats = new Map();
    let holdTimer = null;
    let remainingSeconds = HOLD_DURATION_SECONDS;
    let isHeld = false;

    const seatMap = document.getElementById('seat-map');
    const selectedInfo = document.getElementById('selected-info');
    const selectedSeatsList = document.getElementById('selected-seats-list');
    const totalPriceEl = document.getElementById('total-price');
    const holdBtn = document.getElementById('hold-btn');
    const timerContainer = document.getElementById('timer-container');
    const timerEl = document.getElementById('timer');

    const seatsByPosition = new Map();
    seatsData.forEach(seat => {
        seatsByPosition.set(`${seat.row}-${seat.column}`, seat);
    });

    seatMap.addEventListener('click', function(e) {
        const seatEl = e.target.closest('.seat');
        if (!seatEl || seatEl.disabled) return;

        const seatId = parseInt(seatEl.dataset.seatId);
        const row = parseInt(seatEl.dataset.row);
        const column = parseInt(seatEl.dataset.column);
        const seatType = seatEl.dataset.type;

        if (seatType === 'COUPLE') {
            handleCoupleSeatClick(seatId, row, column);
        } else {
            handleSingleSeatClick(seatId, seatEl);
        }

        updateUI();
    });

    function handleSingleSeatClick(seatId, seatEl) {
        if (selectedSeats.has(seatId)) {
            selectedSeats.delete(seatId);
            seatEl.classList.remove('selected');
        } else {
            if (selectedSeats.size >= MAX_SEATS) {
                alert(`최대 ${MAX_SEATS}개까지 선택할 수 있습니다.`);
                return;
            }
            selectedSeats.set(seatId, getSeatData(seatId));
            seatEl.classList.add('selected');
        }
    }

    function handleCoupleSeatClick(seatId, row, column) {
        const pairColumn = column === 19 ? 20 : 19;
        const pairSeat = seatsByPosition.get(`${row}-${pairColumn}`);

        if (!pairSeat) {
            alert('커플석 쌍을 찾을 수 없습니다.');
            return;
        }

        const currentSeat = getSeatData(seatId);
        const pairSeatEl = document.querySelector(`[data-seat-id="${pairSeat.id}"]`);

        if (pairSeatEl && pairSeatEl.dataset.status !== 'AVAILABLE') {
            alert('커플석의 짝이 이미 예약되어 있습니다.');
            return;
        }

        const isSelected = selectedSeats.has(seatId);

        if (isSelected) {
            selectedSeats.delete(seatId);
            selectedSeats.delete(pairSeat.id);
            document.querySelector(`[data-seat-id="${seatId}"]`).classList.remove('selected');
            if (pairSeatEl) pairSeatEl.classList.remove('selected');
        } else {
            if (selectedSeats.size + 2 > MAX_SEATS) {
                alert(`커플석을 선택하면 최대 ${MAX_SEATS}개를 초과합니다.`);
                return;
            }
            selectedSeats.set(seatId, currentSeat);
            selectedSeats.set(pairSeat.id, pairSeat);
            document.querySelector(`[data-seat-id="${seatId}"]`).classList.add('selected');
            if (pairSeatEl) pairSeatEl.classList.add('selected');
        }
    }

    function getSeatData(seatId) {
        return seatsData.find(s => s.id === seatId);
    }

    function updateUI() {
        const seats = Array.from(selectedSeats.values());

        if (seats.length === 0) {
            selectedInfo.style.display = 'none';
            holdBtn.disabled = true;
            return;
        }

        selectedInfo.style.display = 'block';
        holdBtn.disabled = false;

        let html = '';
        let totalPrice = 0;

        seats.forEach(seat => {
            const gradeClass = seat.grade.toLowerCase();
            html += `<span class="selected-seat-badge ${gradeClass}">${seat.row}행 ${seat.column}열</span>`;
            totalPrice += seat.price;
        });

        selectedSeatsList.innerHTML = html;
        totalPriceEl.textContent = totalPrice.toLocaleString() + '원';
    }

    holdBtn.addEventListener('click', function() {
        if (selectedSeats.size === 0) return;

        const seatIds = Array.from(selectedSeats.keys());

        holdBtn.disabled = true;
        holdBtn.innerHTML = '<span class="loading-spinner"></span> 처리 중...';

        fetch(`/api/shows/${showId}/seats/hold`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                userId: userId,
                seatIds: seatIds
            })
        })
        .then(response => {
            if (!response.ok) {
                return response.json().then(err => { throw new Error(err.message || '좌석 선택에 실패했습니다.'); });
            }
            return response.json();
        })
        .then(data => {
            isHeld = true;
            startTimer();
            disableUnselectedSeats();
            holdBtn.textContent = '결제하기';
            holdBtn.onclick = goToCheckout;
            holdBtn.disabled = false;
        })
        .catch(error => {
            alert(error.message);
            holdBtn.disabled = false;
            holdBtn.textContent = '좌석 선택 완료';
        });
    });

    function startTimer() {
        timerContainer.style.display = 'block';
        remainingSeconds = HOLD_DURATION_SECONDS;
        updateTimerDisplay();

        holdTimer = setInterval(() => {
            remainingSeconds--;
            updateTimerDisplay();

            if (remainingSeconds <= 0) {
                clearInterval(holdTimer);
                alert('선택 시간이 만료되었습니다. 다시 좌석을 선택해주세요.');
                window.location.reload();
            }
        }, 1000);
    }

    function updateTimerDisplay() {
        const minutes = Math.floor(remainingSeconds / 60);
        const seconds = remainingSeconds % 60;
        timerEl.textContent = `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`;

        timerEl.classList.remove('safe', 'warning');
        if (remainingSeconds <= 60) {
            timerEl.classList.add('warning');
        } else {
            timerEl.classList.add('safe');
        }
    }

    function disableUnselectedSeats() {
        document.querySelectorAll('.seat').forEach(seatEl => {
            if (!selectedSeats.has(parseInt(seatEl.dataset.seatId))) {
                seatEl.disabled = true;
                seatEl.classList.add('held');
            }
        });
    }

    function goToCheckout() {
        window.location.href = `/shows/${showId}/checkout`;
    }
});
