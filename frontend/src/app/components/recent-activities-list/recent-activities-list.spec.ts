import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RecentActivitiesList } from './recent-activities-list';

describe('RecentActivitiesList', () => {
  let component: RecentActivitiesList;
  let fixture: ComponentFixture<RecentActivitiesList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RecentActivitiesList]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RecentActivitiesList);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
