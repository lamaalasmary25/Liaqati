document.addEventListener('DOMContentLoaded', () => {
  const equipmentFilter = document.getElementById('equipmentFilter');
  const difficultyFilter = document.getElementById('difficultyFilter');
  const resetFilters = document.getElementById('resetFilters');
  const noResultsMessage = document.getElementById('noResultsMessage');

  const workoutCards = Array.from(document.querySelectorAll('.card')).filter(card => {
  const text = card.textContent.toLowerCase();
  return text.includes('equipment used:') && text.includes('difficulty:');
});
 workoutCards.forEach(card => {
  const viewBtn = card.querySelector('button.btn-primary');
  if (viewBtn) {
    viewBtn.setAttribute('data-tip', 'Show or hide exercise instructions image');
  }

  const titleElement = card.querySelector('.card-title, h5, h4');
  const bodyElement = card.querySelector('.card-body');
  if (titleElement && bodyElement && !card.querySelector('.log-workout-btn')) {
  const workoutName = titleElement.textContent.trim();
  const logBtn = document.createElement('a');
  logBtn.href = '/diary?workout=' + encodeURIComponent(workoutName);
  logBtn.className = 'btn btn-outline-secondary w-100 mt-2 log-workout-btn';
  logBtn.textContent = 'Record Workout';
  logBtn.setAttribute('data-tip', 'Save this exercise to your workout diary');
  bodyElement.appendChild(logBtn);
  }
 });
 document.querySelectorAll('a[href^="#"], button').forEach(btn => {
  const text = btn.textContent.trim();
  if ((text.toLowerCase().includes('muscle') || btn.matches('a[href^="#"].btn')) && !btn.hasAttribute('data-tip')) {
  btn.setAttribute('data-tip', 'Go to ' + text + ' exercises');
  }
 });
  function applyFilters() {
    const selectedEquipment = equipmentFilter.value.toLowerCase().trim();
    const selectedDifficulty = difficultyFilter.value.toLowerCase().trim();
    const equipmentKeyword = selectedEquipment.replace(/s$/, '');
    let visibleCount = 0;

 workoutCards.forEach(card => {
    const paragraphs = Array.from(card.querySelectorAll('p'));
    const equipmentP = paragraphs.find(p => p.textContent.toLowerCase().includes('equipment used:'));
    const difficultyP = paragraphs.find(p => p.textContent.toLowerCase().includes('difficulty:'));

    const equipmentValue = equipmentP
    ? equipmentP.textContent.toLowerCase().replace('equipment used:', '').trim()
    : '';
    const difficultyValue = difficultyP
    ? difficultyP.textContent.toLowerCase().replace('difficulty:', '').trim()
    : '';

    let matchesEquipment = false;
    if (selectedEquipment === 'all') {
    matchesEquipment = true;
    } else if (selectedEquipment === '-') {
    matchesEquipment = equipmentValue === '-' || equipmentValue === 'bodyweight';
    } else {
    matchesEquipment = equipmentValue.includes(equipmentKeyword);
    }

    const matchesDifficulty = selectedDifficulty === 'all' || difficultyValue.includes(selectedDifficulty);

    const cardWrapper = card.parentElement.closest('[class*="col"]') || card.parentElement;
    if (matchesEquipment && matchesDifficulty) {
    cardWrapper.classList.remove('d-none');
    visibleCount++;
    } else {
    cardWrapper.classList.add('d-none');
    }
 });

    document.querySelectorAll('.row').forEach(row => {
    const rowCards = workoutCards.filter(card => row.contains(card));
    if (rowCards.length === 0) return;

    const hasVisible = rowCards.some(card => {
    const cardWrapper = card.parentElement.closest('[class*="col"]') || card.parentElement;
    return !cardWrapper.classList.contains('d-none');
 });

  row.classList.toggle('d-none', !hasVisible);
  const previousElement = row.previousElementSibling;
  if (previousElement && /^H[1-6]$/.test(previousElement.tagName)) {
  previousElement.classList.toggle('d-none', !hasVisible);
   }
 });

  noResultsMessage.classList.toggle('d-none', visibleCount > 0);
   }

  equipmentFilter.addEventListener('change', applyFilters);
  difficultyFilter.addEventListener('change', applyFilters);

  resetFilters.addEventListener('click', () => {
  equipmentFilter.value = 'all';
  difficultyFilter.value = 'all';
  applyFilters();

  });
  });
  document.addEventListener("DOMContentLoaded", function () {
  const searchInput = document.getElementById("exerciseSearch");
  const searchBtn = document.getElementById("searchBtn");
  const resetBtn = document.getElementById("resetFilters");
  const noResultsMsg = document.getElementById("noResultsMsg");

  function runSearch() {
  const query = searchInput.value.trim().toLowerCase();
  const cards = document.querySelectorAll(".card");
  let firstMatch = null;
  let matchCount = 0;

  cards.forEach(function (card) {
  const title = card.querySelector(".card-title");
  const col = card.closest(".col");
  if (title && col) {
  const matches = query === "" || title.textContent.toLowerCase().includes(query);
  col.classList.toggle("d-none", !matches);
  if (matches) {
  matchCount++;
  if (!firstMatch && query !== "") {
  firstMatch = col;
     }
    }
   }
  });

  if (noResultsMsg) {
      noResultsMsg.classList.toggle("d-none", matchCount > 0);
    }

  if (firstMatch) {
  firstMatch.scrollIntoView({ behavior: "smooth", block: "center" });
    }
   }

  if (searchBtn) {
  searchBtn.addEventListener("click", runSearch);
   }

  if (searchInput) {
  searchInput.addEventListener("keydown", function (e) {
  if (e.key === "Enter") {
  e.preventDefault();
  runSearch();
   }
  });
   }

  if (resetBtn && searchInput) {
  resetBtn.addEventListener("click", function () {
  searchInput.value = "";
  document.querySelectorAll(".col.d-none").forEach(function (col) {
  col.classList.remove("d-none");
  });
  if (noResultsMsg) {
  noResultsMsg.classList.add("d-none");
   }
  });
   }
});
