# AGENTS.md — 校园二手交易平台

## Dev Commands

```bash
# backend (JDK 17 + Maven)
cd backend && mvn spring-boot:run

# frontend (Node)
cd frontend && npm run dev

# infrastructure
docker-compose up -d          # MySQL:3307 / Redis:6379 / RabbitMQ:5672
```

No lint/typecheck scripts exist for either side.

## Architecture

```
campus-trade-platform/
├── backend/          # Spring Boot 3.3.5 + MyBatis-Plus 3.5.16
│   └── src/main/java/com/campus/trade/
│       ├── controller/       # 8 controllers (Auth, Goods, Order, etc.)
│       ├── entity/           # 6 entities with t_ prefix (t_user, t_goods, etc.)
│       ├── security/         # JwtAuthenticationFilter sets Long principal
│       └── consumer/         # RabbitMQ listeners for auto audit + order timeout
├── frontend/         # Vue 3.4 + Element Plus 2.4.4 + Vite 5
│   └── src/
│       ├── api/              # Axios instance at request.js, per-module API files
│       ├── router/           # Auth guards via localStorage.token + userRole
│       ├── store/            # Pinia: user.js, notification.js
│       └── views/            # 12 pages, admin/ subdir for 4 admin pages
├── sql/              # schema.sql + init-data.sql
└── docker-compose.yml
```

## Critical Quirks

- **Upload path**: `${user.home}/campus-trade-uploads/` — NOT `./uploads/`. Windows path with Chinese chars causes `MultipartFile.transferTo` IOException.
- **Image format in DB**: JSON array string (`["url1","url2"]`). Frontend must `JSON.parse()` before display.
- **Category/status enums**: English values stored (`BOOK`, `ON_SALE`, `PENDING_AUDIT`, `LIKE_NEW`). Frontend selects must use the English enum as `label`/`value`, not Chinese.
- **Admin role**: `localStorage.userRole` must be set separately (sync check in router.beforeEach). Backend checks `ROLE_ADMIN` GrantedAuthority.
- **Axios FormData upload**: MUST NOT set `Content-Type` header manually — browser needs to add multipart boundary.
- **Login response**: `res.data.token` + `res.data.userInfo.role`; store both to localStorage.
- **Backend Result wrapper**: `{code:200, message:"success", data: ...}`. Success check is `res.code === 200`.
- **Order concurrency**: Redis SET NX lock + RabbitMQ delayed message for payment timeout.
- **Goods audit**: RabbitMQ consumer auto-approves PENDING_AUDIT → ON_SALE; admin UI also supports manual approve/reject.
- **Page routes**: All authenticated pages wrapped in `MainLayout.vue` (provides navbar). Login/Register are standalone.

## DB Config (dev)

| Service  | Host             | Port | User  | Pass     |
|----------|------------------|------|-------|----------|
| MySQL    | 192.168.100.128  | 3307 | root  | 123      |
| Redis    | 192.168.100.128  | 6379 | —     | 1234     |
| RabbitMQ | 192.168.100.128  | 5672 | guest | guest    |

## Default Accounts

| Role    | Username | Password |
|---------|----------|----------|
| Admin   | admin    | 123456   |
| Regular | user     | 123456   |

## Proxy

Vite proxies `/api/*` → `http://localhost:8080` and `/uploads/*` → `http://localhost:8080` during dev.

## White-Listed Public API Endpoints

```
/api/auth/**       # login, register
/api/goods/list    # public goods list
/api/goods/search  # public search
/api/goods/detail/** # public detail
/uploads/**        # static files
/ws/**             # WebSocket
```
