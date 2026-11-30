// ===================================================================
// VELVET PARK & AUTO-SPA
// Main Reactive Application Controller
// ===================================================================

document.addEventListener('DOMContentLoaded', () => {
    initNavigation();
    loadTelemetryStats();
    loadParkingFloorMap();
    setInterval(loadTelemetryStats, 10000);
    setInterval(loadParkingFloorMap, 10000);
});

function initNavigation() {
    const navButtons = document.querySelectorAll('.nav-item-btn');
    navButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            const targetId = btn.getAttribute('data-tab');
            switchTab(targetId);
        });
    });
}

function switchTab(targetId) {
    const navButtons = document.querySelectorAll('.nav-item-btn');
    const panes = document.querySelectorAll('.tab-pane');

    // AUTO-LOCK: Automatically lock Manager Console when navigating to ANY other portal
    if (targetId !== 'manager-tab') {
        if (typeof autoLockManagerConsole === 'function') {
            autoLockManagerConsole();
        } else {
            sessionStorage.removeItem('velvet_mgr_auth');
        }
    }

    navButtons.forEach(b => {
        if (b.getAttribute('data-tab') === targetId) {
            b.classList.add('active');
        } else {
            b.classList.remove('active');
        }
    });

    panes.forEach(p => p.classList.remove('active'));

    const targetPane = document.getElementById(targetId);
    if (targetPane) {
        targetPane.classList.add('active');
    }

    const mainContainer = document.querySelector('.app-main');
    if (mainContainer) {
        mainContainer.scrollTop = 0;
    }
    window.scrollTo({ top: 0, behavior: 'smooth' });

    if (targetId === 'map-tab') {
        loadParkingFloorMap();
    }
    if (targetId === 'manager-tab') {
        if (typeof checkManagerAuth === 'function') {
            checkManagerAuth();
        } else if (typeof loadManagerDashboard === 'function') {
            loadManagerDashboard();
        }
    }
}

async function loadTelemetryStats() {
    try {
        const response = await fetch('/api/stats?_t=' + Date.now(), {
            cache: 'no-store',
            headers: { 'Cache-Control': 'no-cache', 'Pragma': 'no-cache' }
        });
        if (!response.ok) return;
        const stats = await response.json();

        const totalElem = document.getElementById('stat-total-slots');
        const availElem = document.getElementById('stat-available');
        const occElem = document.getElementById('stat-occupied');
        const servElem = document.getElementById('stat-services');
        const revElem = document.getElementById('stat-revenue');

        if (totalElem) totalElem.textContent = stats.totalSlots;
        if (availElem) availElem.textContent = stats.availableSlots;
        if (occElem) occElem.textContent = stats.occupiedSlots + stats.reservedSlots;
        if (servElem) servElem.textContent = stats.inProgressServices;
        if (revElem) revElem.textContent = `₹${(stats.totalRevenue || 0).toFixed(2)}`;
    } catch (err) {
        console.warn('Telemetry poll error:', err);
    }
}

async function loadParkingFloorMap() {
    const gridContainer = document.getElementById('floor-map-grid');
    if (!gridContainer) return;

    try {
        const res = await fetch('/api/slots?_t=' + Date.now(), {
            cache: 'no-store',
            headers: { 'Cache-Control': 'no-cache', 'Pragma': 'no-cache' }
        });
        if (!res.ok) return;
        const slots = await res.json();

        gridContainer.innerHTML = '';
        slots.forEach(slot => {
            const bay = document.createElement('div');
            let statusClass = 'available';
            if (slot.status === 'RESERVED_LOCKED') statusClass = 'reserved';
            else if (slot.status === 'OCCUPIED') statusClass = 'occupied';
            else if (slot.status === 'UNDER_MAINTENANCE' || slot.status === 'MAINTENANCE') statusClass = 'occupied';

            const isSafeZone = (slot.zone && (slot.zone.includes('Elevator') || slot.zone.includes('SafeZone'))) || (slot.distanceToGateA <= 16);

            bay.className = `bay-slot ${statusClass}`;
            const zoneLabel = slot.zone ? slot.zone.split('-')[0].trim() : 'Zone A';
            const hourlyRate = slot.hourlyRate != null ? Number(slot.hourlyRate) : 4.0;
            const slotNum = slot.slotNumber || ('Bay ' + slot.id);

            bay.innerHTML = `
                ${slot.hasEvCharger ? `<span style="position: absolute; top: -8px; right: -6px; background: #E05780; color: #fff; font-size: 0.6rem; font-weight: 800; padding: 2px 6px; border-radius: 4px;">${slot.chargerPowerKw || 50}kW EV</span>` : ''}
                <div class="bay-number">${slotNum}</div>
                <div class="bay-meta" style="font-weight: 800; color: var(--plum-deep);">${zoneLabel}</div>
                <div class="bay-meta" style="color: var(--raspberry); margin-top: 3px; font-weight: 600;">
                    ${isSafeZone ? '🌸 SafeZone' : `Gate A: ${slot.distanceToGateA}m`}
                </div>
                <div class="bay-meta" style="font-weight: 800; margin-top: 6px; color: ${slot.status === 'AVAILABLE' ? '#10B981' : slot.status === 'RESERVED_LOCKED' ? 'var(--rose-pink)' : 'var(--plum-deep)'};">
                    ${slot.status === 'AVAILABLE' ? '✨ AVAILABLE' : (slot.status ? slot.status.replace('_', ' ') : 'OCCUPIED')}
                </div>
            `;

            bay.addEventListener('click', () => {
                showBayDetailsModal(slot, isSafeZone);
            });

            gridContainer.appendChild(bay);
        });
    } catch (err) {
        console.error('Failed to load slots map:', err);
    }
}

function showBayDetailsModal(slot, isSafeZone) {
    const rate = slot.hourlyRate != null ? Number(slot.hourlyRate) : 4.0;
    alert(`🌸 Bay ${slot.slotNumber}\nLocation: ${slot.zone}\nFloor: Level ${slot.floorLevel}\nSafeZone Rating: ${isSafeZone ? 'High (Near Elevator & CCTV)' : 'Standard'}\nStatus: ${slot.status}\nDistance to Glass Elevator: ${slot.distanceToGateA}m\nHourly Rate: ₹${rate.toFixed(2)}/hr`);
}

function openModal(id) {
    const modal = document.getElementById(id);
    if (modal) modal.classList.add('open');
}

function closeModal(id) {
    const modal = document.getElementById(id);
    if (modal) modal.classList.remove('open');
}

function openTicketModal() {
    openModal('ticket-modal');
}

window.loadParkingFloorMap = loadParkingFloorMap;
window.loadTelemetryStats = loadTelemetryStats;
window.openModal = openModal;
window.closeModal = closeModal;
window.openTicketModal = openTicketModal;
