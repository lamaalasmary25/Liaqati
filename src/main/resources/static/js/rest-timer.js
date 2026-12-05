
let restSeconds = 0;
let restInterval = null;

function updateRestDisplay() {
    let minutes = Math.floor(restSeconds / 60);
    let seconds = restSeconds % 60;

    document.getElementById("restDisplay").textContent =
        String(minutes).padStart(2, "0") + ":" +
        String(seconds).padStart(2, "0");
}

function showRestMessage(message) {
    const messageBox = document.getElementById("restMessage");
    messageBox.textContent = message;
    messageBox.classList.remove("d-none");
}

function hideRestMessage() {
    document.getElementById("restMessage").classList.add("d-none");
}

document.getElementById("restStart").addEventListener("click", function() {

    if (restInterval !== null) return;

    hideRestMessage();

    if (restSeconds <= 0) {
        let minutes = Number(document.getElementById("restMinutes").value);

        if (!Number.isInteger(minutes) || minutes <= 0) {
            showRestMessage("Please enter a valid number of minutes.");
            return;
        }

        restSeconds = minutes * 60;
        updateRestDisplay();
    }

    restInterval = setInterval(function() {
        if (restSeconds > 0) {
            restSeconds--;
            updateRestDisplay();
        } else {
            clearInterval(restInterval);
            restInterval = null;
            showRestMessage("Rest time is over!");
        }
    }, 1000);
});

document.getElementById("restPause").addEventListener("click", function() {
    clearInterval(restInterval);
    restInterval = null;
});

document.getElementById("restReset").addEventListener("click", function() {
    clearInterval(restInterval);
    restInterval = null;
    restSeconds = 0;

    document.getElementById("restMinutes").value = "";
    updateRestDisplay();
    hideRestMessage();
});
