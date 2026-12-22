import axios from "axios";

// const API = axios.create({
//   baseURL: "http://localhost:8080/api/v1"
// });

const API = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
});

export const createPayment = async (paymentData) => {
  const response = await API.post("/payment", paymentData);
  return response.data;
};
