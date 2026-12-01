export type RoleName = 'ROLE_CUSTOMER' | 'ROLE_SUPPORT_STAFF' | 'ROLE_ADMIN';

export interface User {
  id: string;
  email: string;
  fullName: string;
  phone?: string;
  role: RoleName;
  isActive: boolean;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  id: string;
  email: string;
  fullName: string;
  role: RoleName;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}
