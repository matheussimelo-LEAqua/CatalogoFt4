import { AfterViewInit, Component, DestroyRef, ElementRef, Input, NgZone, ViewChild, inject } from '@angular/core';

@Component({
  selector: 'ft4-kinetic-marquee',
  standalone: true,
  template: `
    <div class="marquee-shell" aria-hidden="true">
      <div #track class="marquee-track">
        @for (item of items; track $index) {
          <span class="marquee-item">
            <span class="marquee-text">{{ texto }}</span>
            <span class="marquee-dot">•</span>
          </span>
        }
      </div>
    </div>
  `,
  styles: [
    `
      .marquee-shell {
        width: 100%;
        overflow: hidden;
        border-top: 1px solid var(--border-hairline);
        border-bottom: 1px solid var(--border-hairline);
        background-color: var(--bg-canvas);
        padding: 18px 0;
        user-select: none;
      }

      .marquee-track {
        display: flex;
        align-items: center;
        width: max-content;
        will-change: transform;
      }

      .marquee-item {
        display: inline-flex;
        align-items: center;
        gap: 28px;
        padding-right: 28px;
        white-space: nowrap;
      }

      .marquee-text {
        font-family: var(--font-display);
        font-size: clamp(2.1rem, 4.8vw, 4.2rem);
        letter-spacing: -0.015em;
        line-height: 1;
        text-transform: uppercase;
        color: var(--ink-primary);
      }

      .marquee-dot {
        font-family: var(--font-display);
        font-size: clamp(1.8rem, 4vw, 3.4rem);
        color: var(--brand-orange);
        line-height: 1;
      }
    `,
  ],
})
export class KineticMarqueeComponent implements AfterViewInit {
  private readonly ngZone = inject(NgZone);
  private readonly destroyRef = inject(DestroyRef);

  @Input() texto = 'PEÇAS DE ALTA PERFORMANCE • REPRESENTAÇÃO COMERCIAL • CATÁLOGO FT4';

  @ViewChild('track', { static: true }) trackRef!: ElementRef<HTMLDivElement>;

  readonly items = [0, 1, 2, 3, 4, 5];

  ngAfterViewInit(): void {
    const prefersReducedMotion =
      typeof window !== 'undefined' &&
      window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    if (prefersReducedMotion) {
      return;
    }

    const track = this.trackRef.nativeElement;
    let offset = 0;
    let direction = -1;
    let scrollVelocity = 0;
    let lastScrollY = window.scrollY;
    let lastTime = performance.now();
    let rafId: number | null = null;

    const onScroll = (): void => {
      const currentY = window.scrollY;
      const delta = currentY - lastScrollY;
      lastScrollY = currentY;
      if (Math.abs(delta) > 0.5) {
        direction = delta > 0 ? -1 : 1;
        scrollVelocity = Math.min(340, scrollVelocity + Math.abs(delta) * 4.5);
      }
    };

    const tick = (now: number): void => {
      const dt = Math.min(0.05, (now - lastTime) / 1000);
      lastTime = now;

      const halfWidth = track.scrollWidth / 2 || 1000;
      const baseSpeed = 48;
      const speed = baseSpeed + scrollVelocity;
      offset += direction * speed * dt;

      if (offset <= -halfWidth) {
        offset += halfWidth;
      } else if (offset >= 0) {
        offset -= halfWidth;
      }

      scrollVelocity *= 0.92;
      if (scrollVelocity < 0.5) {
        scrollVelocity = 0;
      }

      track.style.transform = `translate3d(${offset.toFixed(2)}px, 0, 0)`;
      rafId = window.requestAnimationFrame(tick);
    };

    this.ngZone.runOutsideAngular(() => {
      window.addEventListener('scroll', onScroll, { passive: true });
      rafId = window.requestAnimationFrame(tick);

      this.destroyRef.onDestroy(() => {
        window.removeEventListener('scroll', onScroll);
        if (rafId !== null) {
          window.cancelAnimationFrame(rafId);
        }
      });
    });
  }
}
