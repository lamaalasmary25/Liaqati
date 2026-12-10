
let waterSeconds = 0;
let waterInterval = null;
let reminderDuration = 0;
let waterEndTime = null;
let waterRunning = false;

const WATER_KEY = "liaqatyWaterTimer";

function saveWaterTimer() {
    localStorage.setItem(WATER_KEY, JSON.stringify({
        seconds: waterSeconds,
        duration: reminderDuration,
        endTime: waterEndTime,
        running: waterRunning
    }));
}

function loadWaterTimer() {
    const saved = localStorage.getItem(WATER_KEY);

    if (!saved) return;

    const data = JSON.parse(saved);

    reminderDuration = data.duration || 0;
    waterSeconds = data.seconds || 0;
    waterEndTime = data.endTime || null;
    waterRunning = data.running || false;

    if (waterRunning && waterEndTime) {
        waterSeconds = Math.max(
            0,
            Math.ceil((waterEndTime - Date.now()) / 1000)
        );
    }
}

function updateWaterDisplay() {
    const minutes = Math.floor(waterSeconds / 60);
    const seconds = waterSeconds % 60;

    document.getElementById("waterDisplay").textContent =
        String(minutes).padStart(2, "0") + ":" +
        String(seconds).padStart(2, "0");
}

function showWaterMessage(message) {
    const box = document.getElementById("waterMessage");
    box.textContent = message;
    box.classList.remove("d-none");
}

function hideWaterMessage() {
    document.getElementById("waterMessage").classList.add("d-none");
}

function finishWaterTimer() {
    clearInterval(waterInterval);
    waterInterval = null;

    waterSeconds = 0;
    waterEndTime = null;
    waterRunning = false;

    updateWaterDisplay();
    saveWaterTimer();

    showWaterMessage("Time to drink water!");
}

function updateWaterTimer() {
    if (!waterRunning || !waterEndTime) return;

    waterSeconds = Math.max(
        0,
        Math.ceil((waterEndTime - Date.now()) / 1000)
    );

    updateWaterDisplay();

    if (waterSeconds <= 0) {
        finishWaterTimer();
    }
}

function startWaterTimer() {
    if (waterInterval !== null) return;

    if (waterSeconds <= 0) {
        const minutes = Number(
            document.getElementById("waterMinutes").value
        );

        if (!Number.isInteger(minutes) || minutes <= 0) {
            showWaterMessage("Please enter a valid number of minutes.");
            return;
        }

        reminderDuration = minutes * 60;
        waterSeconds = reminderDuration;
    }

    hideWaterMessage();

    waterEndTime = Date.now() + waterSeconds * 1000;
    waterRunning = true;

    saveWaterTimer();

    updateWaterTimer();

    if (waterRunning) {
        waterInterval = setInterval(updateWaterTimer, 250);
    }
}

document.getElementById("waterStart").addEventListener("click", function() {
    startWaterTimer();
});

document.getElementById("waterPause").addEventListener("click", function() {
    if (!waterRunning) return;

    updateWaterTimer();

    if (!waterRunning) return;

    clearInterval(waterInterval);
    waterInterval = null;

    waterRunning = false;
    waterEndTime = null;

    saveWaterTimer();
});

document.getElementById("waterReset").addEventListener("click", function() {
    clearInterval(waterInterval);
    waterInterval = null;

    waterSeconds = 0;
    reminderDuration = 0;
    waterEndTime = null;
    waterRunning = false;

    localStorage.removeItem(WATER_KEY);

    document.getElementById("waterMinutes").value = "";

    updateWaterDisplay();
    hideWaterMessage();
});

loadWaterTimer();
updateWaterDisplay();

if (waterRunning) {
    updateWaterTimer();

    if (waterRunning) {
        waterInterval = setInterval(updateWaterTimer, 250);
    }
} else if (waterSeconds <= 0 && reminderDuration > 0) {
    showWaterMessage("Time to drink water!");
}
