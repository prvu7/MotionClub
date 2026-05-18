import { Injectable, inject } from "@angular/core";
import { HttpClient } from '@angular/common/http';
import { environment } from "../../environments/environment.development";
import { Observable } from "rxjs";
import { User } from "../models/auth.model";

export interface UserUpdateRequest {
    firstName: string;
    lastName: string;
}

@Injectable({
    providedIn: 'root',
})
export class UserService {
    private readonly http = inject(HttpClient);
    private readonly API_URL = `${environment.apiUrl}/users`;

    getMe(): Observable<User> {
        return this.http.get<User>(`${this.API_URL}/me`);
    }

    updateMe(request: UserUpdateRequest): Observable<User> {
        return this.http.put<User>(`${this.API_URL}/me`, request);
    }

    deleteMe(): Observable<void> {
        return this.http.delete<void>(`${this.API_URL}/me`);
    }
}