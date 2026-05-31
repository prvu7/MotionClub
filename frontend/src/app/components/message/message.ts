import { Component, computed, inject } from '@angular/core';
import { MessageService } from '../../services/message.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-message',
  standalone: true,
  imports: [CommonModule],
  template: `
    @if (messageService.infoMessages(); as m) {
      <div class="fixed top-5 left-1/2 -translate-x-1/2 z-[100] pointer-events-none flex justify-center w-full max-w-md px-4">
        <div class="pointer-events-auto rounded-mc px-4 py-3 shadow-lg flex items-start gap-3 w-full"
             [class]="containerClass()">
          <i class="text-[16px] mt-0.5" [class]="iconClass()"></i>
          <div class="text-[13px] text-mc-text flex-1 leading-snug">{{ m.text }}</div>
          <button type="button" (click)="messageService.dismiss()" aria-label="Dismiss"
                  class="text-mc-text-dim hover:text-mc-text transition-colors">
            <i class="ti ti-x text-[14px]"></i>
          </button>
        </div>
      </div>
    }
  `, 
})
export class Message {
  protected readonly messageService = inject(MessageService);

  protected readonly containerClass = computed(() => {
    const v = this.messageService.infoMessages()?.type;
    if (v === 'success') return 'bg-mc-surface border border-emerald-500/40';
    if (v === 'error')   return 'bg-mc-surface border border-red-500/40';
    return 'bg-mc-surface border border-mc-accent/40';
  });

  protected readonly iconClass = computed(() => {
    const v = this.messageService.infoMessages()?.type;
    if (v === 'success') return 'ti ti-circle-check text-emerald-400';
    if (v === 'error')   return 'ti ti-alert-circle text-red-400';
    return 'ti ti-info-circle text-mc-accent';
  });
}
