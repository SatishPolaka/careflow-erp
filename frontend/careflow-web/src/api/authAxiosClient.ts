import axios from "axios";

const baseURL = import.meta.env.VITE_AUTH_API_BASE_URL || "";

export const authAxiosClient = axios.create({
  baseURL,
  headers: { "Content-Type": "application/json" },
});