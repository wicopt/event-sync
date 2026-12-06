import { api } from "../base";

export const loginRequest = async ({ identifier, password, rememberMe }) => {
  const { data } = await api.post("/auth/login", {
    login: identifier, 
    password,
    rememberMe,
  });
  return data; // { accessToken, user }
};

export const registerRequest = async ({ firstName, lastName, username, email, password }) => {
  const { data } = await api.post("/auth/register", {
    firstName,
    lastName,
    username,
    email,
    password,
  });
  return data; // { accessToken, user }
};

export const logoutRequest = () => api.post("/auth/logout");

export const fetchMe = async () => {
  const { data } = await api.get("/users/me");
  return data;
};