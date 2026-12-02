/* Neo-Spatial 3D Interactive Engine: parallax, tilt, count-up, copy chips, ballot selection. */
(() => {
    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    const finePointer = window.matchMedia('(pointer: fine)').matches;

    /* 1. Active nav link */
    const path = (location.pathname.replace(/\/+$/, '') || '/');
    document.querySelectorAll('.navbar-custom .nav-link[href]').forEach((link) => {
        const href = link.getAttribute('href').replace(/\/+$/, '');
        if (href && href !== '' && (path === href || path.startsWith(href + '/'))) {
            link.classList.add('ui-active');
            link.setAttribute('aria-current', 'page');
        }
    });

    /* 2. Navbar elevation on scroll */
    const navbar = document.querySelector('.navbar-custom');
    if (navbar) {
        const syncNav = () => navbar.classList.toggle('ui-scrolled', window.scrollY > 8);
        syncNav();
        window.addEventListener('scroll', syncNav, { passive: true });
    }

    /* 3. Global 3D pointer parallax (--px, --py in [-1, 1]) */
    if (!reduceMotion && finePointer) {
        let pFrame = null;
        window.addEventListener('pointermove', (event) => {
            if (pFrame) return;
            pFrame = requestAnimationFrame(() => {
                pFrame = null;
                const nx = ((event.clientX / window.innerWidth) - 0.5) * 2;
                const ny = ((event.clientY / window.innerHeight) - 0.5) * 2;
                document.documentElement.style.setProperty('--px', nx.toFixed(3));
                document.documentElement.style.setProperty('--py', ny.toFixed(3));
            });
        }, { passive: true });
    }

    /* 4. Reveal on scroll */
    const cards = Array.from(document.querySelectorAll('main .glass-card'));
    if (!reduceMotion && 'IntersectionObserver' in window) {
        const io = new IntersectionObserver((entries) => {
            entries.forEach((entry) => {
                if (!entry.isIntersecting) return;
                const el = entry.target;
                el.classList.add('ui-in');
                io.unobserve(el);
                window.setTimeout(() => { el.style.transitionDelay = ''; }, 750);
            });
        }, { threshold: 0.06, rootMargin: '0px 0px -16px 0px' });

        cards.forEach((card, index) => {
            card.classList.add('ui-reveal');
            card.style.transitionDelay = Math.min(index * 30, 180) + 'ms';
            io.observe(card);
        });
    }

    /* 5. Pointer-driven 3D tilt + glare */
    if (!reduceMotion && finePointer) {
        const tiltables = [
            ...cards.filter((card) =>
                !card.querySelector('table, .modal, [data-bs-toggle="dropdown"], canvas') &&
                !card.classList.contains('no-tilt')),
            ...Array.from(document.querySelectorAll('.candidate-card'))
        ];

        tiltables.forEach((card) => {
            let frame = null;
            card.addEventListener('pointermove', (event) => {
                const rect = card.getBoundingClientRect();
                if (!rect.width || !rect.height) return;
                const px = (event.clientX - rect.left) / rect.width;
                const py = (event.clientY - rect.top) / rect.height;
                card.style.setProperty('--mx', (px * 100).toFixed(1) + '%');
                card.style.setProperty('--my', (py * 100).toFixed(1) + '%');
                if (frame) return;
                frame = requestAnimationFrame(() => {
                    frame = null;
                    const max = rect.width > 820 ? 1.8 : 4.5;
                    const rx = (0.5 - py) * (max * 2);
                    const ry = (px - 0.5) * (max * 2);
                    card.style.transform =
                        `perspective(1100px) rotateX(${rx.toFixed(2)}deg) rotateY(${ry.toFixed(2)}deg) translateZ(4px)`;
                    card.classList.add('ui-tilting');
                });
            });
            card.addEventListener('pointerleave', () => {
                card.style.transform = '';
                card.classList.remove('ui-tilting');
            });
        });
    }

    /* 6. Animated count-up for numeric KPIs */
    if (!reduceMotion) {
        document.querySelectorAll('[data-countup]').forEach((el) => {
            const raw = el.textContent.trim();
            const target = parseInt(raw, 10);
            if (isNaN(target) || target <= 0) return;
            const duration = 550;
            const start = performance.now();
            const tick = (now) => {
                const progress = Math.min((now - start) / duration, 1);
                const eased = 1 - Math.pow(1 - progress, 3);
                el.textContent = Math.round(target * eased);
                if (progress < 1) requestAnimationFrame(tick);
            };
            requestAnimationFrame(tick);
        });
    }

    /* 7. Candidate card active 3D highlight sync */
    function syncCandidateCards() {
        document.querySelectorAll('.candidate-card').forEach((card) => {
            const input = card.querySelector('input.candidate-select');
            card.classList.toggle('is-selected', Boolean(input && input.checked));
        });
    }
    document.addEventListener('change', (event) => {
        if (event.target.matches('input.candidate-select')) {
            syncCandidateCards();
        }
    });
    document.addEventListener('click', (event) => {
        if (event.target.closest('.candidate-card')) {
            window.setTimeout(syncCandidateCards, 0);
        }
    });

    /* 8. Click-to-copy helper with floating toast */
    function showToast(msg) {
        let toast = document.getElementById('uiFloatingToast');
        if (!toast) {
            toast = document.createElement('div');
            toast.id = 'uiFloatingToast';
            toast.className = 'ui-toast';
            document.body.appendChild(toast);
        }
        toast.textContent = msg;
        toast.classList.add('show');
        clearTimeout(toast._hideTimer);
        toast._hideTimer = setTimeout(() => toast.classList.remove('show'), 1800);
    }
    window.uiShowToast = showToast;

    document.addEventListener('click', (event) => {
        const chip = event.target.closest('[data-copy]');
        if (!chip) return;
        const val = chip.getAttribute('data-copy');
        if (!val || !navigator.clipboard) return;
        navigator.clipboard.writeText(val).then(() => showToast('Copied to clipboard'));
    });

    /* 9. Button tactile press */
    document.addEventListener('pointerdown', (event) => {
        const btn = event.target.closest('.btn');
        if (btn) btn.classList.add('ui-pressed');
    }, { passive: true });
    document.addEventListener('pointerup', () => {
        document.querySelectorAll('.btn.ui-pressed').forEach((b) => b.classList.remove('ui-pressed'));
    }, { passive: true });
})();
