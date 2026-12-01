import { RoleName } from './auth';

export interface UserProfile {
  id: string;
  email: string;
  fullName: string;
  phone?: string;
  role: RoleName;
  isActive: boolean;
  createdAt: string;
}

export interface CreateStaffInput {
  email: string;
  password: string;
  fullName: string;
  phone?: string;
}
