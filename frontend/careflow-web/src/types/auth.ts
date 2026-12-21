export interface AuthUser {
  id: number;
  username: string;
  fullName: string;
  email: string | null;
  status: string;
  mustChangePassword: boolean;
  roles: string[];
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  expiresInSeconds: number;
  user: AuthUser;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface CreateUserRequest {
  username: string;
  fullName: string;
  email?: string;
  password: string;
  roles: string[];
  mustChangePassword?: boolean;
}