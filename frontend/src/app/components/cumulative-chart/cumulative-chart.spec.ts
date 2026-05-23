import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CumulativeChart } from './cumulative-chart';

describe('CumulativeChart', () => {
  let component: CumulativeChart;
  let fixture: ComponentFixture<CumulativeChart>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CumulativeChart]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CumulativeChart);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
