import { z } from "zod";

export const registerSchema = z.object({
  firstName: z.string().trim().min(2, "Введите имя"),
  lastName: z.string().trim().min(2, "Введите фамилию"),
  username: z
    .string()
    .trim()
    .min(3, "Минимум 3 символа")
    .regex(/^[a-zA-Z0-9_]+$/, "Только латиница, цифры и _"),
  email: z.string().trim().email("Некорректный email"),
  password: z.string().min(8, "Минимум 8 символов"),
});