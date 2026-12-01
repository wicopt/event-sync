import { useState } from "react";
import LoginForm from "./LoginForm";
import AuthPromo from "@/widgets/authPromo/AuthPromo";
import styles from "./AuthPage.module.css";
import SegmentedTabs from "@/shared/ui/segmentedTabs/SegmentedTabs";

const tabs = [
  { id: "login", label: "Вход" },
  { id: "register", label: "Регистрация" },
];

export const AuthPage = () => {
  const [activeTab, setActiveTab] = useState("login");

  return (
    <div className={styles.pageWrapper}>
      <div className={styles.promo}>
        <AuthPromo />
      </div>
      <div className={styles.formContainer}>
        <SegmentedTabs tabs={tabs} onTabChange={setActiveTab} />
        <div className={styles.welcomeTextWrapper}>
          <p className={styles.welcomeTextInfo}>
            Войдите в свой аккаунт для доступа к рабочим областям мероприятий.
          </p>
          <h3 className={styles.welcomeText}>Добро пожаловать в EventSync</h3>
        </div>
        {activeTab === "login" && <LoginForm />}
      </div>
    </div>
  );
};
export default AuthPage;
