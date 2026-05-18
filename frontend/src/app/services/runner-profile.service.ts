import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export type Gender = 'MALE' | 'FEMALE' | 'PREFER_NOT_TO_SAY';
export type ExperienceLevel = 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED' | 'ELITE';

export interface RunnerProfileRequest {
  gender: Gender | null;
  dateOfBirth: string | null;
  heightCm: number | null;
  weightKg: number | null;
  experienceLevel: ExperienceLevel | null;
  goals: string | null;
}

export interface RunnerProfileResponse {
  id: number;
  gender: Gender | null;
  dateOfBirth: string | null;
  heightCm: number | null;
  weightKg: number | null;
  experienceLevel: ExperienceLevel | null;
  goals: string | null;
}

@Injectable({
    providedIn: 'root',
})
export class RunnerProfileService {
    private readonly http = inject(HttpClient);
    private readonly API_URL = `${environment.apiUrl}/profile`;

    getMe(): Observable<RunnerProfileResponse> {
    return this.http.get<RunnerProfileResponse>(`${this.API_URL}/me`);
  }

  create(request: RunnerProfileRequest): Observable<RunnerProfileResponse> {
    return this.http.post<RunnerProfileResponse>(`${this.API_URL}/me`, request);
  }

  update(request: RunnerProfileRequest): Observable<RunnerProfileResponse> {
    return this.http.put<RunnerProfileResponse>(`${this.API_URL}/me`, request);
  }
}
