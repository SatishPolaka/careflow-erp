import axios from "axios";

const baseURL = import.meta.env.VITE_PURCHASING_API_BASE_URL || "http://localhost:8085";

export const purchasingAxiosClient = axios.create({
  baseURL,
  headers: { "Content-Type": "application/json" },
});