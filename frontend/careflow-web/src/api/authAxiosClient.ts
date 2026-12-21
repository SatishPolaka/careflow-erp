import axios from "axios";

const baseURL = import.meta.env.VITE_AUTH_API_BASE_URL || "http://localhost:8089";

export const authAxiosClient = axios.create({
  baseURL,
  headers: { "Content-Type": "application/json" },
});