export type UserRole = 'admin' | 'entrenador' | 'socio';

export interface UserSummary {
  id: number;
  nombre: string;
  email: string;
  rol: UserRole;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  success: boolean;
  token: string;
  tokenType: string;
  user: UserSummary;
}

export interface AuthMeResponse {
  success: boolean;
  authenticated: boolean;
  user: UserSummary;
}

export interface ApiErrorResponse {
  success: boolean;
  message: string;
  errors?: Record<string, string>;
  timestamp?: string;
}
