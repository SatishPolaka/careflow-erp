import { authAxiosClient } from "./authAxiosClient";
import type { ApiResponse, LoginResponse, AuthUser, CreateUserRequest, PageResponse } from "../types/auth";

export const authApi = {
  login: async (username: string, password: string) => {
    const { data } = await authAxiosClient.post<ApiResponse<LoginResponse>>(
      "/api/v1/auth/login", { username, password }
    );
    return data.data;
  },
  me: async () => {
    const { data } = await authAxiosClient.get<ApiResponse<AuthUser>>("/api/v1/auth/me");
    return data.data;
  },
  changePassword: async (currentPassword: string, newPassword: string) => {
    const { data } = await authAxiosClient.post<ApiResponse<void>>(
      "/api/v1/auth/change-password", { currentPassword, newPassword }
    );
    return data;
  },
  // Admin
  listUsers: async (params: { search?: string; status?: string; role?: string; page?: number; size?: number; sort?: string }) => {
    const { data } = await authAxiosClient.get<ApiResponse<PageResponse<AuthUser>>>(
      "/api/v1/auth/admin/users", { params }
    );
    return data.data;
  },
  createUser: async (payload: CreateUserRequest) => {
    const { data } = await authAxiosClient.post<ApiResponse<AuthUser>>("/api/v1/auth/admin/users", payload);
    return data.data;
  },
  changeUserStatus: async (id: number, status: string) => {
    const { data } = await authAxiosClient.patch<ApiResponse<AuthUser>>(
      `/api/v1/auth/admin/users/${id}/status`, { status }
    );
    return data.data;
  },
  updateUserRoles: async (id: number, roles: string[]) => {
    const { data } = await authAxiosClient.patch<ApiResponse<AuthUser>>(
      `/api/v1/auth/admin/users/${id}/roles`, { roles }
    );
    return data.data;
  },
  resetPassword: async (id: number, newPassword: string, mustChangePassword = true) => {
    const { data } = await authAxiosClient.patch<ApiResponse<void>>(
      `/api/v1/auth/admin/users/${id}/reset-password`, { newPassword, mustChangePassword }
    );
    return data;
  },
};