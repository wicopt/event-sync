import LockerIcon from "@/shared/assets/icons/lockerIcon.svg?react";
import Input from "@/shared/ui/input";
import LetterIcon from "@/shared/assets/icons/letterIcon.svg?react";
import Checkbox from "@/shared/ui/checkbox/checkbox";
import Button from "@/shared/ui/button/Button";
import Divider from "@/shared/ui/dividerWithText/DividerWithText";
import styles from "./LoginForm.module.css";
import GoogleIcon from "@/shared/assets/icons/googleLogo.svg?react";
export const LoginForm = () => {
  return (
    <div>
      <div className={styles.formWrapper}>
        <Input
          variant="primary"
          placeholder="email@example.com"
          label="Email или логин"
          icon={<LetterIcon />}
        />
        <Input
          variant="primary"
          placeholder="Введите пароль"
          label="Пароль"
          icon={<LockerIcon />}
        />
        <Checkbox label="Запомнить меня" />
        <Button variant="primary">Войти</Button>

        <Divider>или войти через</Divider>
        <Button variant="secondary" >
          <GoogleIcon alt="Google" className={styles.googleIcon} />
          Google
        </Button>
      </div>
    </div>
  );
};
export default LoginForm;
