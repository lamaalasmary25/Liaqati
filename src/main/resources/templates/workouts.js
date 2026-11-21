document.addEventListener('DOMContentLoaded', () => {
        const equipmentFilter = document.getElementById('equipmentFilter');
        const difficultyFilter = document.getElementById('difficultyFilter');
        const resetFilters = document.getElementById('resetFilters');
        const noResultsMessage = document.getElementById('noResultsMessage');

        const workoutCards = Array.from(document.querySelectorAll('.card')).filter(card => {
            const text = card.textContent.toLowerCase();
            return text.includes('equipment used:') && text.includes('difficulty:');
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