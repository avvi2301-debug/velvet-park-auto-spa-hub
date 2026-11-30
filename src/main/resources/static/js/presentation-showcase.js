// ===================================================================
// SMART RESERVATION PARKING & VEHICLE SERVICE SYSTEM
// Academic Presentation Showcase Viewer (Slides 1 - 8)
// Authors: Surbhi Kokate & Avanti Bitla
// ===================================================================

const presentationSlides = [
    {
        slideNum: 1,
        title: "Smart Reservation Parking & Vehicle Service System",
        tag: "</> JAVA MINI PROJECT",
        subtitle: "An integrated backend engine & mobile application combining real-time parking slot allocation with scheduled vehicle care services.",
        authors: [
            { name: "Surbhi Kokate", role: "Java Backend & Algorithm Engineer" },
            { name: "Avanti Bitla", role: "App UI/UX & API Architect" }
        ],
        type: "cover"
    },
    {
        slideNum: 2,
        title: "1. Project Introduction",
        subtitle: "Connecting Urban Parking & Car Care",
        content: `
            <p style="margin-bottom: 20px; color: var(--text-muted); font-size: 1.05rem;">
                Modern drivers spend significant time searching for parking spaces in busy hubs, while vehicle servicing often requires an additional dedicated trip and long wait times.
            </p>
            <div style="display: grid; gap: 16px;">
                <div style="background: rgba(0, 242, 254, 0.08); border-left: 4px solid var(--cyan-primary); padding: 14px 18px; border-radius: 8px;">
                    <strong style="color: var(--cyan-primary);">Dual Utility Engine:</strong> Enables drivers to reserve guaranteed parking spots while scheduling car care (wash, oil check, detailing) during their parking stay.
                </div>
                <div style="background: rgba(16, 185, 129, 0.08); border-left: 4px solid var(--emerald-green); padding: 14px 18px; border-radius: 8px;">
                    <strong style="color: var(--emerald-green);">Zero Waiting Time:</strong> Eliminates searching for parking bays and optimizes vehicle maintenance downtime.
                </div>
                <div style="background: rgba(139, 92, 246, 0.08); border-left: 4px solid var(--purple-glow); padding: 14px 18px; border-radius: 8px;">
                    <strong style="color: var(--purple-glow);">Smart Mobile App Ready:</strong> Architected with modular RESTful endpoints ready for Android / Flutter mobile client integration.
                </div>
            </div>
        `
    },
    {
        slideNum: 3,
        title: "2. Project Abstraction",
        subtitle: "Architectural Pillars & Algorithmic Foundation",
        content: `
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 18px;">
                <div style="background: rgba(15, 27, 56, 0.7); border: 1px solid var(--border-cyan); padding: 22px; border-radius: 16px;">
                    <div style="font-size: 1.8rem; margin-bottom: 10px;">☕</div>
                    <h4 style="color: var(--cyan-primary); margin-bottom: 8px;">Core Java Architecture</h4>
                    <p style="font-size: 0.85rem; color: var(--text-muted);">
                        Built using robust Object-Oriented Programming (OOP) principles in Java, utilizing state management for slots, users, and service orders with thread-safe execution.
                    </p>
                </div>
                <div style="background: rgba(15, 27, 56, 0.7); border: 1px solid var(--border-cyan); padding: 22px; border-radius: 16px;">
                    <div style="font-size: 1.8rem; margin-bottom: 10px;">🎯</div>
                    <h4 style="color: var(--cyan-primary); margin-bottom: 8px;">Smart Slot Allocation</h4>
                    <p style="font-size: 0.85rem; color: var(--text-muted);">
                        Implements a <strong>Nearest-Bay Best-Fit algorithm</strong> that automatically assigns available slots based on vehicle dimensions, proximity to gates, and booked duration.
                    </p>
                </div>
                <div style="background: rgba(15, 27, 56, 0.7); border: 1px solid var(--border-cyan); padding: 22px; border-radius: 16px;">
                    <div style="font-size: 1.8rem; margin-bottom: 10px;">⚡</div>
                    <h4 style="color: var(--cyan-primary); margin-bottom: 8px;">Dynamic Fee Engine</h4>
                    <p style="font-size: 0.85rem; color: var(--text-muted);">
                        Features an automated billing core calculating hourly rates, add-on service packages, and overstay penalty fees accurately with time-stamped logs.
                    </p>
                </div>
            </div>
        `
    },
    {
        slideNum: 4,
        title: "3. System Workflow & Key Features",
        subtitle: "4-Stage Frictionless Driver Journey",
        content: `
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 14px;">
                <div style="background: rgba(15, 25, 50, 0.8); border: 1px solid rgba(255,255,255,0.08); padding: 18px; border-radius: 14px; text-align: center;">
                    <span style="background: var(--cyan-primary); color: #050811; font-weight: 900; font-size: 0.72rem; padding: 4px 10px; border-radius: 6px;">STEP 01</span>
                    <h4 style="margin: 12px 0 6px 0; color: #fff;">Slot Search &amp; Select</h4>
                    <p style="font-size: 0.78rem; color: var(--text-muted);">Driver searches available slots near destination, selects vehicle type (2W/4W) and desired time window.</p>
                </div>
                <div style="background: rgba(15, 25, 50, 0.8); border: 1px solid rgba(255,255,255,0.08); padding: 18px; border-radius: 14px; text-align: center;">
                    <span style="background: var(--purple-glow); color: #fff; font-weight: 900; font-size: 0.72rem; padding: 4px 10px; border-radius: 6px;">STEP 02</span>
                    <h4 style="margin: 12px 0 6px 0; color: #fff;">Add Vehicle Service</h4>
                    <p style="font-size: 0.78rem; color: var(--text-muted);">Optionally selects car wash, detailing, or inspection to be performed while the car remains safely parked.</p>
                </div>
                <div style="background: rgba(15, 25, 50, 0.8); border: 1px solid rgba(255,255,255,0.08); padding: 18px; border-radius: 14px; text-align: center;">
                    <span style="background: var(--emerald-green); color: #050811; font-weight: 900; font-size: 0.72rem; padding: 4px 10px; border-radius: 6px;">STEP 03</span>
                    <h4 style="margin: 12px 0 6px 0; color: #fff;">Backend Lock &amp; QR</h4>
                    <p style="font-size: 0.78rem; color: var(--text-muted);">Java engine temporarily locks the assigned slot, processes reservation, and generates a digital check-in QR code.</p>
                </div>
                <div style="background: rgba(15, 25, 50, 0.8); border: 1px solid rgba(255,255,255,0.08); padding: 18px; border-radius: 14px; text-align: center;">
                    <span style="background: var(--blue-accent); color: #fff; font-weight: 900; font-size: 0.72rem; padding: 4px 10px; border-radius: 6px;">STEP 04</span>
                    <h4 style="margin: 12px 0 6px 0; color: #fff;">Check-out &amp; Bill</h4>
                    <p style="font-size: 0.78rem; color: var(--text-muted);">Automated gate check-out validates stay duration, calculates overstay penalties (if any), and issues single digital receipt.</p>
                </div>
            </div>
        `
    },
    {
        slideNum: 5,
        title: "4. Languages & Technologies Used",
        subtitle: "Production Enterprise Tech Stack",
        content: `
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px;">
                <div style="background: rgba(15, 27, 56, 0.75); border: 1px solid var(--border-cyan); border-radius: 14px; padding: 18px;">
                    <h4 style="color: var(--cyan-primary); margin-bottom: 6px;">☕ Java Core Engine</h4>
                    <p style="font-size: 0.78rem; color: var(--text-muted);">JDK 17/21 Object-Oriented principles, Data Structures, Threads, Concurrency Locks, Streams.</p>
                </div>
                <div style="background: rgba(15, 27, 56, 0.75); border: 1px solid var(--border-cyan); border-radius: 14px; padding: 18px;">
                    <h4 style="color: var(--cyan-primary); margin-bottom: 6px;">🍃 Spring Boot API</h4>
                    <p style="font-size: 0.78rem; color: var(--text-muted);">REST API endpoints, JSON request validation, MVC Controller architecture.</p>
                </div>
                <div style="background: rgba(15, 27, 56, 0.75); border: 1px solid var(--border-cyan); border-radius: 14px; padding: 18px;">
                    <h4 style="color: var(--cyan-primary); margin-bottom: 6px;">🐬 MySQL 8.0</h4>
                    <p style="font-size: 0.78rem; color: var(--text-muted);">Relational database schema storing Slots, Users, Services &amp; Reservations.</p>
                </div>
                <div style="background: rgba(15, 27, 56, 0.75); border: 1px solid var(--border-cyan); border-radius: 14px; padding: 18px;">
                    <h4 style="color: var(--cyan-primary); margin-bottom: 6px;">💻 App Frontend</h4>
                    <p style="font-size: 0.78rem; color: var(--text-muted);">Cyber-luminescent dark UI, CSS3 Transitions, Glassmorphism, QR Pass rendering.</p>
                </div>
                <div style="background: rgba(15, 27, 56, 0.75); border: 1px solid var(--border-cyan); border-radius: 14px; padding: 18px;">
                    <h4 style="color: var(--cyan-primary); margin-bottom: 6px;">🧪 JUnit 5</h4>
                    <p style="font-size: 0.78rem; color: var(--text-muted);">Unit testing framework verifying fee calculations and slot locking logic.</p>
                </div>
                <div style="background: rgba(15, 27, 56, 0.75); border: 1px solid var(--border-cyan); border-radius: 14px; padding: 18px;">
                    <h4 style="color: var(--cyan-primary); margin-bottom: 6px;">📦 Maven</h4>
                    <p style="font-size: 0.78rem; color: var(--text-muted);">Build automation and dependency management for the Java ecosystem.</p>
                </div>
            </div>
        `
    },
    {
        slideNum: 6,
        title: "5. Problem Statement & Future Roadmap",
        subtitle: "Next-Gen IoT & Smart City Integrations",
        content: `
            <div style="background: rgba(239, 68, 68, 0.12); border: 1px solid rgba(239, 68, 68, 0.3); border-radius: 12px; padding: 14px 18px; margin-bottom: 20px;">
                <strong style="color: var(--rose-danger);">⚠️ Problem Statement:</strong>
                <span style="color: #fca5a5; font-size: 0.9rem;"> Urban drivers lose 20+ minutes per trip hunting for open parking bays while vehicle servicing remains a fragmented, separate task requiring dedicated weekend travel and queueing.</span>
            </div>
            <h4 style="color: var(--cyan-primary); margin-bottom: 12px; font-size: 1.05rem;">Future Innovation Roadmap:</h4>
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px;">
                <div style="background: rgba(15, 25, 52, 0.85); border: 1px solid var(--border-cyan); border-radius: 14px; padding: 18px;">
                    <h4 style="color: #fff; margin-bottom: 6px;">📷 ANPR Camera Entry</h4>
                    <p style="font-size: 0.78rem; color: var(--text-muted);">Automatic License Plate Recognition for seamless gate access control without tickets.</p>
                </div>
                <div style="background: rgba(15, 25, 52, 0.85); border: 1px solid var(--border-cyan); border-radius: 14px; padding: 18px;">
                    <h4 style="color: #fff; margin-bottom: 6px;">⚡ EV Charging Hubs</h4>
                    <p style="font-size: 0.78rem; color: var(--text-muted);">Smart reservation of bays integrated with EV fast-chargers &amp; automated kilowatt billing.</p>
                </div>
                <div style="background: rgba(15, 25, 52, 0.85); border: 1px solid var(--border-cyan); border-radius: 14px; padding: 18px;">
                    <h4 style="color: #fff; margin-bottom: 6px;">📡 IoT Ground Sensors</h4>
                    <p style="font-size: 0.78rem; color: var(--text-muted);">Real-time bay occupancy detection using ultrasonic &amp; magnetic floor sensors.</p>
                </div>
            </div>
        `
    },
    {
        slideNum: 7,
        title: "6. Project Conclusion",
        subtitle: "Key Highlights & Strategic Impact",
        content: `
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(260px, 1fr)); gap: 18px;">
                <div style="background: rgba(15, 27, 56, 0.8); border: 1px solid var(--border-cyan); padding: 22px; border-radius: 16px;">
                    <h4 style="color: var(--cyan-primary); margin-bottom: 8px;">🎯 High Daily Utility</h4>
                    <p style="font-size: 0.82rem; color: var(--text-muted);">Combines two essential urban driver needs (parking &amp; car maintenance) into a unified digital workflow, significantly cutting down urban travel waste and downtime.</p>
                </div>
                <div style="background: rgba(15, 27, 56, 0.8); border: 1px solid var(--border-cyan); padding: 22px; border-radius: 16px;">
                    <h4 style="color: var(--cyan-primary); margin-bottom: 8px;">⚙️ Modular Java Backend</h4>
                    <p style="font-size: 0.82rem; color: var(--text-muted);">The clean Object-Oriented design provides easily extensible modules for adding new payment gateways, multi-city parking lots, or complex service packages.</p>
                </div>
                <div style="background: rgba(15, 27, 56, 0.8); border: 1px solid var(--border-cyan); padding: 22px; border-radius: 16px;">
                    <h4 style="color: var(--cyan-primary); margin-bottom: 8px;">📈 Scalable Infrastructure</h4>
                    <p style="font-size: 0.82rem; color: var(--text-muted);">Engineered with Spring Boot REST APIs that allow effortless future expansion to mobile platforms (Android/iOS) and third-party garage management systems.</p>
                </div>
                <div style="background: rgba(15, 27, 56, 0.8); border: 1px solid var(--border-cyan); padding: 22px; border-radius: 16px;">
                    <h4 style="color: var(--cyan-primary); margin-bottom: 8px;">🏙️ Smart City Ready</h4>
                    <p style="font-size: 0.82rem; color: var(--text-muted);">Lays the software foundation for modern smart city parking management and automated vehicular service ecosystems.</p>
                </div>
            </div>
        `
    },
    {
        slideNum: 8,
        title: "Thank You!",
        tag: "</> JAVA MINI PROJECT",
        subtitle: "For giving your Precious Time and For Listening.",
        authors: [
            { name: "Team of 2 Members", role: "Surbhi Kokate & Avanti Bitla" },
            { name: "Email Inquiries", role: "parkingsytem@gmail.com" }
        ],
        type: "cover"
    }
];

let currentSlideIdx = 0;

document.addEventListener('DOMContentLoaded', () => {
    initPresentationViewer();
});

function initPresentationViewer() {
    renderCurrentSlide();

    const prevBtn = document.getElementById('slide-prev-btn');
    const nextBtn = document.getElementById('slide-next-btn');

    if (prevBtn) {
        prevBtn.addEventListener('click', () => {
            if (currentSlideIdx > 0) {
                currentSlideIdx--;
                renderCurrentSlide();
            }
        });
    }

    if (nextBtn) {
        nextBtn.addEventListener('click', () => {
            if (currentSlideIdx < presentationSlides.length - 1) {
                currentSlideIdx++;
                renderCurrentSlide();
            }
        });
    }
}

function renderCurrentSlide() {
    const slide = presentationSlides[currentSlideIdx];
    const container = document.getElementById('slide-content-container');
    const indicator = document.getElementById('slide-counter-badge');
    const prevBtn = document.getElementById('slide-prev-btn');
    const nextBtn = document.getElementById('slide-next-btn');

    if (indicator) {
        indicator.textContent = `Slide ${slide.slideNum} of ${presentationSlides.length}`;
    }

    if (prevBtn) prevBtn.disabled = (currentSlideIdx === 0);
    if (nextBtn) nextBtn.disabled = (currentSlideIdx === presentationSlides.length - 1);

    if (!container) return;

    if (slide.type === 'cover') {
        container.innerHTML = `
            <div style="text-align: center; padding: 40px 20px;">
                <div class="project-tag" style="margin-bottom: 16px;">${slide.tag}</div>
                <h1 style="font-size: 2.8rem; font-weight: 900; margin-bottom: 16px; background: linear-gradient(90deg, #fff, var(--cyan-primary), #c084fc); -webkit-background-clip: text; -webkit-text-fill-color: transparent;">
                    ${slide.title}
                </h1>
                <p style="font-size: 1.15rem; color: var(--text-muted); max-width: 720px; margin: 0 auto 36px auto;">
                    ${slide.subtitle}
                </p>
                <div style="display: flex; justify-content: center; gap: 32px; flex-wrap: wrap;">
                    ${slide.authors.map(a => `
                        <div style="background: rgba(15,25,50,0.8); border: 1px solid var(--border-cyan); padding: 14px 24px; border-radius: 14px;">
                            <h4 style="color: #fff; font-size: 1rem;">${a.name}</h4>
                            <p style="color: var(--cyan-primary); font-size: 0.8rem; font-family: var(--font-mono);">${a.role}</p>
                        </div>
                    `).join('')}
                </div>
            </div>
        `;
    } else {
        container.innerHTML = `
            <div>
                <h2 style="font-size: 2rem; font-weight: 900; margin-bottom: 6px; color: #fff;">${slide.title}</h2>
                <h3 style="font-size: 1.1rem; color: var(--cyan-primary); margin-bottom: 24px; font-weight: 600;">${slide.subtitle}</h3>
                <div style="margin-top: 16px;">${slide.content}</div>
            </div>
        `;
    }
}
