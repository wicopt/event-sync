import { BrowserRouter, Routes, Route } from "react-router-dom";
import { AuthPage } from "@/pages/authorisation/ui/AuthPage";

export const Routing = () => {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/auth" element={<AuthPage/>} />
            </Routes>
        </BrowserRouter>
    );
}
export default Routing;