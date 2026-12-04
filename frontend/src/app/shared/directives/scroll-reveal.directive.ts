import { AfterViewInit, DestroyRef, Directive, ElementRef, Input, NgZone, inject } from '@angular/core';

@Directive({
  selector: '[appScrollReveal]',
  standalone: true,
})
export class ScrollRevealDirective implements AfterViewInit {
  private readonly elementRef = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly ngZone = inject(NgZone);
  private readonly destroyRef = inject(DestroyRef);

  @Input() revealDelay = 0;
  @Input() revealThreshold = 0.12;

  ngAfterViewInit(): void {
    const el = this.elementRef.nativeElement;

    if (this.revealDelay > 0) {
      el.style.transitionDelay = `${this.revealDelay}ms`;
    }

    const prefersReducedMotion =
      typeof window !== 'undefined' &&
      window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    if (prefersReducedMotion || typeof IntersectionObserver === 'undefined') {
      el.classList.add('is-revealed');
      return;
    }

    this.ngZone.runOutsideAngular(() => {
      const observer = new IntersectionObserver(
        (entries) => {
          for (const entry of entries) {
            if (entry.isIntersecting) {
              el.classList.add('is-revealed');
              observer.unobserve(el);
            }
          }
        },
        {
          threshold: this.revealThreshold,
          rootMargin: '0px 0px -32px 0px',
        }
      );

      observer.observe(el);

      this.destroyRef.onDestroy(() => {
        observer.disconnect();
      });
    });
  }
}
