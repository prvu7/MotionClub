import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LandingHowItWorks } from './landing-how-it-works';

describe('LandingHowItWorks', () => {
  let component: LandingHowItWorks;
  let fixture: ComponentFixture<LandingHowItWorks>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LandingHowItWorks]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LandingHowItWorks);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
