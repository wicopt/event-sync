import styles from "./DividerWithText.module.css"
export const DividerWithText = ( {children})=>{
    return(
        <div className={styles.wrapper}>
            <div className={styles.divider}></div>
            <p className={styles.text}>{children}</p>
            <div className={styles.divider}></div>
        </div>

    )
}
export default DividerWithText;