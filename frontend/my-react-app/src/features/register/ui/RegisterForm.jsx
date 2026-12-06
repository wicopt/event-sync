import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { registerRequest } from "@/shared/api";
import { useSessionStore } from "@/entities/session";
import Input from "@/shared/ui/input";
import IdCardIcon from "@/shared/assets/icons/idCardIcon.svg?react";
import AtIcon from "@/shared/assets/icons/atIcon.svg?react";
import LetterIcon from "@/shared/assets/icons/letterIcon.svg?react";
import LockerIcon from "@/shared/assets/icons/lockerIcon.svg?react";
import Checkbox from "@/shared/ui/checkbox/checkbox";
import Button from "@/shared/ui/button/Button";
import styles from "./RegisterForm.module.css";
import ErrorForm from "@/shared/ui/formError/FormError";
import { registerSchema } from "../model/schema";


export const RegisterForm = ({onSuccess}) => {
  const setSession = useSessionStore((s) => s.setSession);
  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm({
    resolver: zodResolver(registerSchema),
    defaultValues: { firstName: "", lastName: "", username: "", email: "", password: "", rememberMe: false },
  }); 
  const onSubmit = async (values) => {
    try {
      const { accessToken, refreshToken, user } = await registerRequest(values);
      setSession({ accessToken, refreshToken, user });
      onSuccess?.();
    } catch (e) {
      const message =
        e.response?.status === 400
          ? "Ошибка регистрации. Проверьте введенные данные"
          : "Не удалось зарегистрироваться. Попробуйте позже";
      setError("root", { message });
    }
  }
  return (
      <form className={styles.formWrapper} onSubmit={handleSubmit(onSubmit)}>
        <Input
          variant="primary"
          placeholder="Введите имя"
          label="Имя"
          icon={<IdCardIcon />}
          error={errors.firstName?.message} {...register("firstName")}
        />

        <Input
          variant="primary"
          placeholder="Введите фамилию"
          label="Фамилия"
          icon={<IdCardIcon />}
          error={errors.lastName?.message} {...register("lastName")}
        />

        <Input
          variant="primary"
          placeholder="Имя пользователя"
          label="username"
          icon={<AtIcon />}
          error={errors.username?.message} {...register("username")}
        />

        <Input
          variant="primary"
          placeholder="email@example.com"
          label="Email"
          icon={<LetterIcon />}
          error={errors.email?.message} {...register("email")}
        />
        <Input
          variant="primary"
          placeholder="Введите пароль"
          label="Пароль"
          icon={<LockerIcon />}
          type="password"
          error={errors.password?.message} {...register("password")}
        />
        <Checkbox label="Запомнить меня" />
        <ErrorForm>{errors.root?.message}</ErrorForm>
        <Button variant="primary" type="submit" disabled={isSubmitting}>Зарегистрироваться</Button>


      </form>
  );
};

export default RegisterForm;