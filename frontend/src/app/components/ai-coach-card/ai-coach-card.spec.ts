import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

import { AiCoachCard } from './ai-coach-card';

describe('AiCoachCard', () => {
  let component: AiCoachCard;
  let fixture: ComponentFixture<AiCoachCard>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AiCoachCard],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    })
    .compileComponents();

    fixture = TestBed.createComponent(AiCoachCard);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
