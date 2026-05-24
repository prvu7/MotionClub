import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LandingClosingCta } from './landing-closing-cta';

describe('LandingClosingCta', () => {
  let component: LandingClosingCta;
  let fixture: ComponentFixture<LandingClosingCta>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LandingClosingCta]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LandingClosingCta);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
