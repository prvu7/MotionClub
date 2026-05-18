export type UserRole = 'ROLE_USER' | 'ROLE_ADMIN';
export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role?: UserRole;
  emailVerified?: boolean;
  createdAt?: string;
}
export interface LoginRequest {
  email: string;
  password: string;
}
export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
}
export interface GoogleAuthRequest {
  idToken: string;
}
export interface JwtResponse {
  token: string;
  type: string;
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
}