import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RunDetailModal } from './run-detail-modal';

describe('RunDetailModal', () => {
  let component: RunDetailModal;
  let fixture: ComponentFixture<RunDetailModal>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RunDetailModal]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RunDetailModal);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
