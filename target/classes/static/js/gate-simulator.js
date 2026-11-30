// ===================================================================
// VELVET PARK & AUTO-SPA
// Gate Simulator & ANPR Camera Access Controller
// ===================================================================

document.addEventListener('DOMContentLoaded', () => {
    initAnprSimulator();
    initCheckOutSimulator();
});

function initAnprSimulator() {
    const scanBtn = document.getElementById('btn-anpr-scan');
    const plateInput = document.getElementById('anpr-plate-input');
    const gateSelect = document.getElementById('anpr-gate-select');
    const dirSelect = document.getElementById('anpr-direction-select');
    const laserLine = document.getElementById('anpr-laser-beam');

    document.querySelectorAll('.btn-quick-plate').forEach(btn => {
        btn.addEventListener('click', () => {
            const plate = btn.getAttribute('data-plate');
            if (plateInput) plateInput.value = plate;
        });
    });

    if (scanBtn) {
        scanBtn.addEventListener('click', async () => {
            const plate = plateInput ? plateInput.value.trim().toUpperCase() : 'MH-12-EV-9999';
            const gate = gateSelect ? gateSelect.value : 'Gate A';
            const dir = dirSelect ? dirSelect.value : 'ENTRY';

            if (!plate) {
                alert('Please enter or select a license plate to simulate ANPR scan.');
                return;
            }

            if (laserLine) laserLine.classList.add('laser-active');
            logToTerminal(`[ANPR CAMERA ${gate}] Scanning license plate optical stream...`);

            scanBtn.disabled = true;
            scanBtn.textContent = 'Scanning Camera Feed...';

            setTimeout(async () => {
                try {
                    const response = await fetch('/api/anpr/scan', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify({ licensePlate: plate, gate: gate, direction: dir })
                    });

                    const data = await response.json();
                    if (laserLine) laserLine.classList.remove('laser-active');

                    logToTerminal(`>>> PLATE OCR DETECTED: [${data.licensePlateDetected}] (Confidence: ${data.ocrConfidence.toFixed(1)}%, Latency: ${data.recognitionLatencyMs}ms)`);
                    logToTerminal(`>>> BARRIER STATUS: [${data.barrierStatus}]`);
                    logToTerminal(`>>> SYSTEM ACTION: ${data.message}`);

                    const barrierIndicator = document.getElementById('gate-barrier-status');
                    if (barrierIndicator) {
                        if (data.barrierStatus === 'OPENED') {
                            barrierIndicator.textContent = 'BARRIER: OPEN (WELCOME 🌸)';
                            barrierIndicator.style.background = 'rgba(52, 211, 153, 0.2)';
                            barrierIndicator.style.color = 'var(--emerald-safe)';
                            barrierIndicator.style.borderColor = 'var(--emerald-safe)';
                        } else {
                            barrierIndicator.textContent = 'BARRIER: CLOSED (DENIED)';
                            barrierIndicator.style.background = 'rgba(244, 63, 94, 0.2)';
                            barrierIndicator.style.color = 'var(--rose-occupied)';
                            barrierIndicator.style.borderColor = 'var(--rose-occupied)';
                        }
                    }

                    loadTelemetryStats();
                    loadParkingFloorMap();

                } catch (err) {
                    logToTerminal(`[ERROR] ANPR scanning failed: ${err.message}`);
                } finally {
                    scanBtn.disabled = false;
                    scanBtn.textContent = 'Trigger ANPR Camera Scan';
                }
            }, 800);
        });
    }
}

function logToTerminal(msg) {
    const screen = document.getElementById('anpr-terminal-log');
    if (!screen) return;
    const line = document.createElement('div');
    line.style.marginBottom = '6px';
    const timestamp = new Date().toLocaleTimeString();
    line.textContent = `[${timestamp}] ${msg}`;
    screen.appendChild(line);
    screen.scrollTop = screen.scrollHeight;
}

function initCheckOutSimulator() {
    const checkOutBtn = document.getElementById('btn-process-checkout');
    const overstaySlider = document.getElementById('overstay-slider');
    const overstayDisplay = document.getElementById('overstay-slider-val');

    if (overstaySlider && overstayDisplay) {
        overstaySlider.addEventListener('input', () => {
            const mins = parseInt(overstaySlider.value);
            overstayDisplay.textContent = `${mins} mins`;
        });
    }

    if (checkOutBtn) {
        checkOutBtn.addEventListener('click', async () => {
            const resCodeInput = document.getElementById('checkout-res-code');
            const code = resCodeInput ? resCodeInput.value.trim().toUpperCase() : '';
            const overstayMins = overstaySlider ? parseInt(overstaySlider.value) : 0;

            if (!code) {
                alert('Please enter an active Reservation Code (e.g., from your generated QR pass).');
                return;
            }

            checkOutBtn.disabled = true;
            checkOutBtn.textContent = 'Calculating Dynamic Bill...';

            try {
                const response = await fetch('/api/reservations/check-out', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        reservationCode: code,
                        simulatedOverstayMinutes: overstayMins,
                        paymentMethod: 'Fastag / Unified Digital Settlement'
                    })
                });

                const data = await response.json();
                if (response.ok) {
                    renderCheckoutReceipt(data);
                    loadTelemetryStats();
                    loadParkingFloorMap();
                } else {
                    alert('Check-out failed: ' + (data.error || 'Invalid or already checked out booking.'));
                }
            } catch (err) {
                alert('Check-out network error: ' + err.message);
            } finally {
                checkOutBtn.disabled = false;
                checkOutBtn.textContent = 'Generate Final Bill & Check-Out';
            }
        });
    }
}

function renderCheckoutReceipt(invoice) {
    const receiptContainer = document.getElementById('receipt-container');
    if (!receiptContainer) return;

    receiptContainer.style.display = 'block';
    receiptContainer.className = 'receipt-animate';
    receiptContainer.innerHTML = `
        <div style="background: #ffffff; color: #140f26; border-radius: 20px; padding: 30px; box-shadow: 0 18px 50px rgba(0,0,0,0.5); font-family: var(--font-mono); font-size: 0.85rem; max-width: 440px; margin: 24px auto; border-top: 6px solid #fb7185;">
            <div style="text-align: center; border-bottom: 2px dashed #fbcfe8; padding-bottom: 16px; margin-bottom: 16px;">
                <h3 style="font-size: 1.25rem; font-weight: 900; margin-bottom: 4px; color: #fb7185;">VELVET PARK &amp; AUTO-SPA ✨</h3>
                <p style="font-size: 0.72rem; color: #64748b;">AUTOMATED GATE RECEIPT &amp; TAX INVOICE</p>
                <p style="font-size: 0.76rem; font-weight: 800; margin-top: 6px; color: #140f26;">Invoice: ${invoice.invoiceNumber}</p>
            </div>

            <div style="display: flex; justify-content: space-between; margin-bottom: 8px;">
                <span style="color: #64748b;">Vehicle Plate:</span>
                <strong>${invoice.vehicleNumber}</strong>
            </div>
            <div style="display: flex; justify-content: space-between; margin-bottom: 8px;">
                <span style="color: #64748b;">Driver Name:</span>
                <strong>${invoice.driverName}</strong>
            </div>
            <div style="display: flex; justify-content: space-between; margin-bottom: 8px;">
                <span style="color: #64748b;">Assigned Bay:</span>
                <strong>Bay ${invoice.slotNumber}</strong>
            </div>
            <div style="display: flex; justify-content: space-between; margin-bottom: 14px;">
                <span style="color: #64748b;">Billed Duration:</span>
                <strong>${invoice.actualHours.toFixed(1)} Hours</strong>
            </div>

            <div style="border-top: 1px dashed #fbcfe8; padding-top: 12px; margin-bottom: 12px;">
                <div style="display: flex; justify-content: space-between; margin-bottom: 6px;">
                    <span>SafeZone Base Parking:</span>
                    <span>₹${invoice.parkingFee.toFixed(2)}</span>
                </div>
                <div style="display: flex; justify-content: space-between; margin-bottom: 6px;">
                    <span>Auto-Spa Treatments:</span>
                    <span>₹${invoice.servicesFee.toFixed(2)}</span>
                </div>
                ${invoice.peakHourSurcharge > 0 ? `
                <div style="display: flex; justify-content: space-between; margin-bottom: 6px; color: #d97706;">
                    <span>Peak Surge Multiplier:</span>
                    <span>+₹${invoice.peakHourSurcharge.toFixed(2)}</span>
                </div>` : ''}
                ${invoice.overstayPenalty > 0 ? `
                <div style="display: flex; justify-content: space-between; margin-bottom: 6px; color: #e11d48; font-weight: 800;">
                    <span>Overstay Penalty (${invoice.overstayMinutes}m):</span>
                    <span>+₹${invoice.overstayPenalty.toFixed(2)}</span>
                </div>` : ''}
                <div style="display: flex; justify-content: space-between; margin-bottom: 6px; color: #64748b;">
                    <span>GST / Sales Tax (18%):</span>
                    <span>₹${invoice.tax.toFixed(2)}</span>
                </div>
            </div>

            <div style="border-top: 2px solid #140f26; padding-top: 12px; display: flex; justify-content: space-between; font-size: 1.25rem; font-weight: 900; margin-bottom: 16px;">
                <span>GRAND TOTAL:</span>
                <span style="color: #fb7185;">₹${invoice.grandTotal.toFixed(2)}</span>
            </div>

            <div style="background: #fdf2f8; padding: 12px; border-radius: 12px; text-align: center; font-size: 0.74rem; color: #831843; margin-bottom: 16px;">
                Payment Mode: <strong>${invoice.paymentMethod}</strong> • Status: <strong style="color: #16a34a;">${invoice.paymentStatus}</strong>
            </div>

            <button onclick="window.print()" style="width: 100%; padding: 12px; background: linear-gradient(135deg, #fb7185, #c084fc); color: #fff; border: none; border-radius: 10px; font-weight: 800; cursor: pointer; box-shadow: 0 4px 15px rgba(244, 114, 182, 0.4);">
                🖨️ Print Digital Receipt
            </button>
        </div>
    `;
    receiptContainer.scrollIntoView({ behavior: 'smooth' });
}
