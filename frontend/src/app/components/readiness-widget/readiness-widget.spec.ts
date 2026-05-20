import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ReadinessWidget } from './readiness-widget';

describe('ReadinessWidget', () => {
  let component: ReadinessWidget;
  let fixture: ComponentFixture<ReadinessWidget>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ReadinessWidget]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ReadinessWidget);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
