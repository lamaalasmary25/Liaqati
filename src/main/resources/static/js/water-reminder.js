
let waterSeconds = 0;
let waterInterval = null;
let reminderDuration = 0;

const WATER_SECONDS_KEY = "waterSeconds";
const WATER_DURATION_KEY = "reminderDuration";

// استرجاع الوقت المتبقي عند فتح الصفحة
waterSeconds = Number(sessionStorage.getItem(WATER_SECONDS_KEY)) || 0;
reminderDuration = Number(sessionStorage.getItem(WATER_DURATION_KEY)) || 0;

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

// حفظ الوقت المتبقي
function saveWaterTimer() {
    sessionStorage.setItem(WATER_SECONDS_KEY, waterSeconds);
    sessionStorage.setItem(WATER_DURATION_KEY, reminderDuration);
}

// تشغيل العداد
function startWaterTimer() {
    if (waterInterval !== null) return;

    waterInterval = setInterval(function() {
        if (waterSeconds > 0) {
            waterSeconds--;
            updateWaterDisplay();
            saveWaterTimer();
        }

        if (waterSeconds <= 0) {
            clearInterval(waterInterval);
            waterInterval = null;

            waterSeconds = 0;
            updateWaterDisplay();
            saveWaterTimer();

            showWaterMessage("Time to drink water!");
        }
    }, 1000);
}

// زر Start
document.getElementById("waterStart").addEventListener("click", function() {
    if (waterInterval !== null) return;

    hideWaterMessage();

    if (waterSeconds <= 0) {
        let minutes = Number(
            document.getElementById("waterMinutes").value
        );

        if (!Number.isInteger(minutes) || minutes <= 0) {
            showWaterMessage("Please enter a valid number of minutes.");
            return;
        }

        reminderDuration = minutes * 60;
        waterSeconds = reminderDuration;

        saveWaterTimer();
    }

    startWaterTimer();
});

// زر Pause
document.getElementById("waterPause").addEventListener("click", function() {
    clearInterval(waterInterval);
    waterInterval = null;

    saveWaterTimer();
});

// زر Reset
document.getElementById("waterReset").addEventListener("click", function() {
    clearInterval(waterInterval);
    waterInterval = null;

    waterSeconds = 0;
    reminderDuration = 0;

    document.getElementById("waterMinutes").value = "";

    sessionStorage.removeItem(WATER_SECONDS_KEY);
    sessionStorage.removeItem(WATER_DURATION_KEY);

    updateWaterDisplay();
    hideWaterMessage();
});

// إيقاف العداد عند مغادرة الصفحة
window.addEventListener("pagehide", function() {
    if (waterInterval !== null) {
        clearInterval(waterInterval);
        waterInterval = null;
    }

    saveWaterTimer();
});

// عرض الوقت المحفوظ دون تشغيل العداد تلقائيًا
updateWaterDisplay();

if (waterSeconds <= 0 && reminderDuration > 0) {
    showWaterMessage("Time to drink water!");
}

