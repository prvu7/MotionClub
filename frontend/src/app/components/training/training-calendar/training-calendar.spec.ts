import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TrainingCalendar } from './training-calendar';

describe('TrainingCalendar', () => {
  let component: TrainingCalendar;
  let fixture: ComponentFixture<TrainingCalendar>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TrainingCalendar]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TrainingCalendar);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
