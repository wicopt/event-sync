import { createBrowserRouter, Navigate } from "react-router-dom";
import { AuthPage } from "@/pages/authorisation";
import { GuestOnly, RequireAuth } from "./guards";
import { EventsPage } from "@/pages/events";

export const router = createBrowserRouter([
  {
    element: <GuestOnly />,
    children: [{ path: "/auth", element: <AuthPage /> }],
  },
  {
    element: <RequireAuth />,
    children: [
      { path: "/", element: <Navigate to="/events" replace /> },
     { path: "/events", element: <EventsPage /> },
      // { path: "/friends", element: <FriendsPage /> },
      // { path: "/profile", element: <ProfilePage /> },
    ],
  },
  { path: "*", element: <Navigate to="/" replace /> },
]);