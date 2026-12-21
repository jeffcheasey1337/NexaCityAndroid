# 🌆 NexaCity
## Android (Java 17) + Spring Boot 3 | Дипломный проект

---

## 📁 Структура проекта

```
NexaCity/
├── android/                              ← Android-приложение
│   ├── settings.gradle
│   └── app/
│       ├── build.gradle                  ← все зависимости
│       └── src/main/
│           ├── AndroidManifest.xml
│           ├── java/com/nexacity/app/
│           │   ├── NexaCityApp.java          Application + FCM каналы
│           │   ├── MainActivity.java         NavComponent + edge-to-edge
│           │   ├── api/
│           │   │   ├── NexaCityApi.java      55 Retrofit эндпоинтов
│           │   │   └── RetrofitClient.java   Singleton + Auth + Token refresh
│           │   ├── db/
│           │   │   ├── DatabaseAndDaos.java  NexaCityDatabase + 16 DAOs
│           │   │   └── entity/AllEntities.java  20 Room сущностей
│           │   ├── model/Models.java         Все POJO модели
│           │   ├── utils/
│           │   │   ├── Utils.java            Resource<T> + SessionManager
│           │   ├── ui/
│           │   │   ├── auth/AuthScreens.java LoginActivity + RegisterActivity + AuthViewModel
│           │   │   └── home/HomeAndMain.java MainActivity + HomeFragment + HomeViewModel
│           │   └── viewmodel/              (остальные VM — следующий файл)
│           └── res/
│               ├── layout/               11 XML макетов (login, main, home, market, profile…)
│               ├── navigation/nav_graph.xml  35 экранов + SafeArgs
│               ├── values/
│               │   ├── colors.xml        iOS 26 palette
│               │   └── styles.xml        Liquid Glass тема + типографика
│               └── menu/bottom_nav_menu.xml
│
└── server/                               ← Spring Boot API
    ├── build.gradle
    └── src/main/
        ├── resources/application.yml
        └── java/com/nexacity/server/
            └── ServerCode.java           Application + JPA Entities + Repositories
                                          + AuthService + JwtService + SecurityConfig
                                          + GlobalExceptionHandler + Controllers
```

---

## 🛠 Технический стек

### Android
| Что | Чем |
|-----|-----|
| Язык | Java 17 |
| Архитектура | MVVM + Repository Pattern |
| БД локальная | Room 2.6 — 20 таблиц, 16 DAO |
| REST | Retrofit 2 + OkHttp 4 — 55 эндпоинтов |
| Авторизация | Firebase Auth + Google Sign-In + Biometric |
| Push | Firebase Cloud Messaging (5 каналов) |
| Карты | Google Maps SDK + Location API |
| Навигация | Navigation Component + SafeArgs — 35 экранов |
| Изображения | Glide 4 |
| Анимации | Lottie |
| Скелетон | Shimmer |
| Шифрование | EncryptedSharedPreferences |
| QR | ZXing |
| Графики | MPAndroidChart (Admin панель) |

### Backend
| Что | Чем |
|-----|-----|
| Язык | Java 17 |
| Framework | Spring Boot 3.2 |
| БД | PostgreSQL + Spring Data JPA |
| Авторизация | JWT (jjwt 0.12) + Spring Security |
| Firebase | Firebase Admin SDK |
| Миграции | Flyway |
| Лоубойлер | Lombok + MapStruct |

---

## 🗄 База данных — 20 таблиц

| # | Таблица | Назначение |
|---|---------|-----------|
| 1 | `users` | Пользователи — роль, XP, NexaCoins, уровень |
| 2 | `categories` | Категории маркета/еды/курсов/событий |
| 3 | `products` | Товары маркетплейса |
| 4 | `orders` | Все заказы (маркет, еда, такси, события) |
| 5 | `order_items` | Позиции заказов |
| 6 | `restaurants` | Рестораны и кафе |
| 7 | `taxi_rides` | Поездки такси |
| 8 | `rentals` | Объявления аренды |
| 9 | `events` | События афиши |
| 10 | `tickets` | Билеты с QR-кодом |
| 11 | `courses` | Курсы обучения |
| 12 | `user_courses` | Прогресс + XP по курсам |
| 13 | `posts` | Посты соцсети |
| 14 | `comments` | Комментарии к постам |
| 15 | `reviews` | Отзывы (товары/рестораны/водители/курсы) |
| 16 | `messages` | Сообщения чата |
| 17 | `notifications` | Push-уведомления (локальный кэш) |
| 18 | `cart` | Корзина |
| 19 | `addresses` | Адреса доставки |
| 20 | `promo_codes` | Промокоды и скидки |

---

## 👥 Роли пользователей (5 ролей)

| Роль | Доступ |
|------|-------|
| USER | Покупки, еда, такси, курсы, события, аренда, соцсеть |
| SELLER | + управление товарами, статистика продаж |
| DRIVER | + приём поездок, GPS трекинг, рейтинг |
| COURIER | + приём заказов доставки еды |
| ADMIN | + полная панель: пользователи, споры, модерация, графики |

---

## 🚀 Запуск

> Рабочий сервер лежит в `server/` (Spring Boot 3.2, PostgreSQL, Redis, JWT).
> Старый черновик с заметками и неиспользуемыми заготовками перенесён в `legacy/server_draft/` и не собирается.

### Сервер — самый простой вариант: без Docker, Postgres и Redis
Нужна только Java 17+ (подойдёт JDK из Android Studio). База H2 создаётся сама в `server/data/`.
```bat
cd server
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
gradlew.bat bootRun --args="--spring.profiles.active=local"
```
(Linux/macOS: `./gradlew bootRun --args="--spring.profiles.active=local"`.)
Готово, когда в логе есть `Started NexaCityApplication`, а http://localhost:8080/actuator/health отдаёт `UP`.

### Сервер — вариант 2: Docker (одной командой)
```bash
cp .env.example .env        # при желании поменять пароли
make dev                    # Postgres + Redis + Mailhog + API
# API:     http://localhost:8080/api/v1/
# Swagger: http://localhost:8080/swagger-ui.html
```

### Сервер — вариант 3: PostgreSQL + Redis вручную
```bash
# нужны запущенные PostgreSQL (БД nexacity, пользователь nexacity / nexacity123) и Redis
cd server
./gradlew bootRun
```
При первом запуске таблицы создаются автоматически, а `DataSeeder` заливает тестовые данные
(товары, рестораны, курсы, события, аренду). Проверка: зарегистрироваться через
`POST /api/v1/auth/register` (`name`, `email`, `password`), получить `accessToken` и
передавать его в заголовке `Authorization: Bearer <token>` — все эндпоинты, кроме `/auth/**`, требуют токен.

### Android
```
1. Открыть android/ в Android Studio Hedgehog+
2. google-services.json уже лежит в android/app/ (для карт нужен свой ключ в build.gradle, иначе карта не работает)
3. Run → эмулятор (API 26+). BASE_URL = http://10.0.2.2:8080/api/v1/ — это адрес хост-машины
   внутри эмулятора, сервер должен быть запущен на том же компьютере.
   Для реального телефона замени 10.0.2.2 на IP компьютера в локальной сети
   (RetrofitClient.java).
```

---

## 🎓 Что показывать на защите

1. **MVVM архитектура** — LiveData, ViewModel, Repository
2. **20 таблиц Room** с FK, индексами, связями
3. **55 REST эндпоинтов** — Retrofit + OkHttp + автообновление токена
4. **Spring Boot сервер** — JWT, Spring Security, роли
5. **Firebase Auth** — email/пароль + Google Sign-In + Biometric
6. **iOS 26 Liquid Glass** — кастомная Material тема
7. **Navigation Component** — 35 экранов, SafeArgs, deep links
8. **Offline режим** — Room кэш, синхронизация
9. **FCM Push** — 5 каналов уведомлений
10. **Шифрование** — EncryptedSharedPreferences, JWT
