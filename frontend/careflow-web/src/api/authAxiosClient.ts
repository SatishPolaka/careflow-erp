import axios from "axios";
import { useAuthStore } from "../store/authStore";

const baseURL = import.meta.env.VITE_AUTH_API_BASE_URL || "";

export const authAxiosClient = axios.create({
  baseURL,
  headers: { "Content-Type": "application/json" },
});

authAxiosClient.interceptors.request.use((config) => {
  const token = useAuthStore.getState().token;
  if (token) {
    config.headers = config.headers || {};
    config.headers.Authorization = "Bearer " + token;
  }
  return config;
});