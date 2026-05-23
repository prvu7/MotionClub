import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RunTypeChart } from './run-type-chart';

describe('RunTypeChart', () => {
  let component: RunTypeChart;
  let fixture: ComponentFixture<RunTypeChart>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RunTypeChart]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RunTypeChart);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
