import { Injectable, signal } from '@angular/core';

export type ToastType = 'success' | 'error' | 'info';

export interface ToastMessage {
  id: number;
  type: ToastType;
  title: string;
  description?: string;
}

@Injectable({
  providedIn: 'root',
})
export class ToastService {
  private nextId = 1;
  private readonly toastsSignal = signal<ToastMessage[]>([]);

  readonly toasts = this.toastsSignal.asReadonly();

  success(title: string, description?: string, durationMs = 3400): void {
    this.show('success', title, description, durationMs);
  }

  error(title: string, description?: string, durationMs = 4800): void {
    this.show('error', title, description, durationMs);
  }

  info(title: string, description?: string, durationMs = 3200): void {
    this.show('info', title, description, durationMs);
  }

  dismiss(id: number): void {
    this.toastsSignal.update((list) => list.filter((toast) => toast.id !== id));
  }

  private show(type: ToastType, title: string, description?: string, durationMs = 3400): void {
    const id = this.nextId++;
    this.toastsSignal.update((list) => [...list.slice(-3), { id, type, title, description }]);

    setTimeout(() => {
      this.dismiss(id);
    }, durationMs);
  }
}
