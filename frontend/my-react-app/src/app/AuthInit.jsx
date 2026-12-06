import { useEffect } from "react";
import { refreshSession, fetchMe } from "@/shared/api";
import { useSessionStore } from "@/entities/session";

export const AuthInit = ({ children }) => {
  const isReady = useSessionStore((s) => s.isReady);
  const setSession = useSessionStore((s) => s.setSession);
  const logout = useSessionStore((s) => s.logout);

  useEffect(() => {
    (async () => {
      try {
        const accessToken = await refreshSession(); // refresh из localStorage
        const user = await fetchMe();
        setSession({ accessToken, user });
      } catch (e) {
        console.error("AuthInit failed:", e.config?.url, e.response?.status, e.message);
        const status = e.response?.status;
        const tokenInvalid =
          e.message === "No refresh token" || [400, 401, 403].includes(status);

        if (tokenInvalid) {
          logout(); // токена нет или сервер его отверг
        } else {
          // сеть или бэкенд недоступны: токен не трогаем
          useSessionStore.setState({ isReady: true });
        }
      }
    })();
  }, [setSession, logout]);

  if (!isReady) return <div>Загрузка...</div>;
  return children;
};