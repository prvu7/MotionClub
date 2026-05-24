import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LandingStravaStrip } from './landing-strava-strip';

describe('LandingStravaStrip', () => {
  let component: LandingStravaStrip;
  let fixture: ComponentFixture<LandingStravaStrip>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LandingStravaStrip]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LandingStravaStrip);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
