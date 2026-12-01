import styles from "./AuthPromo.module.css";
import splitDiagram from "@/shared/assets/icons/splitDiagram.svg";
import graph from "@/shared/assets/icons/graph.svg";
import qr from "@/shared/assets/icons/qr.svg";
import logoLight from "@/shared/assets/icons/logoLight.svg"

export const AuthPromo = () => {
  return (
    <aside className={styles.wrapper}>

      <div className={styles.headerContentWrapper}>
        <div className={styles.logoWrapper}>
          <div className={styles.logoBackground}>
            <img src={logoLight}/>
          </div>
          <p className={styles.logoText}>EventSync</p>
          <div className={styles.workspaceLabel}>
            <p>WORKSPACE</p>
          </div>

        </div>
        <h2 className={styles.h2}>
          Организуйте события любого масштаба вместе с командой и друзьями
        </h2>
        <p className={styles.underHeader}>
          Единая цифровая среда для планирования фестивалей, бизнес-митапов и
          камерных праздников без хаоса в чатах.
        </p>
      </div>
      <div >
        <ul className={styles.listWrapper}>
          <li className={styles.listItem}>
            <img src={splitDiagram} />
            <div>
              <h3 className={styles.h3}>Прозрачный сплит расходов и бюджета</h3>
              <p className={styles.text}>
                Моментальный перерасчет долей, фиксация чеков и конвертация
                валют в один клик.
              </p>
            </div>
          </li>
          <li className={styles.listItem}>
            <img src={graph} />
            <div>
              <h3 className={styles.h3}>Интерактивный таймлайн и To-do с пересылкой в чат</h3>
              <p className={styles.text}>
                Планирование задач и событий на интерактивном таймлайне с
                возможностью делиться ими в чате.
              </p>
            </div>
          </li>
          <li className={styles.listItem}>
            <img src={qr} />
            <div>
              <h3 className={styles.h3}>Гостевой доступ без обязательной регистрации</h3>
              <p className={styles.text}>
                Мгновенный просмотр места проведения и расписания для спикеров и
                гостей по ссылке
              </p>
            </div>
          </li>
        </ul>
      </div>
    </aside>
  );
};
export default AuthPromo;
