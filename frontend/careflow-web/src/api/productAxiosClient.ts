import axios from "axios";

const baseURL = import.meta.env.VITE_PRODUCT_API_BASE_URL || "http://localhost:8082";

export const productAxiosClient = axios.create({
  baseURL,
  headers: { "Content-Type": "application/json" },
});