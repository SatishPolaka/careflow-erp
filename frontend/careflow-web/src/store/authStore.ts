import { create } from "zustand";
import type { AuthUser } from "../types/auth";

interface AuthState {
  token: string | null;
  user: AuthUser | null;
  login: (token: string, user: AuthUser) => void;
  logout: () => void;
  updateUser: (user: AuthUser) => void;
}

export const useAuthStore = create<AuthState>((set) => ({
  token: null,
  user: null,
  login: (token, user) => set({ token, user }),
  logout: () => set({ token: null, user: null }),
  updateUser: (user) => set({ user }),
}));

// Session persistence
const saved = sessionStorage.getItem("careflow_auth");
if (saved) {
  try {
    const parsed = JSON.parse(saved);
    useAuthStore.setState({ token: parsed.token, user: parsed.user });
  } catch { /* ignore */ }
}

useAuthStore.subscribe((state) => {
  if (state.token && state.user) {
    sessionStorage.setItem("careflow_auth", JSON.stringify({ token: state.token, user: state.user }));
  } else {
    sessionStorage.removeItem("careflow_auth");
  }
});