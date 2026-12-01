import styles from "./Badge.module.css";

export const Badge = ( {children, variant}) => {
    return(
        <div className={`${styles.badgeWrapper} ${styles[variant]}`}>
            <p>{children}</p>
        </div>
    )
}
export default Badge;