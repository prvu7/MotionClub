import { ComponentFixture, TestBed } from '@angular/core/testing';

import { StravaConnectionCard } from './strava-connection-card';

describe('StravaConnectionCard', () => {
  let component: StravaConnectionCard;
  let fixture: ComponentFixture<StravaConnectionCard>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StravaConnectionCard]
    })
    .compileComponents();

    fixture = TestBed.createComponent(StravaConnectionCard);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
