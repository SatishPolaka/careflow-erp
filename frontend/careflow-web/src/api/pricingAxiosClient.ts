import axios from "axios";

const baseURL = import.meta.env.VITE_PRICING_API_BASE_URL || "http://localhost:8087";

export const pricingAxiosClient = axios.create({
  baseURL,
  headers: { "Content-Type": "application/json" },
});