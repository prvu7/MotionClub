import { Component, Input, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { decodePolyline, LatLng } from '../../utils/polyline';

@Component({
  selector: 'app-route-preview',
  imports: [CommonModule],
  template: `
    @if (svgPath(); as path) {
      <svg [attr.viewBox]="'0 0 ' + width + ' ' + height"
           [attr.width]="width"
           [attr.height]="height"
           class="block">
        <path [attr.d]="path"
              fill="none"
              stroke="currentColor"
              stroke-width="2.5"
              stroke-linecap="round"
              stroke-linejoin="round" />
        @if (startPoint(); as sp) {
          <circle [attr.cx]="sp.x" [attr.cy]="sp.y"
                  r="3.5" fill="currentColor" />
        }
        @if (endPoint(); as ep) {
          <circle [attr.cx]="ep.x" [attr.cy]="ep.y"
                  r="3.5" fill="#0F1115" stroke="currentColor" stroke-width="2" />
        }
      </svg>
    } @else {
      <div class="flex items-center justify-center text-mc-text-faint text-xs"
           [style.width.px]="width" [style.height.px]="height">
        <span><i class="ti ti-map-off mr-1"></i> No route data</span>
      </div>
    }
  `,
})
export class RoutePreview {
  @Input({ required: true }) set polyline(encoded: string | null) {
    this._polyline.set(encoded);
  }
  private readonly _polyline = signal<string | null>(null);

  @Input() width = 280;
  @Input() height = 140;
  @Input() padding = 8;

  private readonly points = computed<LatLng[]>(() => {
    const encoded = this._polyline();
    if (!encoded) return [];
    return decodePolyline(encoded);
  });

  protected readonly projected = computed<{ x: number; y: number }[]>(() => {
    const pts = this.points();
    if (pts.length === 0) return [];

    const meanLat = pts.reduce((s, p) => s + p.lat, 0) / pts.length;
    const cosMean = Math.cos(meanLat * Math.PI / 180);

    const xs = pts.map(p => p.lng * cosMean);
    const ys = pts.map(p => -p.lat);

    const minX = Math.min(...xs);
    const maxX = Math.max(...xs);
    const minY = Math.min(...ys);
    const maxY = Math.max(...ys);

    const rangeX = maxX - minX;
    const rangeY = maxY - minY;

    const usableW = this.width - this.padding * 2;
    const usableH = this.height - this.padding * 2;
    const scale = rangeX === 0 && rangeY === 0
      ? 1
      : Math.min(
          rangeX === 0 ? Infinity : usableW / rangeX,
          rangeY === 0 ? Infinity : usableH / rangeY,
        );

    const drawnW = rangeX * scale;
    const drawnH = rangeY * scale;
    const offsetX = this.padding + (usableW - drawnW) / 2;
    const offsetY = this.padding + (usableH - drawnH) / 2;

    return xs.map((x, i) => ({
      x: offsetX + (x - minX) * scale,
      y: offsetY + (ys[i] - minY) * scale,
    }));
  });

  protected readonly svgPath = computed<string | null>(() => {
    const pts = this.projected();
    if (pts.length === 0) return null;
    if (pts.length === 1) {
      return `M ${pts[0].x} ${pts[0].y} l 0.01 0`;
    }
    let d = `M ${pts[0].x.toFixed(2)} ${pts[0].y.toFixed(2)}`;
    for (let i = 1; i < pts.length; i++) {
      d += ` L ${pts[i].x.toFixed(2)} ${pts[i].y.toFixed(2)}`;
    }
    return d;
  });

  protected readonly startPoint = computed(() => this.projected()[0] ?? null);
  protected readonly endPoint = computed(() => {
    const pts = this.projected();
    return pts.length > 1 ? pts[pts.length - 1] : null;
  });
}