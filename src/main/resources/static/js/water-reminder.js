
let waterSeconds = 0;
let waterInterval = null;
let reminderDuration = 0;

function updateWaterDisplay() {
    let minutes = Math.floor(waterSeconds / 60);
    let seconds = waterSeconds % 60;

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

function startWaterTimer() {
    if (waterInterval !== null) return;

    waterInterval = setInterval(function() {
        if (waterSeconds > 0) {
            waterSeconds--;
            updateWaterDisplay();
        } else {
            clearInterval(waterInterval);
            waterInterval = null;

            showWaterMessage("Time to drink water!");

            waterSeconds = reminderDuration;
            updateWaterDisplay();

            startWaterTimer();
        }
    }, 1000);
}

document.getElementById("waterStart").addEventListener("click", function() {
    if (waterInterval !== null) return;

    hideWaterMessage();

    if (waterSeconds <= 0) {
        let minutes = Number(document.getElementById("waterMinutes").value);

        if (!Number.isInteger(minutes) || minutes <= 0) {
            showWaterMessage("Please enter a valid number of minutes.");
            return;
        }

        reminderDuration = minutes * 60;
        waterSeconds = reminderDuration;
        updateWaterDisplay();
    }

    startWaterTimer();
});

document.getElementById("waterPause").addEventListener("click", function() {
    clearInterval(waterInterval);
    waterInterval = null;
});

document.getElementById("waterReset").addEventListener("click", function() {
    clearInterval(waterInterval);
    waterInterval = null;
    waterSeconds = 0;
    reminderDuration = 0;

    document.getElementById("waterMinutes").value = "";
    updateWaterDisplay();
    hideWaterMessage();
});
