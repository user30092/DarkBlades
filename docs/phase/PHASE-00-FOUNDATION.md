# Phase 00 — Foundation

**Цель:** создать минимальную, но корректную основу Forge-мода, на которой можно безопасно развивать остальные системы.

## Область работ

- Gradle-проект на ForgeGradle 2.3 и Forge 14.23.5.2861.
- Java 8; исходники и bytecode не должны требовать более новую JVM.
- Mod ID: `dark`; основной package: `com.darkworld`.
- Главный класс мода, proxy-слой для common/client и корректные lifecycle handlers.
- Разделение кода по подсистемам: `core`, `config`, `network`, `world`, `entity`, `item`, `block`, `client`, `util`.
- Ресурсная структура: blockstates, models, textures, lang, sounds, loot tables и recipes.
- Единый стиль именования registry ID и resource location.
- Базовые README и документация сборки/запуска.
- Игнорирование build output, IDE metadata и локальных конфигураций.

## Порядок реализации

1. Зафиксировать версии Gradle wrapper, ForgeGradle, Forge и Java.
2. Настроить workspace и воспроизводимую команду сборки.
3. Создать mod entry point и регистрацию lifecycle handlers.
4. Развести common и client initialization так, чтобы dedicated server не ссылался на Minecraft client classes.
5. Добавить централизованные registry handlers для будущих блоков, предметов и сущностей.
6. Добавить базовые logger/config bootstrap и проверку обязательных параметров.
7. Создать структуру ресурсов и минимальные оригинальные placeholder-free технические ресурсы только там, где они нужны для загрузки.
8. Настроить CI-сборку на совместимой Java 8 среде, если runner доступен.

## Не входит

- Полноценная игровая механика.
- Финальные текстуры и модели.
- Генерация мира и контентные наборы.

## Критерии приёмки

- Gradle build завершается успешно на JDK 8.
- Forge распознаёт DarkBlades с ID `dark`.
- Клиент запускается и загружает мод без ошибок регистрации.
- Dedicated server запускается без попытки загрузить клиентские классы.
- Нет конфликтов registry ID и ошибок ресурсов.
- README содержит точные команды настройки, сборки и запуска.
