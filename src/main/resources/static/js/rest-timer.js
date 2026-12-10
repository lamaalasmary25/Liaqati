
let restSeconds = 0;
let restInterval = null;
let restEndTime = null;
let restRunning = false;

const REST_KEY = "liaqatyRestTimer";

function saveRestTimer() {
    localStorage.setItem(REST_KEY, JSON.stringify({
        seconds: restSeconds,
        endTime: restEndTime,
        running: restRunning
    }));
}

function loadRestTimer() {
    const saved = localStorage.getItem(REST_KEY);

    if (!saved) return;

    const data = JSON.parse(saved);

    restSeconds = data.seconds || 0;
    restEndTime = data.endTime || null;
    restRunning = data.running || false;

    if (restRunning && restEndTime) {
        restSeconds = Math.max(
            0,
            Math.ceil((restEndTime - Date.now()) / 1000)
        );
    }
}

function updateRestDisplay() {
    const minutes = Math.floor(restSeconds / 60);
    const seconds = restSeconds % 60;

    document.getElementById("restDisplay").textContent =
        String(minutes).padStart(2, "0") + ":" +
        String(seconds).padStart(2, "0");
}

function showRestMessage(message) {
    const box = document.getElementById("restMessage");
    box.textContent = message;
    box.classList.remove("d-none");
}

function hideRestMessage() {
    document.getElementById("restMessage").classList.add("d-none");
}

function finishRestTimer() {
    clearInterval(restInterval);
    restInterval = null;

    restSeconds = 0;
    restEndTime = null;
    restRunning = false;

    updateRestDisplay();
    saveRestTimer();

    showRestMessage("Rest time is over!");
}

function updateRestTimer() {
    if (!restRunning || !restEndTime) return;

    restSeconds = Math.max(
        0,
        Math.ceil((restEndTime - Date.now()) / 1000)
    );

    updateRestDisplay();

    if (restSeconds <= 0) {
        finishRestTimer();
    }
}

function startRestTimer() {
    if (restInterval !== null) return;

    if (restSeconds <= 0) {
        const minutes = Number(
            document.getElementById("restMinutes").value
        );

        if (!Number.isInteger(minutes) || minutes <= 0) {
            showRestMessage("Please enter a valid number of minutes.");
            return;
        }

        restSeconds = minutes * 60;
    }

    hideRestMessage();

    restEndTime = Date.now() + restSeconds * 1000;
    restRunning = true;

    saveRestTimer();

    updateRestTimer();

    if (restRunning) {
        restInterval = setInterval(updateRestTimer, 250);
    }
}

document.getElementById("restStart").addEventListener("click", function() {
    startRestTimer();
});

document.getElementById("restPause").addEventListener("click", function() {
    if (!restRunning) return;

    updateRestTimer();

    if (!restRunning) return;

    clearInterval(restInterval);
    restInterval = null;

    restRunning = false;
    restEndTime = null;

    saveRestTimer();
});

document.getElementById("restReset").addEventListener("click", function() {
    clearInterval(restInterval);
    restInterval = null;

    restSeconds = 0;
    restEndTime = null;
    restRunning = false;

    localStorage.removeItem(REST_KEY);

    document.getElementById("restMinutes").value = "";

    updateRestDisplay();
    hideRestMessage();
});

loadRestTimer();
updateRestDisplay();

if (restRunning) {
    updateRestTimer();

    if (restRunning) {
        restInterval = setInterval(updateRestTimer, 250);
    }
} else if (restSeconds <= 0 && localStorage.getItem(REST_KEY)) {
    const saved = JSON.parse(localStorage.getItem(REST_KEY));

    if (saved.seconds === 0 && !saved.running) {
        showRestMessage("Rest time is over!");
    }
}
