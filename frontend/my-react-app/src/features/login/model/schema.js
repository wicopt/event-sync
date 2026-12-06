import { z } from "zod";

export const loginSchema = z.object({
  identifier: z.string().min(1, "Введите email или логин"),
  password: z.string().min(1, "Введите пароль"),
  rememberMe: z.boolean(),
});