import { useState } from "react";
import { useNavigate, useLocation } from "react-router-dom";
import LoginForm from "@/features/login/ui/LoginForm";
import AuthPromo from "@/widgets/authPromo/AuthPromo";
import styles from "./AuthPage.module.css";
import SegmentedTabs from "@/shared/ui/segmentedTabs/SegmentedTabs";
import LogoDark from "@/shared/assets/icons/logoDark.svg?react";
import RegisterForm from "@/features/register/ui/RegisterForm";
const tabs = [
  { id: "login", label: "Вход" },
  { id: "register", label: "Регистрация" },
];

export const AuthPage = () => {
  const [activeTab, setActiveTab] = useState("login");
  const navigate = useNavigate();
  const location = useLocation();
  const goNext = () => navigate(location.state?.from ?? "/", { replace: true });


  return (
    <div className={styles.pageWrapper}>
      <div className={styles.promo}>
        <AuthPromo />
      </div>
      <div className={styles.formContainer}>
        <div className={styles.logoWrapperMobile}>
          <div className={styles.logoBackground}>
            <LogoDark />
          </div>
          <h3 className={styles.nameLogo}>EventSync</h3>
          <p className={styles.logoText}>Управляйте событиями вместе</p>
        </div>
        <SegmentedTabs tabs={tabs} onTabChange={setActiveTab} />
        <div className={styles.welcomeTextWrapper}>
          <p className={styles.welcomeTextInfo}>
            Войдите в свой аккаунт для доступа к рабочим областям мероприятий.
          </p>
          <h3 className={styles.welcomeText}>Добро пожаловать в EventSync</h3>
        </div>
        {activeTab === "login" && <LoginForm onSuccess={goNext}/>}
        {activeTab === "register" && <RegisterForm onSuccess={goNext}/>}
      </div>
    </div>
  );
};

