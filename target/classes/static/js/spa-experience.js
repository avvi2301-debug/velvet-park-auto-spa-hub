// ===================================================================
// VELVET PARK & AUTO-SPA
// Luxe Car Studio, VIP Lounge & SafeZone Experience
// ===================================================================

document.addEventListener('DOMContentLoaded', () => {
    initLuxeStudio();
    initAromatherapyPicker();
});

function initLuxeStudio() {
    const colorPills = document.querySelectorAll('.studio-color-pill');
    const carBodyPath = document.getElementById('studio-car-body');
    const carGlowUnder = document.getElementById('studio-car-glow');
    const sparkleStars = document.getElementById('studio-car-sparkles');
    const gleamToggle = document.getElementById('toggle-spa-gleam');
    const colorLabel = document.getElementById('studio-color-name');

    colorPills.forEach(pill => {
        pill.addEventListener('click', () => {
            colorPills.forEach(p => p.classList.remove('active'));
            pill.classList.add('active');

            const color = pill.getAttribute('data-color');
            const name = pill.getAttribute('data-name');

            if (colorLabel) colorLabel.textContent = name;
            if (carBodyPath) carBodyPath.setAttribute('fill', color);
            if (carGlowUnder) carGlowUnder.setAttribute('fill', color);
        });
    });

    if (gleamToggle) {
        gleamToggle.addEventListener('change', () => {
            if (gleamToggle.checked) {
                if (sparkleStars) sparkleStars.style.opacity = '1';
                if (carBodyPath) carBodyPath.style.filter = 'drop-shadow(0 0 10px rgba(224, 87, 128, 0.5))';
            } else {
                if (sparkleStars) sparkleStars.style.opacity = '0';
                if (carBodyPath) carBodyPath.style.filter = 'none';
            }
        });
    }
}

function initAromatherapyPicker() {
    const scentCards = document.querySelectorAll('.scent-option-card');
    scentCards.forEach(card => {
        card.addEventListener('click', () => {
            scentCards.forEach(c => c.classList.remove('selected'));
            card.classList.add('selected');
        });
    });
}

function quickBookSafeZoneBay() {
    if (typeof switchTab === 'function') {
        switchTab('booking-tab');
    } else {
        const tabBtn = document.querySelector('[data-tab="booking-tab"]');
        if (tabBtn) tabBtn.click();
    }

    const gateSelect = document.getElementById('preferred-gate');
    if (gateSelect) {
        gateSelect.value = 'Gate A';
        gateSelect.dispatchEvent(new Event('change'));
    }

    const toast = document.createElement('div');
    toast.style.cssText = 'position: fixed; bottom: 30px; right: 30px; background: #B9375E; color: #fff; padding: 14px 24px; border-radius: 14px; font-weight: 800; box-shadow: 0 10px 30px rgba(96, 36, 55, 0.3); z-index: 9999; font-family: var(--font-sans);';
    toast.textContent = '🌸 Filtered for SafeZone Bay A-01 (Near Glass Elevator)!';
    document.body.appendChild(toast);
    setTimeout(() => toast.remove(), 3500);
}
