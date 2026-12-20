import axios from "axios";

const baseURL = import.meta.env.VITE_BILLING_API_BASE_URL || "http://localhost:8086";

export const billingAxiosClient = axios.create({
  baseURL,
  headers: { "Content-Type": "application/json" },
});