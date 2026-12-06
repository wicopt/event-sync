import axios from "axios";

const baseURL = import.meta.env.VITE_API_URL;

const REFRESH_KEY = "refreshToken";

let accessToken = null; // живёт только в памяти
let onLogout = () => {};

export const setAccessToken = (token) => {
  accessToken = token;
};

export const getRefreshToken = () => localStorage.getItem(REFRESH_KEY);
export const setRefreshToken = (token) => {
  if (token) localStorage.setItem(REFRESH_KEY, token);
  else localStorage.removeItem(REFRESH_KEY);
};

export const setLogoutHandler = (fn) => {
  onLogout = fn;
};

//refresh идёт в теле
export const api = axios.create({ baseURL });
// отдельный клиент для refresh, чтобы не уйти в бесконечный цикл
const refreshClient = axios.create({ baseURL });

// Если несколько запросов упали одновременно, обновляем токен только один раз
let refreshPromise = null;
export const refreshSession = () => {
  if (!refreshPromise) {
    const refreshToken = getRefreshToken();
    // токена нет: не шлём запрос, пользователь просто гость
    if (!refreshToken) return Promise.reject(new Error("No refresh token"));

    refreshPromise = refreshClient
      .post("/auth/refresh", { refreshToken })
      .then(({ data }) => {
        accessToken = data.accessToken;
        // если бэкенд выдаёт новый refresh, сохраняем его
        if (data.refreshToken) setRefreshToken(data.refreshToken);
        return data.accessToken;
      })
      .finally(() => {
        refreshPromise = null;
      });
  }
  return refreshPromise;
};

// Подставляем access в каждый запрос
api.interceptors.request.use((config) => {
  if (accessToken) config.headers.Authorization = `Bearer ${accessToken}`;
  return config;
});

// Если пришёл 401, пробуем обновить токен и повторить запрос
api.interceptors.response.use(
  (res) => res,
  async (error) => {
    const original = error.config;
    const isAuthRoute = ["/auth/login", "/auth/register", "/auth/refresh"].some(
      (p) => original?.url?.includes(p),
    );

    if (error.response?.status === 401 && !original._retry && !isAuthRoute) {
      original._retry = true;
      try {
        const token = await refreshSession();
        original.headers.Authorization = `Bearer ${token}`;
        return api(original); // повторяем исходный запрос
      } catch {
        onLogout(); // refresh не помог, разлогиниваем
      }
    }
    return Promise.reject(error);
  },
);