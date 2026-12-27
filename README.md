# NovaGlass 16.2.0 — Minecraft 1.21.11

Клиентский Fabric-мод с HUD, косметическими эффектами, настройками интерфейса и игровыми командами.

## Скачать и собрать

1. Открой вкладку **Actions** и выбери последний успешный запуск **Build NovaGlass**.
2. В блоке **Artifacts** скачай `NovaGlass-v16.1-Minecraft-1.21.11`.
3. Распакуй ZIP и положи JAR в папку `mods` профиля Fabric для Minecraft 1.21.11.

Сборка использует Java 21 и Gradle 9.2.1. Каждый push в `main` автоматически запускает CI.

## Производительность

Лёгкий профиль NovaGlass включён по умолчанию. Он подавляет тяжёлые дополнительные эффекты самого мода, но не уменьшает дальность прорисовки и симуляции Minecraft, не меняет мышь, клавиши, VSync или лимит FPS.

Кнопка «Лёгкая графика» выставляет минимум **20 чанков прорисовки** и **10 чанков симуляции**, сохраняя уже более высокие значения.

Команды:
- `/nova perf`, `/nova perf on`, `/nova perf off` — управление лёгким профилем.
- `/nova status` — FPS, frame time, peak frame time, FPS cap, render/simulation distance, VSync.
- `/nova help` — список команд.
- `/kfg 1-3` и `/kfg save 1-3` — слоты конфигурации.

Справка по всем командам — [COMMANDS-RU.md](COMMANDS-RU.md). История версий — [CHANGELOG-RU.md](CHANGELOG-RU.md). Техническая проверка — [PERFORMANCE-RU.md](PERFORMANCE-RU.md). План следующих версий — [ROADMAP-RU.md](ROADMAP-RU.md).

## Почему 1.21.11

Перенос с 1.21.1 сделан для соответствия серверам и сборкам, использующим Minecraft 1.21.11. Совпадение версии клиента снижает риск несовместимости по версии, но не гарантирует подключение к каждому серверу.

## Сборка

Java 21 · Gradle 9.2.1 · Fabric. Каждый push в `main` запускает GitHub Actions.

## v16.2.0 preview
- Free Camera: F6.
- Graphics page: NovaGlass menu → Управление → Лёгкая графика.
- Pause menu: NovaGlass menu and ON/OFF.
