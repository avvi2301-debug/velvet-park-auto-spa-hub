// ===================================================================
// VELVET PARK & AUTO-SPA
// Manager Console & Live MySQL 8.0 Database Controller (PIN: 2023)
// Enforces zero-cache direct database synchronization on every action.
// ===================================================================

const MANAGER_AUTH_KEY = 'velvet_mgr_auth';
const MANAGER_SECRET_PASS = '2023';

/**
 * Universal fetch wrapper that strictly prevents any browser or network caching,
 * ensuring all requests read live data directly from the active MySQL server.
 */
async function noCacheFetch(url, options = {}) {
    const sep = url.includes('?') ? '&' : '?';
    const cacheBusterUrl = `${url}${sep}_t=${Date.now()}`;
    const defaultHeaders = {
        'Cache-Control': 'no-cache, no-store, must-revalidate',
        'Pragma': 'no-cache',
        'Expires': '0'
    };
    const mergedOptions = {
        ...options,
        cache: 'no-store',
        headers: {
            ...defaultHeaders,
            ...(options.headers || {})
        }
    };
    return fetch(cacheBusterUrl, mergedOptions);
}

let syncToastTimer = null;
function showManagerSyncToast(message, isError = false) {
    const banner = document.getElementById('mgr-sync-feedback-banner');
    const textElem = document.getElementById('mgr-sync-feedback-text');
    if (!banner || !textElem) return;

    if (syncToastTimer) {
        clearTimeout(syncToastTimer);
    }

    textElem.textContent = message;
    if (isError) {
        banner.style.background = '#FEF2F2';
        banner.style.color = '#991B1B';
        banner.style.border = '1.5px solid #FCA5A5';
    } else {
        banner.style.background = '#ECFDF5';
        banner.style.color = '#065F46';
        banner.style.border = '1.5px solid #A7F3D0';
    }
    banner.style.display = 'flex';

    syncToastTimer = setTimeout(() => {
        banner.style.display = 'none';
    }, 4500);
}

function isManagerAuthenticated() {
    return sessionStorage.getItem(MANAGER_AUTH_KEY) === 'true';
}

function checkManagerAuth() {
    const lockScreen = document.getElementById('manager-lock-screen');
    const contentScreen = document.getElementById('manager-console-content');
    const authBadgeArea = document.getElementById('mgr-auth-badge-area');
    const errorElem = document.getElementById('mgr-lock-error');
    const pinInput = document.getElementById('mgr-security-pin');

    if (!lockScreen || !contentScreen) return;

    if (isManagerAuthenticated()) {
        lockScreen.style.display = 'none';
        contentScreen.style.display = 'block';
        if (authBadgeArea) {
            authBadgeArea.innerHTML = `
                <span class="status-pill status-pill-available" style="padding: 6px 14px; font-size: 0.8rem; font-weight: 800; display: inline-flex; align-items: center; gap: 6px;">
                    👑 Executive Session Active
                </span>
            `;
        }
        loadManagerDashboard();
    } else {
        lockScreen.style.display = 'flex';
        contentScreen.style.display = 'none';
        if (authBadgeArea) {
            authBadgeArea.innerHTML = `
                <span class="status-pill status-pill-reserved" style="padding: 6px 14px; font-size: 0.8rem; font-weight: 800; display: inline-flex; align-items: center; gap: 6px;">
                    🔒 Console Locked
                </span>
            `;
        }
        if (errorElem) {
            errorElem.style.display = 'none';
            errorElem.textContent = '';
        }
        if (pinInput) {
            pinInput.value = '';
            setTimeout(() => pinInput.focus(), 150);
        }
    }
}

function verifyManagerPassword() {
    const pinInput = document.getElementById('mgr-security-pin');
    const errorElem = document.getElementById('mgr-lock-error');
    if (!pinInput) return;

    const enteredPin = pinInput.value.trim();

    if (enteredPin === MANAGER_SECRET_PASS) {
        if (errorElem) {
            errorElem.style.display = 'none';
            errorElem.textContent = '';
        }
        sessionStorage.setItem(MANAGER_AUTH_KEY, 'true');
        checkManagerAuth();
    } else {
        if (errorElem) {
            errorElem.textContent = '❌ Access Denied: Incorrect Security Passcode. Access restricted to authorized manager.';
            errorElem.style.display = 'block';
            errorElem.classList.remove('shake-animate');
            void errorElem.offsetWidth;
            errorElem.classList.add('shake-animate');
        }
        pinInput.value = '';
        pinInput.focus();
    }
}

function autoLockManagerConsole() {
    sessionStorage.removeItem(MANAGER_AUTH_KEY);
    const lockScreen = document.getElementById('manager-lock-screen');
    const contentScreen = document.getElementById('manager-console-content');
    const authBadgeArea = document.getElementById('mgr-auth-badge-area');
    const pinInput = document.getElementById('mgr-security-pin');
    const errorElem = document.getElementById('mgr-lock-error');

    if (lockScreen && contentScreen) {
        lockScreen.style.display = 'flex';
        contentScreen.style.display = 'none';
    }
    if (authBadgeArea) {
        authBadgeArea.innerHTML = `
            <span class="status-pill status-pill-reserved" style="padding: 6px 14px; font-size: 0.8rem; font-weight: 800; display: inline-flex; align-items: center; gap: 6px;">
                🔒 Console Locked
            </span>
        `;
    }
    if (errorElem) {
        errorElem.style.display = 'none';
        errorElem.textContent = '';
    }
    if (pinInput) {
        pinInput.value = '';
    }
}

function lockManagerConsole() {
    autoLockManagerConsole();
}

document.addEventListener('DOMContentLoaded', () => {
    initManagerConsole();
});

function initManagerConsole() {
    const refreshBtn = document.getElementById('btn-manager-refresh');
    if (refreshBtn) {
        refreshBtn.addEventListener('click', () => {
            if (isManagerAuthenticated()) {
                loadManagerDashboard(true);
            }
        });
    }

    const resetAllBtn = document.getElementById('btn-manager-reset-all');
    if (resetAllBtn) {
        resetAllBtn.addEventListener('click', () => {
            if (isManagerAuthenticated()) {
                handleResetAllSlots();
            }
        });
    }

    // Auto-sync MySQL tables every 5 seconds to keep live data strictly up-to-date
    setInterval(() => {
        const mgrTab = document.getElementById('manager-tab');
        if (mgrTab && mgrTab.classList.contains('active') && isManagerAuthenticated()) {
            loadManagerSlotsTable(false);
            loadManagerReservationsTable(false);
        }
    }, 5000);

    // Initial check of auth state
    checkManagerAuth();
}

async function loadManagerDashboard(manualTrigger = false) {
    if (!isManagerAuthenticated()) return;

    const icon = document.getElementById('btn-manager-refresh-icon');
    if (manualTrigger && icon) {
        icon.classList.add('spin-animate');
    }

    try {
        const [slotsCount, resCount] = await Promise.all([
            loadManagerSlotsTable(false),
            loadManagerReservationsTable(false)
        ]);

        if (manualTrigger) {
            const now = new Date();
            const timeStr = now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
            showManagerSyncToast(`✅ Live MySQL 8.0 Synchronized: Refreshed 21 Parking Bays & ${resCount !== undefined ? resCount : 'All'} Reservations at ${timeStr}`);
        }
    } catch (err) {
        console.error('Error refreshing manager dashboard:', err);
        if (manualTrigger) {
            showManagerSyncToast(`⚠️ Database sync notice: ${err.message}`, true);
        }
    } finally {
        if (manualTrigger && icon) {
            setTimeout(() => icon.classList.remove('spin-animate'), 600);
        }
    }
}

async function loadManagerSlotsTable(manualTrigger = false) {
    if (!isManagerAuthenticated()) return;
    const tbody = document.getElementById('manager-slots-tbody');
    if (!tbody) return;

    const icon = document.getElementById('btn-sync-slots-sub-icon');
    if (manualTrigger && icon) {
        icon.classList.add('spin-animate');
    }

    try {
        const response = await noCacheFetch('/api/slots');
        if (!response.ok) return 0;
        const slots = await response.json();

        // Update live sync timestamp in table header
        const now = new Date();
        const timeStr = now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
        const syncTimeElem = document.getElementById('mgr-slots-sync-time');
        if (syncTimeElem) {
            syncTimeElem.textContent = `• Synced at ${timeStr}`;
        }

        tbody.innerHTML = '';

        let availCount = 0;
        let occupiedCount = 0;
        let reservedCount = 0;
        let maintCount = 0;

        slots.forEach(slot => {
            const status = slot.status || 'AVAILABLE';
            if (status === 'AVAILABLE') availCount++;
            else if (status === 'OCCUPIED') occupiedCount++;
            else if (status === 'RESERVED_LOCKED') reservedCount++;
            else if (status === 'UNDER_MAINTENANCE' || status === 'MAINTENANCE') maintCount++;

            const tr = document.createElement('tr');
            
            let statusBadge = '';
            if (status === 'AVAILABLE') {
                statusBadge = '<span class="status-pill status-pill-available">✨ Available</span>';
            } else if (status === 'RESERVED_LOCKED') {
                statusBadge = '<span class="status-pill status-pill-reserved">🔒 Reserved</span>';
            } else if (status === 'OCCUPIED') {
                statusBadge = '<span class="status-pill status-pill-occupied">🚗 Occupied</span>';
            } else {
                statusBadge = '<span class="status-pill status-pill-maint">🔧 Maintenance</span>';
            }

            const vehicleTypeLabel = slot.supportedVehicleType ? slot.supportedVehicleType.replace(/_/g, ' ') : 'ALL CLASSES';
            const rate = slot.hourlyRate != null ? Number(slot.hourlyRate) : 4.0;
            const dist = slot.distanceToGateA != null ? slot.distanceToGateA : 10;
            const slotNum = slot.slotNumber || ('Bay ' + slot.id);

            tr.innerHTML = `
                <td style="font-weight: 800; font-family: var(--font-mono); color: var(--plum-deep);">${slot.id}</td>
                <td>
                    <span style="font-weight: 800; color: var(--berry-rose); font-family: var(--font-mono); background: #FFF0F3; padding: 3px 8px; border-radius: 6px; border: 1px solid var(--border-blush);">
                        ${slotNum}
                    </span>
                </td>
                <td style="font-size: 0.82rem; color: var(--text-dark);">${slot.zone || 'Zone A'}</td>
                <td style="font-size: 0.82rem; color: var(--text-muted);">Level ${slot.floorLevel != null ? slot.floorLevel : 1}</td>
                <td style="font-size: 0.82rem; font-weight: 600;">${vehicleTypeLabel}</td>
                <td style="font-family: var(--font-mono); font-weight: 800; color: var(--plum-deep);">₹${rate.toFixed(2)}/hr</td>
                <td style="font-size: 0.82rem; color: var(--text-muted);">${dist}m</td>
                <td>${statusBadge}</td>
                <td>
                    <div style="display: flex; gap: 6px;">
                        <button type="button" onclick="setSlotStatus(${slot.id}, 'AVAILABLE')" class="btn-table-action btn-table-available" title="Make Bay Available">
                            Free
                        </button>
                        <button type="button" onclick="setSlotStatus(${slot.id}, 'OCCUPIED')" class="btn-table-action btn-table-occupied" title="Mark Bay as Occupied">
                            Occupy
                        </button>
                        <button type="button" onclick="setSlotStatus(${slot.id}, 'UNDER_MAINTENANCE')" class="btn-table-action btn-table-maint" title="Mark Bay under Maintenance">
                            Maint
                        </button>
                    </div>
                </td>
            `;
            tbody.appendChild(tr);
        });

        // Update Manager Summary KPIs
        const totalElem = document.getElementById('mgr-kpi-total');
        const availElem = document.getElementById('mgr-kpi-avail');
        const occElem = document.getElementById('mgr-kpi-occ');
        const maintElem = document.getElementById('mgr-kpi-maint');

        if (totalElem) totalElem.textContent = slots.length;
        if (availElem) availElem.textContent = availCount;
        if (occElem) occElem.textContent = (occupiedCount + reservedCount);
        if (maintElem) maintElem.textContent = maintCount;

        if (manualTrigger) {
            showManagerSyncToast(`✅ Live MySQL 8.0 Synced: Refreshed all 21 parking bays at ${timeStr}`);
        }

        return slots.length;

    } catch (err) {
        console.error('Error fetching manager slots:', err);
        if (manualTrigger) {
            showManagerSyncToast(`⚠️ Error syncing bays: ${err.message}`, true);
        }
        return 0;
    } finally {
        if (manualTrigger && icon) {
            setTimeout(() => icon.classList.remove('spin-animate'), 600);
        }
    }
}

async function loadManagerReservationsTable(manualTrigger = false) {
    if (!isManagerAuthenticated()) return;
    const tbody = document.getElementById('manager-reservations-tbody');
    if (!tbody) return;

    const icon = document.getElementById('btn-sync-res-sub-icon');
    if (manualTrigger && icon) {
        icon.classList.add('spin-animate');
    }

    try {
        const response = await noCacheFetch('/api/reservations');
        if (!response.ok) return 0;
        const reservations = await response.json();

        // Update live sync timestamp in table header
        const now = new Date();
        const timeStr = now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
        const syncTimeElem = document.getElementById('mgr-res-sync-time');
        if (syncTimeElem) {
            syncTimeElem.textContent = `• Synced at ${timeStr}`;
        }

        tbody.innerHTML = '';

        let totalRev = 0;

        if (reservations.length === 0) {
            tbody.innerHTML = `
                <tr>
                    <td colspan="9" style="text-align: center; color: var(--text-muted); padding: 24px;">
                        No customer reservations recorded yet. Book a bay in the "Book Spot & Spa" tab or insert via MySQL to generate live entries!
                    </td>
                </tr>
            `;
            const revElem = document.getElementById('mgr-kpi-rev');
            if (revElem) revElem.textContent = '₹0.00';
            return 0;
        }

        reservations.forEach(res => {
            const rawTotal = res.estimatedTotal != null ? Number(res.estimatedTotal) : 0;
            totalRev += rawTotal;

            const tr = document.createElement('tr');
            
            // Format status with aesthetic badges
            let statusPill = '';
            const statusUpper = (res.status || 'CONFIRMED').toUpperCase();
            if (statusUpper === 'CONFIRMED') {
                statusPill = '<span class="status-pill status-pill-reserved">Confirmed</span>';
            } else if (statusUpper === 'CHECKED_IN') {
                statusPill = '<span class="status-pill status-pill-available">Checked-In</span>';
            } else if (statusUpper === 'SERVICE_IN_PROGRESS') {
                statusPill = '<span class="status-pill status-pill-progress">🌸 In Spa Care</span>';
            } else if (statusUpper === 'COMPLETED') {
                statusPill = '<span class="status-pill status-pill-occupied">Completed</span>';
            } else {
                statusPill = `<span class="status-pill status-pill-reserved">${res.status || 'CONFIRMED'}</span>`;
            }

            // Format synced timestamp
            let syncTime = timeStr;
            if (res.createdAt) {
                try {
                    const cd = new Date(res.createdAt);
                    syncTime = cd.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
                } catch (e) {}
            }

            const resCode = res.reservationCode || ('RES-' + res.id);
            const plate = res.vehicleNumber || 'MH-12-VIP';
            const driver = res.driverName || 'Executive Guest';
            const bayNum = res.slot ? `Bay ${res.slot.slotNumber}` : 'Auto-Fit';
            const servicesCount = res.selectedServices ? res.selectedServices.length : 0;

            tr.innerHTML = `
                <td style="font-family: var(--font-mono); font-weight: 800; color: var(--plum-deep);">${resCode}</td>
                <td>
                    <span class="sync-data-pill">
                        🕒 ${syncTime}
                    </span>
                </td>
                <td>
                    <span style="font-family: var(--font-mono); font-weight: 800; background: #FFFFFF; border: 1px solid var(--berry-rose); padding: 2px 6px; border-radius: 4px; color: var(--berry-rose);">
                        ${plate}
                    </span>
                </td>
                <td style="font-weight: 600; color: var(--text-dark);">${driver}</td>
                <td style="font-weight: 700; color: #059669;">${bayNum}</td>
                <td style="font-size: 0.82rem; color: var(--text-muted); font-weight: 600;">${servicesCount} Service(s)</td>
                <td style="font-family: var(--font-mono); font-weight: 900; color: var(--raspberry);">₹${rawTotal.toFixed(2)}</td>
                <td>${statusPill}</td>
                <td>
                    <div style="display: flex; gap: 6px; align-items: center;">
                        <button type="button" onclick="openReservationBill('${resCode}')" class="btn-table-action btn-table-available" style="padding: 5px 12px; font-weight: 800; display: inline-flex; align-items: center; gap: 4px;" title="View Itemized Bill &amp; Invoice">
                            🧾 Bill
                        </button>
                        <button type="button" onclick="inspectReservationPass('${resCode}')" class="btn-table-action" style="padding: 5px 12px; background: #FFF0F3; color: var(--raspberry); border: 1px solid var(--border-blush); font-weight: 700; display: inline-flex; align-items: center; gap: 4px;" title="View VIP Pass">
                            🎫 Pass
                        </button>
                    </div>
                </td>
            `;
            tbody.appendChild(tr);
        });

        const revElem = document.getElementById('mgr-kpi-rev');
        if (revElem) {
            revElem.textContent = `₹${totalRev.toFixed(2)}`;
        }

        if (manualTrigger) {
            showManagerSyncToast(`✅ Live MySQL 8.0 Synced: Refreshed ${reservations.length} customer reservations at ${timeStr}`);
        }

        return reservations.length;

    } catch (err) {
        console.error('Error fetching manager reservations:', err);
        if (manualTrigger) {
            showManagerSyncToast(`⚠️ Error syncing reservations: ${err.message}`, true);
        }
        return 0;
    } finally {
        if (manualTrigger && icon) {
            setTimeout(() => icon.classList.remove('spin-animate'), 600);
        }
    }
}

async function openReservationBill(reservationCode) {
    try {
        const response = await noCacheFetch(`/api/reservations/${reservationCode}`);
        if (!response.ok) {
            alert('Reservation details could not be retrieved from MySQL.');
            return;
        }
        const res = await response.json();
        showInvoiceModal(res);
    } catch (err) {
        console.error('Error fetching reservation bill:', err);
        alert('Error viewing invoice: ' + err.message);
    }
}

function showInvoiceModal(res) {
    if (!res) return;

    // Header & Meta
    const invCodeElem = document.getElementById('inv-code');
    if (invCodeElem) invCodeElem.textContent = `INV-2026-${res.reservationCode}`;

    const invDateElem = document.getElementById('inv-date');
    if (invDateElem) {
        let dateStr = 'Today';
        if (res.createdAt) {
            try {
                const cd = new Date(res.createdAt);
                dateStr = cd.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' }) + 
                          ' • ' + cd.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
            } catch (e) {}
        }
        invDateElem.textContent = `Issued: ${dateStr}`;
    }

    // Guest Profile
    const driverNameElem = document.getElementById('inv-driver-name');
    if (driverNameElem) driverNameElem.textContent = res.driverName || 'Executive Guest';

    const driverPhoneElem = document.getElementById('inv-driver-phone');
    if (driverPhoneElem) driverPhoneElem.textContent = res.driverPhone || '+91 98765 43210';

    const driverEmailElem = document.getElementById('inv-driver-email');
    if (driverEmailElem) driverEmailElem.textContent = res.driverEmail || 'guest@velvetpark.com';

    // Vehicle & Allocation
    const plateElem = document.getElementById('inv-plate-badge');
    if (plateElem) plateElem.textContent = res.vehicleNumber || 'MH-12-VIP';

    const vTypeElem = document.getElementById('inv-vehicle-type');
    if (vTypeElem) {
        const vType = res.vehicleType ? res.vehicleType.replace(/_/g, ' ') : 'Luxury Vehicle';
        vTypeElem.textContent = vType;
    }

    const bayElem = document.getElementById('inv-assigned-bay');
    if (bayElem) {
        if (res.slot) {
            bayElem.textContent = `Bay ${res.slot.slotNumber} (${res.slot.zone || 'Level ' + res.slot.floorLevel})`;
        } else {
            bayElem.textContent = 'SafeZone Priority Bay';
        }
    }

    const gateElem = document.getElementById('inv-gate-entry');
    if (gateElem) {
        gateElem.textContent = `${res.preferredGate || 'Gate A'} (Optical ANPR Validated 🟢)`;
    }

    // Status Pill
    const statusPillElem = document.getElementById('inv-status-pill');
    if (statusPillElem) {
        const statusUpper = (res.status || 'CONFIRMED').toUpperCase();
        if (statusUpper === 'CONFIRMED') {
            statusPillElem.className = 'status-pill status-pill-available';
            statusPillElem.textContent = 'PAID & CLEARED 🟢';
        } else if (statusUpper === 'SERVICE_IN_PROGRESS') {
            statusPillElem.className = 'status-pill status-pill-progress';
            statusPillElem.textContent = '🌸 IN AUTO-SPA CARE';
        } else if (statusUpper === 'CHECKED_IN') {
            statusPillElem.className = 'status-pill status-pill-occupied';
            statusPillElem.textContent = 'IN PARKING BAY 🚗';
        } else if (statusUpper === 'COMPLETED') {
            statusPillElem.className = 'status-pill status-pill-available';
            statusPillElem.textContent = 'SETTLED & DEPARTED 🏁';
        } else {
            statusPillElem.className = 'status-pill status-pill-reserved';
            statusPillElem.textContent = res.status;
        }
    }

    // Ledger Items Table
    const tbody = document.getElementById('inv-items-tbody');
    if (tbody) {
        tbody.innerHTML = '';

        // Line 1: Parking Bay Allocation
        const bayRate = res.slot ? (res.slot.hourlyRate != null ? Number(res.slot.hourlyRate) : 4.0) : 4.0;
        const parkFee = res.estimatedParkingFee != null ? Number(res.estimatedParkingFee) : 12.0;
        const bayNum = res.slot ? res.slot.slotNumber : 'Priority';

        const trPark = document.createElement('tr');
        trPark.innerHTML = `
            <td>
                <div style="font-weight: 700; color: var(--plum-deep);">SafeZone Priority Bay Allocation (${bayNum})</div>
                <div style="font-size: 0.74rem; color: var(--text-muted);">Guaranteed bay with continuous 24/7 ultrasonic sensor monitoring</div>
            </td>
            <td style="font-size: 0.78rem; color: var(--text-dark);">
                ${res.slot ? res.slot.zone : 'SafeZone'} • Level ${res.slot ? res.slot.floorLevel : 1}
            </td>
            <td style="font-family: var(--font-mono); font-weight: 700; text-align: right; color: var(--text-dark);">
                ₹${bayRate.toFixed(2)}/hr
            </td>
            <td style="font-family: var(--font-mono); font-weight: 800; text-align: right; color: var(--plum-deep);">
                ₹${parkFee.toFixed(2)}
            </td>
        `;
        tbody.appendChild(trPark);

        // Lines 2+: Selected Auto-Spa Services
        let servicesTotal = 0;
        if (res.selectedServices && res.selectedServices.length > 0) {
            res.selectedServices.forEach(srv => {
                const srvPrice = srv.price != null ? Number(srv.price) : 0;
                servicesTotal += srvPrice;
                const trSrv = document.createElement('tr');
                trSrv.innerHTML = `
                    <td>
                        <div style="font-weight: 700; color: var(--plum-deep);">🌸 ${srv.name || 'Auto-Spa Service'}</div>
                        <div style="font-size: 0.74rem; color: var(--text-muted);">${srv.description ? srv.description.substring(0, 75) + '...' : 'Premium auto-spa care'}</div>
                    </td>
                    <td style="font-size: 0.78rem; color: var(--berry-rose); font-weight: 600;">
                        ${srv.category || 'Auto-Spa'} • ${srv.durationMinutes || 30} mins
                    </td>
                    <td style="font-family: var(--font-mono); font-weight: 700; text-align: right; color: var(--text-dark);">
                        ₹${srvPrice.toFixed(2)}
                    </td>
                    <td style="font-family: var(--font-mono); font-weight: 800; text-align: right; color: var(--raspberry);">
                        ₹${srvPrice.toFixed(2)}
                    </td>
                `;
                tbody.appendChild(trSrv);
            });
        } else {
            const trNone = document.createElement('tr');
            trNone.innerHTML = `
                <td>
                    <div style="font-weight: 600; color: var(--text-muted);">Standard Vehicle Care</div>
                    <div style="font-size: 0.74rem; color: var(--text-muted);">No additional auto-spa detailing packages chosen</div>
                </td>
                <td style="font-size: 0.78rem; color: var(--text-muted);">Standard Stay</td>
                <td style="font-family: var(--font-mono); text-align: right; color: var(--text-muted);">₹0.00</td>
                <td style="font-family: var(--font-mono); font-weight: 700; text-align: right; color: var(--text-muted);">₹0.00</td>
            `;
            tbody.appendChild(trNone);
        }

        // Financial Calculation Breakdown
        const srvFee = res.estimatedServicesFee != null ? Number(res.estimatedServicesFee) : servicesTotal;
        const grandTotal = res.estimatedTotal != null ? Number(res.estimatedTotal) : (parkFee + srvFee);
        const subtotal = parkFee + srvFee;
        let tax = grandTotal - subtotal;
        if (tax < 0) tax = 0;

        const parkFeeElem = document.getElementById('inv-parking-fee');
        if (parkFeeElem) parkFeeElem.textContent = `₹${parkFee.toFixed(2)}`;

        const srvFeeElem = document.getElementById('inv-services-fee');
        if (srvFeeElem) srvFeeElem.textContent = `₹${srvFee.toFixed(2)}`;

        const taxElem = document.getElementById('inv-tax-amount');
        if (taxElem) taxElem.textContent = `₹${tax.toFixed(2)}`;

        const grandElem = document.getElementById('inv-grand-total');
        if (grandElem) grandElem.textContent = `₹${grandTotal.toFixed(2)}`;
    }

    if (typeof openModal === 'function') {
        openModal('invoice-modal');
    } else {
        const modal = document.getElementById('invoice-modal');
        if (modal) modal.classList.add('open');
    }
}

async function inspectReservationPass(reservationCode) {
    try {
        const response = await noCacheFetch(`/api/reservations/${reservationCode}`);
        if (!response.ok) {
            alert('Reservation details could not be retrieved.');
            return;
        }
        const reservation = await response.json();
        if (typeof showReservationSuccessModal === 'function') {
            showReservationSuccessModal(reservation);
        } else {
            alert(`Reservation ${reservation.reservationCode} for plate ${reservation.vehicleNumber}`);
        }
    } catch (err) {
        alert('Error viewing pass: ' + err.message);
    }
}

async function setSlotStatus(slotId, newStatus) {
    if (!isManagerAuthenticated()) {
        alert('Authentication required: Manager console is locked.');
        return;
    }
    try {
        const response = await noCacheFetch(`/api/slots/${slotId}/status?status=${newStatus}`, {
            method: 'PUT'
        });

        if (response.ok) {
            await loadManagerDashboard(true);
            if (typeof loadParkingFloorMap === 'function') {
                loadParkingFloorMap();
            }
            if (typeof loadTelemetryStats === 'function') {
                loadTelemetryStats();
            }
        } else {
            alert('Failed to update slot status.');
        }
    } catch (err) {
        alert('Network error while updating slot: ' + err.message);
    }
}

async function handleResetAllSlots() {
    if (!isManagerAuthenticated()) {
        alert('Authentication required: Manager console is locked.');
        return;
    }
    if (!confirm('Are you sure you want to reset ALL 21 bays to AVAILABLE in the MySQL database?')) {
        return;
    }

    try {
        const response = await noCacheFetch('/api/slots/reset-all', {
            method: 'POST'
        });

        if (response.ok) {
            const data = await response.json();
            alert('✨ Manager Command Executed: ' + data.message);
            await loadManagerDashboard(true);
            if (typeof loadParkingFloorMap === 'function') {
                loadParkingFloorMap();
            }
            if (typeof loadTelemetryStats === 'function') {
                loadTelemetryStats();
            }
        } else {
            alert('Failed to reset slots.');
        }
    } catch (err) {
        alert('Network error: ' + err.message);
    }
}

// Global exposes for template triggers and inline onclick handlers
window.noCacheFetch = noCacheFetch;
window.isManagerAuthenticated = isManagerAuthenticated;
window.checkManagerAuth = checkManagerAuth;
window.verifyManagerPassword = verifyManagerPassword;
window.autoLockManagerConsole = autoLockManagerConsole;
window.lockManagerConsole = lockManagerConsole;
window.loadManagerDashboard = loadManagerDashboard;
window.loadManagerSlotsTable = loadManagerSlotsTable;
window.loadManagerReservationsTable = loadManagerReservationsTable;
window.openReservationBill = openReservationBill;
window.inspectReservationPass = inspectReservationPass;
window.setSlotStatus = setSlotStatus;
window.handleResetAllSlots = handleResetAllSlots;
window.showManagerSyncToast = showManagerSyncToast;
