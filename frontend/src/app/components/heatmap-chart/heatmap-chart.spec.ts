import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HeatmapChart } from './heatmap-chart';

describe('HeatmapChart', () => {
  let component: HeatmapChart;
  let fixture: ComponentFixture<HeatmapChart>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HeatmapChart]
    })
    .compileComponents();

    fixture = TestBed.createComponent(HeatmapChart);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
