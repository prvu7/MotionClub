import { ComponentFixture, TestBed } from '@angular/core/testing';

import { StravaSyncModal } from './strava-sync-modal';

describe('StravaSyncModal', () => {
  let component: StravaSyncModal;
  let fixture: ComponentFixture<StravaSyncModal>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StravaSyncModal]
    })
    .compileComponents();

    fixture = TestBed.createComponent(StravaSyncModal);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
