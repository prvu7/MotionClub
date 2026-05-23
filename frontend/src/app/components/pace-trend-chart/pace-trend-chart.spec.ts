import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PaceTrendChart } from './pace-trend-chart';

describe('PaceTrendChart', () => {
  let component: PaceTrendChart;
  let fixture: ComponentFixture<PaceTrendChart>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PaceTrendChart]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PaceTrendChart);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
