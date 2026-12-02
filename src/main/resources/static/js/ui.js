/* Aurora 3D theme interactions: reveal, tilt, navbar state. */
(() => {
    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    const finePointer = window.matchMedia('(pointer: fine)').matches;

    /* Active nav link */
    const path = (location.pathname.replace(/\/+$/, '') || '/');
    document.querySelectorAll('.navbar-custom .nav-link[href]').forEach((link) => {
        const href = link.getAttribute('href').replace(/\/+$/, '');
        if (href && href !== '' && (path === href || path.startsWith(href + '/'))) {
            link.classList.add('ui-active');
            link.setAttribute('aria-current', 'page');
        }
    });

    /* Navbar elevation on scroll */
    const navbar = document.querySelector('.navbar-custom');
    if (navbar) {
        const syncNav = () => navbar.classList.toggle('ui-scrolled', window.scrollY > 8);
        syncNav();
        window.addEventListener('scroll', syncNav, { passive: true });
    }

    const cards = Array.from(document.querySelectorAll('main .glass-card'));

    /* Reveal on scroll */
    if (!reduceMotion && 'IntersectionObserver' in window) {
        const io = new IntersectionObserver((entries) => {
            entries.forEach((entry) => {
                if (!entry.isIntersecting) return;
                const el = entry.target;
                el.classList.add('ui-in');
                io.unobserve(el);
                window.setTimeout(() => { el.style.transitionDelay = ''; }, 800);
            });
        }, { threshold: 0.08, rootMargin: '0px 0px -24px 0px' });

        cards.forEach((card, index) => {
            card.classList.add('ui-reveal');
            card.style.transitionDelay = Math.min(index * 35, 210) + 'ms';
            io.observe(card);
        });
    }

    /* Pointer-driven 3D tilt (desktop only, skip wide/table cards) */
    if (!reduceMotion && finePointer) {
        const tiltables = cards.filter((card) =>
            !card.querySelector('table, .modal, [data-bs-toggle="dropdown"]'));

        tiltables.forEach((card) => {
            let frame = null;
            card.addEventListener('pointermove', (event) => {
                const rect = card.getBoundingClientRect();
                const px = (event.clientX - rect.left) / rect.width;
                const py = (event.clientY - rect.top) / rect.height;
                card.style.setProperty('--mx', (px * 100).toFixed(1) + '%');
                card.style.setProperty('--my', (py * 100).toFixed(1) + '%');
                if (frame) return;
                frame = requestAnimationFrame(() => {
                    frame = null;
                    const max = rect.width > 900 ? 2.2 : 5;
                    const rx = (0.5 - py) * (max * 2);
                    const ry = (px - 0.5) * (max * 2);
                    card.style.transform = 'perspective(1100px) rotateX(' +
                        rx.toFixed(2) + 'deg) rotateY(' + ry.toFixed(2) + 'deg) translateZ(0)';
                    card.classList.add('ui-tilting');
                });
            });
            card.addEventListener('pointerleave', () => {
                card.style.transform = '';
                card.classList.remove('ui-tilting');
            });
        });
    }

    /* Button press feedback */
    document.addEventListener('pointerdown', (event) => {
        const btn = event.target.closest('.btn');
        if (btn) btn.classList.add('ui-pressed');
    }, { passive: true });
    document.addEventListener('pointerup', () => {
        document.querySelectorAll('.btn.ui-pressed').forEach((b) => b.classList.remove('ui-pressed'));
    }, { passive: true });
})();
