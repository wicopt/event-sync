import { useState } from 'react'
import './styles/variables.css'
import './styles/globals.css'
import { RouterProvider } from "react-router-dom";
import { setLogoutHandler } from "@/shared/api";
import { useSessionStore } from "@/entities/session";
import { router } from "./routing";
import {AuthInit} from './AuthInit'

setLogoutHandler(() => useSessionStore.getState().logout());

function App() {
  return (
    <AuthInit>
      <RouterProvider router={router} />
    </AuthInit>
  );
}

export default App
