/* ==========================================================================
   Tasbih Online — "শান্তির দরজা" Interactive Script
   Pure vanilla JS · Zero external dependencies · Reduced-motion safe
   ========================================================================== */
(function () {
  'use strict';

  const reducedMotionQuery = window.matchMedia('(prefers-reduced-motion: reduce)');
  const desktopTunnelQuery = window.matchMedia('(min-width: 960px)');

  const BN_DIGITS = ['০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'];
  function toBn(num) {
    return String(num)
      .split('')
      .map((ch) => (ch >= '0' && ch <= '9' ? BN_DIGITS[Number(ch)] : ch))
      .join('');
  }

  /* 1. Render 33 orbiting tasbih beads around the Hero door */
  function initOrbitingBeads() {
    const svg = document.getElementById('hero-beads-svg');
    if (!svg) return;

    const ns = 'http://www.w3.org/2000/svg';
    const cx = 210;
    const cy = 210;
    const r = 188;
    const total = 33;

    for (let i = 0; i < total; i++) {
      const angle = (i / total) * Math.PI * 2 - Math.PI / 2;
      const x = cx + Math.cos(angle) * r;
      const y = cy + Math.sin(angle) * r;
      const bead = document.createElementNS(ns, 'circle');
      const isMarker = i === 0 || i === 11 || i === 22;

      bead.setAttribute('cx', x.toFixed(1));
      bead.setAttribute('cy', y.toFixed(1));
      bead.setAttribute('r', isMarker ? '5.2' : '3.6');
      bead.setAttribute(
        'fill',
        isMarker ? 'rgba(47, 191, 138, 0.85)' : 'rgba(212, 168, 83, 0.72)'
      );
      bead.setAttribute(
        'stroke',
        isMarker ? 'rgba(245, 235, 215, 0.7)' : 'rgba(255, 236, 179, 0.35)'
      );
      bead.setAttribute('stroke-width', '1');
      svg.appendChild(bead);
    }
  }

  /* 2. Hero intro skip + 3-layer gentle parallax + hover/enter transition */
  function initHeroExperience() {
    const hero = document.getElementById('hero');
    const doorStage = document.getElementById('hero-door-stage');
    const skipBtn = document.getElementById('skip-intro-btn');
    const portalOverlay = document.getElementById('portal-transition');
    const enterLinks = document.querySelectorAll('.js-enter-door');
    const layers = document.querySelectorAll('.parallax-layer');

    let introSkipped = reducedMotionQuery.matches;
    let navTimer = null;

    if (skipBtn && hero) {
      skipBtn.addEventListener('click', () => {
        introSkipped = true;
        hero.classList.add('intro-skipped');
        skipBtn.setAttribute('aria-pressed', 'true');
        skipBtn.textContent = 'অ্যানিমেশন বন্ধ ✓';
        layers.forEach((layer) => {
          layer.style.transform = '';
        });
      });
    }

    const heroEnterBtn = document.getElementById('hero-enter-btn');
    if (hero && heroEnterBtn) {
      const addHover = () => hero.classList.add('is-cta-hovered');
      const removeHover = () => hero.classList.remove('is-cta-hovered');
      heroEnterBtn.addEventListener('mouseenter', addHover);
      heroEnterBtn.addEventListener('mouseleave', removeHover);
      heroEnterBtn.addEventListener('focus', addHover);
      heroEnterBtn.addEventListener('blur', removeHover);
    }

    if (hero && layers.length > 0 && !reducedMotionQuery.matches) {
      let rafPending = false;
      let targetX = 0;
      let targetY = 0;

      const applyParallax = () => {
        rafPending = false;
        if (introSkipped || reducedMotionQuery.matches) return;
        const scrollShift = Math.min(window.scrollY * 0.08, 28);
        layers.forEach((layer) => {
          const depth = parseFloat(layer.dataset.depth || '0.2');
          const tx = targetX * depth * 22;
          const ty = targetY * depth * 18 + scrollShift * depth;
          layer.style.transform = `translate3d(${tx.toFixed(1)}px, ${ty.toFixed(1)}px, 0)`;
        });
      };

      const scheduleParallax = () => {
        if (!rafPending) {
          rafPending = true;
          window.requestAnimationFrame(applyParallax);
        }
      };

      hero.addEventListener(
        'pointermove',
        (e) => {
          if (e.pointerType !== 'mouse') return;
          const rect = hero.getBoundingClientRect();
          targetX = ((e.clientX - rect.left) / rect.width - 0.5) * 2;
          targetY = ((e.clientY - rect.top) / rect.height - 0.5) * 2;
          scheduleParallax();
        },
        { passive: true }
      );

      window.addEventListener('scroll', scheduleParallax, { passive: true });
    }

    enterLinks.forEach((link) => {
      link.addEventListener('click', (e) => {
        if (
          e.defaultPrevented ||
          e.button !== 0 ||
          e.metaKey ||
          e.ctrlKey ||
          e.shiftKey ||
          e.altKey ||
          reducedMotionQuery.matches
        ) {
          return;
        }

        e.preventDefault();
        if (navTimer) return;

        if (doorStage) doorStage.classList.add('is-opening');
        if (portalOverlay) portalOverlay.classList.add('is-active');

        const destination = link.href;
        navTimer = window.setTimeout(() => {
          window.location.href = destination;
        }, 900);
      });
    });

    window.addEventListener('pageshow', () => {
      if (navTimer) {
        window.clearTimeout(navTimer);
        navTimer = null;
      }
      if (doorStage) doorStage.classList.remove('is-opening');
      if (portalOverlay) portalOverlay.classList.remove('is-active');
    });
  }

  /* 3. Interactive 33-Bead Dial Demo Counter */
  function initDemoCounter() {
    const TARGET = 33;
    let count = 0;

    const dialSvg = document.getElementById('demo-dial-svg');
    const countEl = document.getElementById('demo-count-bn');
    const tapBtn = document.getElementById('demo-tap-btn');
    const undoBtn = document.getElementById('demo-undo-btn');
    const resetBtn = document.getElementById('demo-reset-btn');
    const miniDoor = document.getElementById('mini-door-portal');
    const idleCaption = document.getElementById('demo-idle-caption');
    const completePanel = document.getElementById('demo-complete-panel');
    const particlesWrap = document.getElementById('gold-particles');

    if (!countEl || !tapBtn || !undoBtn || !resetBtn) return;

    // Build 33 dial beads inside #demo-dial-svg
    const dialBeads = [];
    if (dialSvg) {
      const ns = 'http://www.w3.org/2000/svg';
      const cx = 140;
      const cy = 140;
      const r = 123;
      for (let i = 0; i < TARGET; i++) {
        const angle = (i / TARGET) * Math.PI * 2 - Math.PI / 2;
        const bead = document.createElementNS(ns, 'circle');
        bead.setAttribute('class', 'dial-bead');
        bead.setAttribute('cx', (cx + Math.cos(angle) * r).toFixed(1));
        bead.setAttribute('cy', (cy + Math.sin(angle) * r).toFixed(1));
        bead.setAttribute('r', i % 11 === 0 ? '4.8' : '3.8');
        bead.setAttribute('fill', 'rgba(212, 168, 83, 0.22)');
        dialSvg.appendChild(bead);
        dialBeads.push(bead);
      }
    }

    function spawnGoldParticles() {
      if (!particlesWrap || reducedMotionQuery.matches) return;
      particlesWrap.innerHTML = '';
      const total = 18;
      for (let i = 0; i < total; i++) {
        const dot = document.createElement('span');
        dot.className = 'gold-particle';
        const angle = (i / total) * Math.PI * 2 + (Math.random() - 0.5) * 0.3;
        const dist = 60 + Math.random() * 85;
        dot.style.setProperty('--px', `${(Math.cos(angle) * dist).toFixed(0)}px`);
        dot.style.setProperty('--py', `${(Math.sin(angle) * dist - 14).toFixed(0)}px`);
        particlesWrap.appendChild(dot);
      }
      window.setTimeout(() => {
        if (particlesWrap) particlesWrap.innerHTML = '';
      }, 1250);
    }

    function render() {
      countEl.textContent = toBn(count);
      undoBtn.disabled = count === 0;
      resetBtn.disabled = count === 0;
      tapBtn.disabled = count >= TARGET;

      dialBeads.forEach((bead, idx) => {
        const active = idx < count;
        const isCurrent = idx === count - 1;
        if (active) {
          bead.setAttribute('fill', isCurrent ? '#E9C679' : '#2FBF8A');
          bead.setAttribute('r', isCurrent ? '6.2' : idx % 11 === 0 ? '5.0' : '4.2');
        } else {
          bead.setAttribute('fill', 'rgba(212, 168, 83, 0.22)');
          bead.setAttribute('r', idx % 11 === 0 ? '4.8' : '3.8');
        }
      });

      const reached = count >= TARGET;
      if (miniDoor) miniDoor.classList.toggle('is-open', reached);
      if (idleCaption) idleCaption.hidden = reached;
      if (completePanel) completePanel.hidden = !reached;
    }

    tapBtn.addEventListener('click', () => {
      if (count >= TARGET) return;
      count += 1;
      if (typeof navigator.vibrate === 'function') {
        navigator.vibrate(count === TARGET ? [22, 45, 32] : 12);
      }
      render();
      if (count === TARGET) {
        spawnGoldParticles();
      }
    });

    undoBtn.addEventListener('click', () => {
      if (count <= 0) return;
      count -= 1;
      if (typeof navigator.vibrate === 'function') {
        navigator.vibrate(8);
      }
      render();
    });

    resetBtn.addEventListener('click', () => {
      count = 0;
      render();
      tapBtn.focus();
    });

    render();
  }

  /* 4. Feature Gallery: Concave Cylindrical 3D Tunnel on desktop, snap-swipe on mobile */
  function initFeatureTunnel() {
    const tunnel = document.getElementById('feature-tunnel');
    const prevBtn = document.getElementById('tunnel-prev');
    const nextBtn = document.getElementById('tunnel-next');
    const counterEl = document.getElementById('tunnel-counter');
    const dotsWrap = document.getElementById('tunnel-dots');
    if (!tunnel) return;

    const cards = Array.from(tunnel.querySelectorAll('.feature-card'));
    const total = cards.length;
    let activeIndex = 0;

    // Build tunnel indicator dots
    const dots = [];
    if (dotsWrap) {
      for (let i = 0; i < total; i++) {
        const dot = document.createElement('span');
        dot.className = 'tunnel-dot';
        dotsWrap.appendChild(dot);
        dots.push(dot);
      }
    }

    function layoutTunnel() {
      const isDesktop = desktopTunnelQuery.matches;
      dots.forEach((dot, idx) => dot.classList.toggle('is-active', idx === activeIndex));

      if (counterEl) {
        counterEl.textContent = `${toBn(activeIndex + 1)} / ${toBn(total)}`;
      }

      if (!isDesktop) {
        tunnel.classList.remove('is-tunnel-ready');
        cards.forEach((card) => {
          card.classList.remove('is-active');
          card.style.transform = '';
          card.style.opacity = '';
          card.style.zIndex = '';
          card.style.pointerEvents = '';
        });
        return;
      }

      tunnel.classList.add('is-tunnel-ready');
      const half = Math.floor(total / 2);

      cards.forEach((card, i) => {
        let offset = (i - activeIndex + total) % total;
        if (offset > half) offset -= total;

        const abs = Math.abs(offset);
        const isActive = offset === 0;
        card.classList.toggle('is-active', isActive);

        if (reducedMotionQuery.matches) {
          card.style.transform = `translate3d(${offset * 340}px, 0, 0)`;
          card.style.opacity = abs > 1 ? '0' : isActive ? '1' : '0.68';
        } else {
          // True 3D cylindrical tunnel corridor curving inward toward the vanishing core
          const sign = offset === 0 ? 0 : offset > 0 ? 1 : -1;
          const xCurve = [0, 310, 415, 330, 210, 110];
          const zCurve = [30, -150, -340, -540, -720, -860];
          const yCurve = [0, -6, -16, -24, -28, -32];
          const rotCurve = [0, -38, -52, -62, -68, -72];
          const scaleCurve = [1, 0.88, 0.74, 0.60, 0.48, 0.38];

          const idx = Math.min(abs, 5);
          const tx = sign * xCurve[idx];
          const tz = zCurve[idx];
          const ty = yCurve[idx];
          const ry = sign * rotCurve[idx];
          const scale = scaleCurve[idx];

          card.style.transform = `translate3d(${tx}px, ${ty}px, ${tz}px) rotateY(${ry}deg) scale(${scale})`;
          card.style.opacity = abs > 3 ? '0' : String(Math.max(0.32, 1 - abs * 0.21));
        }

        card.style.zIndex = String(20 - abs);
        card.style.pointerEvents = abs > 3 ? 'none' : 'auto';
      });
    }

    function goTo(index) {
      activeIndex = (index + total) % total;
      layoutTunnel();
    }

    if (prevBtn) prevBtn.addEventListener('click', () => goTo(activeIndex - 1));
    if (nextBtn) nextBtn.addEventListener('click', () => goTo(activeIndex + 1));

    cards.forEach((card, i) => {
      card.addEventListener('click', () => {
        if (desktopTunnelQuery.matches && i !== activeIndex) {
          goTo(i);
        }
      });
      card.addEventListener('focus', () => {
        if (desktopTunnelQuery.matches && i !== activeIndex) {
          goTo(i);
        }
      });
      card.addEventListener('keydown', (e) => {
        if (!desktopTunnelQuery.matches) return;
        if (e.key === 'ArrowRight') {
          e.preventDefault();
          const next = (activeIndex + 1) % total;
          goTo(next);
          cards[next].focus();
        } else if (e.key === 'ArrowLeft') {
          e.preventDefault();
          const prev = (activeIndex - 1 + total) % total;
          goTo(prev);
          cards[prev].focus();
        }
      });
    });

    desktopTunnelQuery.addEventListener('change', layoutTunnel);
    reducedMotionQuery.addEventListener('change', layoutTunnel);
    layoutTunnel();
  }

  /* 5. Mobile sticky bottom bar shown after scrolling past the hero */
  function initMobileStickyBar() {
    const hero = document.getElementById('hero');
    const bar = document.getElementById('mobile-sticky-bar');
    if (!hero || !bar || !('IntersectionObserver' in window)) return;

    bar.hidden = false;
    const observer = new IntersectionObserver(
      (entries) => {
        const entry = entries[0];
        const passedHero = !entry.isIntersecting && entry.boundingClientRect.bottom < 80;
        bar.classList.toggle('is-visible', passedHero);
      },
      { threshold: 0 }
    );
    observer.observe(hero);
  }

  initOrbitingBeads();
  initHeroExperience();
  initDemoCounter();
  initFeatureTunnel();
  initMobileStickyBar();
})();
