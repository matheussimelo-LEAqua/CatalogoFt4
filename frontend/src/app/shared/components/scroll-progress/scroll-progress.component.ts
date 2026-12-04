import { AfterViewInit, Component, DestroyRef, ElementRef, NgZone, ViewChild, inject } from '@angular/core';

@Component({
  selector: 'ft4-scroll-progress',
  standalone: true,
  template: `
    <div class="scroll-progress-track" aria-hidden="true">
      <div #bar class="scroll-progress-bar"></div>
    </div>
  `,
  styles: [
    `
      .scroll-progress-track {
        position: fixed;
        top: 0;
        left: 0;
        right: 0;
        height: 3px;
        z-index: 120;
        pointer-events: none;
        background: transparent;
      }

      .scroll-progress-bar {
        height: 100%;
        width: 100%;
        background-color: var(--brand-orange);
        transform-origin: left center;
        transform: scaleX(0);
        will-change: transform;
      }
    `,
  ],
})
export class ScrollProgressComponent implements AfterViewInit {
  private readonly ngZone = inject(NgZone);
  private readonly destroyRef = inject(DestroyRef);

  @ViewChild('bar', { static: true }) barRef!: ElementRef<HTMLDivElement>;

  ngAfterViewInit(): void {
    const bar = this.barRef.nativeElement;
    let rafId: number | null = null;

    const update = (): void => {
      rafId = null;
      const doc = document.documentElement;
      const scrollable = doc.scrollHeight - window.innerHeight;
      const ratio = scrollable > 0 ? Math.min(1, Math.max(0, window.scrollY / scrollable)) : 0;
      bar.style.transform = `scaleX(${ratio.toFixed(4)})`;
    };

    const onScroll = (): void => {
      if (rafId !== null) {
        return;
      }
      rafId = window.requestAnimationFrame(update);
    };

    this.ngZone.runOutsideAngular(() => {
      update();
      window.addEventListener('scroll', onScroll, { passive: true });
      window.addEventListener('resize', onScroll, { passive: true });

      this.destroyRef.onDestroy(() => {
        window.removeEventListener('scroll', onScroll);
        window.removeEventListener('resize', onScroll);
        if (rafId !== null) {
          window.cancelAnimationFrame(rafId);
        }
      });
    });
  }
}
