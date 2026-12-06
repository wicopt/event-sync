import { create } from "zustand";
import { setAccessToken, setRefreshToken } from "@/shared/api";

export const useSessionStore = create((set) => ({
  user: null,
  isAuth: false,
  isReady: false,
  setSession: ({ accessToken, refreshToken, user }) => {
    
    setAccessToken(accessToken);
    if (refreshToken) setRefreshToken(refreshToken);
    set({ user, isAuth: true, isReady: true });
    console.log("setSession", { accessToken, refreshToken, user });
  },
  logout: () => {
    setAccessToken(null);
    setRefreshToken(null);
    set({ user: null, isAuth: false, isReady: true });
  },
}));