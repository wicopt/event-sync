import styles from "./Checkbox.module.css";
import { useId } from "react";

export const Checkbox = ({ label, id, ...props }) => {
  const autoId = useId();
  const checkboxId = id ?? autoId;

  return (
    <div className={styles.wrapper}>
      <input
        type="checkbox"
        id={checkboxId}
        className={styles.checkbox}
        {...props}
      />
      <svg className={styles.checkmark} viewBox="0 0 16 16" aria-hidden="true">
        <path d="M3 8l3 3 7-7" />
      </svg>
      {label && (
        <label htmlFor={checkboxId} className={styles.label}>
          {label}
        </label>
      )}
    </div>
  );
};
export default Checkbox;
