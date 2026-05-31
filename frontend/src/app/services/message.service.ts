import { Injectable, signal } from '@angular/core';

export type MessageType = 'info' | 'success' | 'error';

export interface Message {
  id: number;
  text: string;
  type: MessageType;
}

@Injectable({ providedIn: 'root' })
export class MessageService {
  private readonly _infoMessages = signal<Message | null>(null);
  readonly infoMessages = this._infoMessages.asReadonly();

  private timer: ReturnType<typeof setTimeout> | null = null;
  private nextId = 1;

  show(text: string, type: MessageType = 'info', durationMs = 5000): void {
    if (this.timer) clearTimeout(this.timer);
    this._infoMessages.set({ id: this.nextId++, text, type });
    this.timer = setTimeout(() => this.dismiss(), durationMs);
  }

  info(text: string, durationMs = 5000): void { this.show(text, 'info', durationMs); }
  success(text: string, durationMs = 5000): void { this.show(text, 'success', durationMs); }
  error(text: string, durationMs = 5000): void { this.show(text, 'error', durationMs); }

  dismiss(): void {
    if (this.timer) { clearTimeout(this.timer); this.timer = null; }
    this._infoMessages.set(null);
  }
}