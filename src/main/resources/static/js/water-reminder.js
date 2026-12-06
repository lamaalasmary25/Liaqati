
let waterSeconds = 0;
let waterInterval = null;
let reminderDuration = 0;
let waterEndTime = null;

const STORAGE_KEY = "liaqatyWaterTimer";

function updateWaterDisplay() {
    const minutes = Math.floor(waterSeconds / 60);
    const seconds = waterSeconds % 60;

    document.getElementById("waterDisplay").textContent =
        String(minutes).padStart(2, "0") + ":" +
        String(seconds).padStart(2, "0");
}

function showWaterMessage(message) {
    const messageBox = document.getElementById("waterMessage");
    messageBox.textContent = message;
    messageBox.classList.remove("d-none");
}

function hideWaterMessage() {
    document.getElementById("waterMessage").classList.add("d-none");
}

function saveWaterTimer() {
    const timerData = {
        seconds: waterSeconds,
        duration: reminderDuration,
        endTime: waterEndTime,
        running: waterInterval !== null
    };

    localStorage.setItem(STORAGE_KEY, JSON.stringify(timerData));
}

function stopWaterTimer() {
    clearInterval(waterInterval);
    waterInterval = null;
    waterEndTime = null;
}

function finishWaterTimer() {
    stopWaterTimer();

    waterSeconds = 0;
    updateWaterDisplay();

    localStorage.setItem(STORAGE_KEY, JSON.stringify({
        seconds: 0,
        duration: reminderDuration,
        endTime: null,
        running: false
    }));

    showWaterMessage("Time to drink water!");
}

function startWaterTimer() {
    if (waterInterval !== null) return;

    waterEndTime = Date.now() + waterSeconds * 1000;
    saveWaterTimer();

    waterInterval = setInterval(function() {
        waterSeconds = Math.max(
            0,
            Math.ceil((waterEndTime - Date.now()) / 1000)
        );

        updateWaterDisplay();

        if (waterSeconds <= 0) {
            finishWaterTimer();
        } else {
            saveWaterTimer();
        }
    }, 1000);
}

function restoreWaterTimer() {
    const savedTimer = localStorage.getItem(STORAGE_KEY);

    if (!savedTimer) {
        updateWaterDisplay();
        return;
    }

    const timerData = JSON.parse(savedTimer);

    reminderDuration = timerData.duration || 0;
    waterSeconds = timerData.seconds || 0;

    if (timerData.running && timerData.endTime) {
        waterSeconds = Math.max(
            0,
            Math.ceil((timerData.endTime - Date.now()) / 1000)
        );

        if (waterSeconds <= 0) {
            finishWaterTimer();
        } else {
            hideWaterMessage();
            updateWaterDisplay();
            startWaterTimer();
        }
    } else {
        updateWaterDisplay();

        if (waterSeconds <= 0 && reminderDuration > 0) {
            showWaterMessage("Time to drink water!");
        }
    }
}

document.getElementById("waterStart").addEventListener("click", function() {
    if (waterInterval !== null) return;

    hideWaterMessage();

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

    startWaterTimer();
});

document.getElementById("waterPause").addEventListener("click", function() {
    if (waterInterval === null) return;

    waterSeconds = Math.max(
        0,
        Math.ceil((waterEndTime - Date.now()) / 1000)
    );

    stopWaterTimer();
    updateWaterDisplay();

    saveWaterTimer();
});

document.getElementById("waterReset").addEventListener("click", function() {
    stopWaterTimer();

    waterSeconds = 0;
    reminderDuration = 0;

    document.getElementById("waterMinutes").value = "";

    localStorage.removeItem(STORAGE_KEY);

    updateWaterDisplay();
    hideWaterMessage();
});

restoreWaterTimer();
