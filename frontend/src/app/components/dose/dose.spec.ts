import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Dose } from './dose';

describe('Dose', () => {
  let component: Dose;
  let fixture: ComponentFixture<Dose>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Dose]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Dose);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
