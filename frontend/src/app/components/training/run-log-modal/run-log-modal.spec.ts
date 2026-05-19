import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RunLogModal } from './run-log-modal';

describe('RunLogModal', () => {
  let component: RunLogModal;
  let fixture: ComponentFixture<RunLogModal>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RunLogModal]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RunLogModal);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
