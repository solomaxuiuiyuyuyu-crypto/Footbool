# ⚽ Football League Manager

Настольное приложение для управления футбольной лигой.  
Разработано на Java + JavaFX, данные хранятся в облачной базе данных Supabase (PostgreSQL).

---

## 📋 Описание

**Football League Manager** — приложение для автоматизации управления футбольной лигой.  
Поддерживает четыре роли пользователей:

| Роль | Возможности |
|------|-------------|
| **Администратор** | Управление командами, игроками, лигами, матчами, пользователями |
| **Тренер** | Просмотр своей команды, управление составом, запросы к администратору |
| **Судья** | Завершение матчей с вводом счёта, просмотр расписания |
| **Болельщик** | Просмотр команд, матчей, турнирной таблицы, профилей игроков |

---

## 🛠 Стек технологий

- **Язык:** Java 21
- **UI:** JavaFX 21 + FXML
- **Сборка:** Apache Maven
- **База данных:** Supabase (PostgreSQL) через REST API
- **HTTP-клиент:** Java HttpClient (встроенный, java.net.http)
- **Тестирование:** JUnit 5

---

## ⚙️ Установка и запуск

### Требования
- Java 21+
- Maven 3.8+
- Интернет-подключение (для работы с Supabase)

### Шаги

1. **Клонировать репозиторий:**
   ```bash
   git clone https://github.com/solomaxuiuiyuyuyu-crypto/football-league-manager.git
   cd football-league-manager
   ```

2. **Указать параметры Supabase** в файле `src/main/java/com/football/config/SupabaseConfig.java`:
   ```java
   public static final String URL      = "https://ВАШ_ПРОЕКТ.supabase.co";
   public static final String ANON_KEY = "ВАШ_ANON_KEY";
   ```

3. **Собрать и запустить:**
   ```bash
   mvn clean javafx:run
   ```

---

## 🚀 Использование

1. Запустить приложение командой выше
2. На экране входа ввести **email** и **пароль**
3. Приложение автоматически определяет роль и открывает нужный дашборд
4. Навигация между разделами — через боковое меню

---

## 📁 Структура проекта

```
src/
└── main/
    └── java/com/football/
        ├── App.java                  # Точка входа
        ├── config/
        │   ├── Session.java          # Текущая сессия пользователя
        │   └── SupabaseConfig.java   # URL и ключи Supabase
        ├── controller/
        │   ├── AdminController.java  # Панель администратора
        │   ├── CoachController.java  # Панель тренера
        │   ├── RefereeController.java# Панель судьи
        │   ├── ClientController.java # Панель болельщика
        │   └── LoginController.java  # Экран входа
        ├── dao/
        │   ├── BaseDao.java          # Базовые HTTP-методы (GET/POST/PATCH/DELETE/RPC)
        │   ├── AuthDao.java          # Авторизация и регистрация
        │   ├── MatchDao.java         # Операции с матчами
        │   ├── ProfileDao.java       # Управление профилями
        │   ├── TeamDao.java          # Операции с командами
        │   └── PlayerDao.java        # Операции с игроками
        └── util/
            └── Json.java             # Парсинг JSON-ответов
```

---

## ✅ Тестирование

Запустить JUnit-тесты:
```bash
mvn test
```

Тесты находятся в `src/test/java/com/football/FootballLeagueTest.java`  
Покрывают: авторизацию, завершение матчей, управление пользователями, Stream API.

---

## 👤 Автор

**Соломахин Антон Артёмович**  
Группа ИСП-34, ЭТИ (филиал) СГТУ имени Гагарина Ю.А.  
Учебная практика ПМ.01, май 2026 г.
