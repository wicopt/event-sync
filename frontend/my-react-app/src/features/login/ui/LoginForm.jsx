import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { loginRequest } from "@/shared/api";
import { useSessionStore } from "@/entities/session";
import LockerIcon from "@/shared/assets/icons/lockerIcon.svg?react";
import Input from "@/shared/ui/input";
import LetterIcon from "@/shared/assets/icons/letterIcon.svg?react";
import Checkbox from "@/shared/ui/checkbox/checkbox";
import Button from "@/shared/ui/button/Button";
import Divider from "@/shared/ui/dividerWithText/DividerWithText";
import styles from "./LoginForm.module.css";
import { loginSchema } from "../model/schema";
import GoogleIcon from "@/shared/assets/icons/googleLogo.svg?react";
import FormError from "@/shared/ui/formError/FormError";

export const LoginForm = ({ onSuccess }) => {
  
  const setSession = useSessionStore((s) => s.setSession);
  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm({
    resolver: zodResolver(loginSchema),
    defaultValues: { identifier: "", password: "", rememberMe: false },
  });
  const onSubmit = async (values) => {
    try {
      const { accessToken, refreshToken, user } = await loginRequest(values);
      setSession({ accessToken, refreshToken, user });
      onSuccess?.();
    } catch (e) {
      const message =
        e.response?.status === 401
          ? "Неверный логин или пароль"
          : "Не удалось войти. Попробуйте позже";
      setError("root", { message });
    }
  };
  return (
    <form className={styles.formWrapper} onSubmit={handleSubmit(onSubmit)}>
      <Input
        variant="primary"
        placeholder="email@example.com"
        label="Email или логин"
        icon={<LetterIcon />}
        error={errors.identifier?.message}
        {...register("identifier")}
      />
      <Input
        variant="primary"
        placeholder="Введите пароль"
        label="Пароль"
        icon={<LockerIcon />}
        type="password"
        error={errors.password?.message}
        {...register("password")}
      />
      <Checkbox label="Запомнить меня" {...register("rememberMe")}/>
      <FormError>{errors.root?.message}</FormError>
      <Button variant="primary" type="submit" disabled={isSubmitting}>Войти</Button>

      <Divider>или войти через</Divider>
      <Button variant="secondary" type="button">
        <GoogleIcon alt="Google" className={styles.googleIcon} />
        Google
      </Button>
    </form>
  );
};

export default LoginForm;