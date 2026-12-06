import { Navigate, Outlet, useLocation } from "react-router-dom";
import { useSessionStore } from "@/entities/session";

export const RequireAuth = () => {
  const isAuth = useSessionStore((s) => s.isAuth);
  const location = useLocation();
  return isAuth ? (
    <Outlet />
  ) : (
    <Navigate to="/auth" replace state={{ from: location.pathname }} />
  );
};

export const GuestOnly = () => {
  const isAuth = useSessionStore((s) => s.isAuth);
  return isAuth ? <Navigate to="/" replace /> : <Outlet />;
};