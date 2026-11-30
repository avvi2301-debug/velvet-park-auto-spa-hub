// ===================================================================
// VELVET PARK & AUTO-SPA
// Booking Wizard & Dynamic Fee Engine Client
// ===================================================================

let selectedVehicleType = 'FOUR_WHEELER_SEDAN';
let selectedServiceCodes = new Set();
let currentQuote = null;

document.addEventListener('DOMContentLoaded', () => {
    initVehicleSelector();
    loadServicesCatalog();
    initFormListeners();
    recalculateQuote();
});

function initVehicleSelector() {
    const cards = document.querySelectorAll('.vehicle-card');
    cards.forEach(card => {
        card.addEventListener('click', () => {
            cards.forEach(c => c.classList.remove('selected'));
            card.classList.add('selected');
            selectedVehicleType = card.getAttribute('data-type');
            recalculateQuote();
        });
    });
}

async function loadServicesCatalog() {
    const catalogContainer = document.getElementById('services-catalog-container');
    if (!catalogContainer) return;

    try {
        const res = await fetch('/api/services?_t=' + Date.now(), { cache: 'no-store' });
        if (!res.ok) return;
        const services = await res.json();

        catalogContainer.innerHTML = '';
        services.forEach(svc => {
            const card = document.createElement('div');
            card.className = 'service-card';
            card.setAttribute('data-code', svc.code);

            let imgPath = svc.imageUrl;
            if (svc.code === 'WASH_FOAM') imgPath = '/images/spa-wash.svg';
            else if (svc.code === 'DETAILING_CERAMIC') imgPath = '/images/spa-detailing.svg';
            else if (svc.code === 'AROMA_STEAM') imgPath = '/images/spa-fragrance.svg';
            else if (svc.code === 'INSPECT_SAFETY') imgPath = '/images/service-inspection.svg';
            else if (svc.code === 'EV_RAPID_CHARGE') imgPath = '/images/spa-ev.svg';

            card.innerHTML = `
                ${svc.badge ? `<span class="service-badge">${svc.badge}</span>` : ''}
                <img src="${imgPath}" alt="${svc.name}" class="service-card-img" />
                <div class="service-card-body">
                    <div>
                        <h4 class="service-title">${svc.name}</h4>
                        <p class="service-desc">${svc.description}</p>
                    </div>
                    <div class="service-footer">
                        <span class="service-price">₹${svc.price.toFixed(2)}</span>
                        <span class="service-time">Est. ${svc.durationMinutes} mins</span>
                    </div>
                </div>
            `;

            card.addEventListener('click', () => {
                if (selectedServiceCodes.has(svc.code)) {
                    selectedServiceCodes.delete(svc.code);
                    card.classList.remove('selected');
                } else {
                    selectedServiceCodes.add(svc.code);
                    card.classList.add('selected');
                }
                recalculateQuote();
            });

            catalogContainer.appendChild(card);
        });
    } catch (err) {
        console.error('Failed to load services:', err);
    }
}

function initFormListeners() {
    const durationInput = document.getElementById('duration-hours');
    const gateSelect = document.getElementById('preferred-gate');
    const bookingForm = document.getElementById('booking-form');

    if (durationInput) {
        durationInput.addEventListener('input', () => {
            const valDisplay = document.getElementById('duration-display');
            if (valDisplay) valDisplay.textContent = `${durationInput.value} hrs`;
            recalculateQuote();
        });
    }

    if (gateSelect) {
        gateSelect.addEventListener('change', recalculateQuote);
    }

    if (bookingForm) {
        bookingForm.addEventListener('submit', handleBookingSubmit);
    }
}

async function recalculateQuote() {
    const durationInput = document.getElementById('duration-hours');
    const gateSelect = document.getElementById('preferred-gate');

    const duration = durationInput ? parseFloat(durationInput.value) : 2.0;
    const gate = gateSelect ? gateSelect.value : 'Gate A';

    const payload = {
        vehicleType: selectedVehicleType,
        preferredGate: gate,
        durationHours: duration,
        serviceCodes: Array.from(selectedServiceCodes)
    };

    try {
        const res = await fetch('/api/reservations/quote', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!res.ok) return;
        currentQuote = await res.json();
        updateQuoteUI(currentQuote);
    } catch (err) {
        console.warn('Quote error:', err);
    }
}

function updateQuoteUI(quote) {
    if (!quote) return;

    const baseParkingElem = document.getElementById('summary-parking-fee');
    const servicesFeeElem = document.getElementById('summary-services-fee');
    const taxElem = document.getElementById('summary-tax');
    const totalElem = document.getElementById('summary-grand-total');
    const slotAllocElem = document.getElementById('summary-assigned-slot');
    const peakNotice = document.getElementById('summary-peak-notice');

    if (baseParkingElem) baseParkingElem.textContent = `₹${quote.baseParkingTotal.toFixed(2)}`;
    if (servicesFeeElem) servicesFeeElem.textContent = `₹${quote.servicesTotal.toFixed(2)}`;
    if (taxElem) taxElem.textContent = `₹${quote.tax.toFixed(2)}`;
    if (totalElem) totalElem.textContent = `₹${quote.grandTotal.toFixed(2)}`;

    if (slotAllocElem) {
        slotAllocElem.textContent = quote.slotNumber ? `Bay ${quote.slotNumber} (${quote.distanceToGateMeters}m to Elevator)` : 'Nearest SafeZone Bay';
    }

    if (peakNotice) {
        if (quote.peakMultiplier > 1.0) {
            peakNotice.style.display = 'block';
            peakNotice.textContent = `⚡ 1.25x Peak Rush Hour multiplier applied`;
        } else {
            peakNotice.style.display = 'none';
        }
    }
}

async function handleBookingSubmit(e) {
    e.preventDefault();

    const vehicleNumber = document.getElementById('vehicle-plate').value.trim();
    const driverName = document.getElementById('driver-name').value.trim();
    const driverPhone = document.getElementById('driver-phone').value.trim();
    const driverEmail = document.getElementById('driver-email').value.trim();
    const duration = parseFloat(document.getElementById('duration-hours').value);
    const gate = document.getElementById('preferred-gate').value;

    if (!vehicleNumber) {
        alert('Please enter your Vehicle License Plate Number.');
        return;
    }

    const payload = {
        vehicleNumber: vehicleNumber,
        driverName: driverName || 'Driver',
        driverPhone: driverPhone,
        driverEmail: driverEmail,
        vehicleType: selectedVehicleType,
        preferredGate: gate,
        durationHours: duration,
        serviceCodes: Array.from(selectedServiceCodes)
    };

    const submitBtn = document.getElementById('btn-submit-booking');
    if (submitBtn) {
        submitBtn.disabled = true;
        submitBtn.innerHTML = '✨ Allocating SafeZone Bay & Locking...';
    }

    try {
        const response = await fetch('/api/reservations/book', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        const data = await response.json();

        if (response.ok) {
            showReservationSuccessModal(data);
            loadTelemetryStats();
            loadParkingFloorMap();
        } else {
            alert('Reservation Failed: ' + (data.error || 'Server error occurred'));
        }
    } catch (err) {
        alert('Network error during reservation: ' + err.message);
    } finally {
        if (submitBtn) {
            submitBtn.disabled = false;
            submitBtn.innerHTML = '<span>✨ Reserve SafeZone Bay &amp; Generate QR Pass</span>';
        }
    }
}

function showReservationSuccessModal(reservation) {
    const modal = document.getElementById('ticket-modal');
    if (!modal) return;

    document.getElementById('ticket-code').textContent = reservation.reservationCode;
    document.getElementById('ticket-plate').textContent = reservation.vehicleNumber;
    document.getElementById('ticket-slot').textContent = reservation.slot ? `Bay ${reservation.slot.slotNumber}` : 'Auto-Fit';
    document.getElementById('ticket-gate').textContent = reservation.preferredGate;
    document.getElementById('ticket-duration').textContent = 'Guaranteed Stay';
    document.getElementById('ticket-total').textContent = `₹${reservation.estimatedTotal.toFixed(2)}`;

    const qrImg = document.getElementById('ticket-qr-image');
    if (qrImg) {
        if (reservation.qrCodeBase64 && reservation.qrCodeBase64.length > 20) {
            qrImg.src = reservation.qrCodeBase64;
        } else {
            qrImg.src = '/images/default-qr-pass.svg';
        }
        qrImg.onerror = () => {
            qrImg.src = '/images/default-qr-pass.svg';
        };
    }

    modal.classList.add('open');
}
