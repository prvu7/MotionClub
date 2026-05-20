import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PlanRunModal } from './plan-run-modal';

describe('PlanRunModal', () => {
  let component: PlanRunModal;
  let fixture: ComponentFixture<PlanRunModal>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PlanRunModal]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PlanRunModal);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
