import axios from "axios";

const baseURL = import.meta.env.VITE_INVENTORY_API_BASE_URL || "http://localhost:8084";

export const inventoryAxiosClient = axios.create({
  baseURL,
  headers: { "Content-Type": "application/json" },
});