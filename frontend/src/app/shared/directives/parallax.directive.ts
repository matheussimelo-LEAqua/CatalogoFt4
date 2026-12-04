import { AfterViewInit, DestroyRef, Directive, ElementRef, Input, NgZone, inject } from '@angular/core';

@Directive({
  selector: '[appParallax]',
  standalone: true,
})
export class ParallaxDirective implements AfterViewInit {
  private readonly elementRef = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly ngZone = inject(NgZone);
  private readonly destroyRef = inject(DestroyRef);

  /** Intensidade do deslocamento vertical em pixels (ex.: 22 = +/- 22px) */
  @Input('appParallax') intensity = 22;

  ngAfterViewInit(): void {
    const prefersReducedMotion =
      typeof window !== 'undefined' &&
      window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    if (prefersReducedMotion) {
      return;
    }

    const el = this.elementRef.nativeElement;
    el.style.willChange = 'transform';

    let rafId: number | null = null;

    const update = (): void => {
      rafId = null;
      const rect = el.getBoundingClientRect();
      const viewportHeight = window.innerHeight || 1;
      const centerProgress = (rect.top + rect.height / 2 - viewportHeight / 2) / viewportHeight;
      const clamped = Math.max(-1, Math.min(1, centerProgress));
      const offset = clamped * this.intensity;
      el.style.transform = `translate3d(0, ${offset.toFixed(2)}px, 0) scale(1.06)`;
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
