document.addEventListener('DOMContentLoaded', function() {
    if (isActive) {
        return;
    }

    const POLL_INTERVAL = 3000;
    let pollTimer = null;

    const waitingView = document.getElementById('waiting-view');
    const activeView = document.getElementById('active-view');
    const queuePosition = document.getElementById('queue-position');
    const estimatedWait = document.getElementById('estimated-wait');

    function pollQueueStatus() {
        fetch(`/api/shows/${showId}/queue/status?userId=${encodeURIComponent(userId)}`)
            .then(response => {
                if (!response.ok) {
                    throw new Error('Queue status fetch failed');
                }
                return response.json();
            })
            .then(data => {
                updateQueueUI(data);
            })
            .catch(error => {
                console.error('Error polling queue status:', error);
            });
    }

    function updateQueueUI(data) {
        if (data.status === 'ACTIVE') {
            waitingView.classList.add('d-none');
            activeView.classList.remove('d-none');

            if (pollTimer) {
                clearInterval(pollTimer);
                pollTimer = null;
            }

            setTimeout(() => {
                window.location.href = `/shows/${showId}/seats`;
            }, 1500);
        } else {
            if (data.position !== null) {
                queuePosition.textContent = data.position;
            }
            if (data.estimatedWaitSeconds !== null) {
                const minutes = Math.ceil(data.estimatedWaitSeconds / 60);
                estimatedWait.textContent = minutes + '분';
            }
        }
    }

    pollTimer = setInterval(pollQueueStatus, POLL_INTERVAL);
    pollQueueStatus();
});
