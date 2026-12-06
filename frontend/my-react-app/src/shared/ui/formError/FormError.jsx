import styles from "./FormError.module.css";

export const FormError = ({ children }) => {
  if (!children) return null;
  return (
    <p role="alert" className={styles.root}>
      {children}
    </p>
  );
};

export default FormError;