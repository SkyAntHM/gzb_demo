# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

GZBJK Management System — a full-stack admin/CRM built on RuoYi-Vue v3.9.2. Spring Boot 4.0.5 + Vue 3 + Element Plus. Originally forked from RuoYi, fully rebranded to `com.gzbjk` package namespace.

## Build & Run Commands

**Backend (Java 17, Maven):**
```bash
mvn compile                              # Compile all modules
mvn clean package -Dmaven.test.skip=true # Build JAR
java -jar gzbjk-admin/target/gzbjk-admin.jar  # Run
```

**Frontend (Node.js, Vite):**
```bash
cd gzbjk-ui
npm run dev        # Dev server on port 80, proxies /dev-api → localhost:8080
npm run build:prod # Production build → dist/
```

**No test suite exists.** Tests are skipped in builds.

## Architecture

### Module Dependency Chain
```
gzbjk-common          ← base utilities, annotations, exceptions, no internal deps
    ↑
gzbjk-system          ← domain entities, mappers, services → depends on common
gzbjk-quartz          ← scheduled tasks → depends on common
gzbjk-generator       ← code generation (Velocity) → depends on common
    ↑
gzbjk-framework       ← security, config, AOP, filters → depends on system
    ↑
gzbjk-admin           ← entry point, controllers → depends on framework + quartz + generator
```

### Backend (com.gzbjk)
- **Entry point**: `com.gzbjk.GzbjkApplication` in gzbjk-admin
- **Layered**: Controller → Service → Mapper (MyBatis XML) → MySQL
- **All entities** extend `BaseEntity` (createBy, createTime, updateBy, updateTime)
- **API responses**: `AjaxResult` wrapper; pagination via `TableDataInfo` + `startPage()`
- **Auth**: Spring Security + JWT (stateless, token in Redis), 30min expiry
- **Config prefix**: `gzbjk:` in application.yml (read by `GzbjkConfig`)
- **Mapper scanning**: `com.gzbjk.**.mapper` via `@MapperScan` in ApplicationConfig
- **Code gen**: Velocity templates in gzbjk-generator, configurable via `generator.yml`

### Frontend (gzbjk-ui)
- **Vue 3 Composition API** with `<script setup>`, JavaScript (not TypeScript)
- **State**: Pinia stores (user, permission, dict, app, settings, tagsView, lock)
- **Dynamic menus**: fetched from `/getRouters` API, rendered by permission store
- **Permission**: route guards in `permission.js`, button-level via `v-hasPermi` / `v-hasRole` directives
- **API base**: `/dev-api` in dev (proxied by Vite), `/prod-api` in production
- **Path aliases**: `@` → `./src`, `~` → `./`

## Key Configuration Files

| File | Purpose |
|------|---------|
| `gzbjk-admin/src/main/resources/application.yml` | Server port (8080), Redis, token, MyBatis, Swagger |
| `gzbjk-admin/src/main/resources/application-druid.yml` | MySQL datasource (gzbjk-demo), Druid pool, Druid console |
| `gzbjk-admin/src/main/resources/logback.xml` | Logging config |
| `gzbjk-ui/.env.development` | Frontend dev env (VITE_APP_BASE_API) |
| `gzbjk-ui/vite.config.js` | Vite dev server, proxy, build config |
| `.mcp.json` | MCP servers (codegraph, context7, mysql) |

## Infrastructure

- **MySQL**: Docker container `mysql` on port 3306, database `gzbjk-demo`, root/123456
- **Redis**: localhost:6379, no password, database 0
- **Druid console**: `/druid/*` on backend, login gzbjk/123456
- **Swagger**: `/swagger-ui.html` on backend

## Conventions

- Package: `com.gzbjk.*` (never use old `com.ruoyi`)
- Module naming: `gzbjk-xxx` (never use old `ruoyi-xxx`)
- SQL scripts: `sql/` directory (gzbjk_20260417.sql + quartz.sql)
- New controllers go in `gzbjk-admin` under `com.gzbjk.web.controller.system`
- New services/mappers go in `gzbjk-system` under `com.gzbjk.system`
- MyBatis XML mappers: `src/main/resources/mapper/` in respective module
- All API endpoints behind JWT auth except `/login`, `/register`, `/captchaImage`
