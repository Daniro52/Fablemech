# Fablemech

**Fablemech** («Фейблмек») — сказочный техно-магический мод для Minecraft: заводы и автоматизация в Поющем лесу, магические растения, энергии **Гул** и **Сияние**, побочка **Серость**, исследование, живой инструмент и боссы.

Полный дизайн — в [`docs/GDD.md`](docs/GDD.md).

## Статус

**M0 «Каркас» — готово.** В проекте есть:

- каркас NeoForge 1.21.1 (`mod id: fablemech`, группа `com.fablemech`, версия `0.1.0`);
- первый контент: **Латунный блок**, **Латунный слиток**, **Латунная шестерня** и вкладка **Fablemech** в креативе;
- рецепты (латунь = медь + аметист; блок ×9; шестерня), лут-таблица, теги инструментов;
- датаген (модели, блокстейты, рецепты, лут, теги, локализации `en_us` и `ru_ru`);
- конфиг `fablemech-common.toml` (пока с заделом под M3: базовое Цветение);
- текстуры (16×16, пиксель-арт).

Следующая веха — **M1 «Мир и флора»**: биом Поющий лес, Звёздное древо, Светоцвет. См. раздел 14 GDD.

## Требования

- **JDK 21** (Minecraft 1.21.1 требует Java 21). Установлена в `D:\Tools\Java\temurin-21`; переменная пользователя `JAVA_HOME` указывает на неё.
- Интернет для первой загрузки зависимостей Gradle/Minecraft (кэшируется в `~/.gradle`).
- Gradle ставить не нужно — используется wrapper (`gradlew.bat`, Gradle 9.2.1).

## Команды

Запускать из корня проекта (`D:\myfiles\OpenCode\Fablemech`). Если `JAVA_HOME` в текущей консоли не подхватился:

```powershell
$env:JAVA_HOME = 'D:\Tools\Java\temurin-21'
```

| Команда | Что делает |
|---|---|
| `.\gradlew.bat runClient` | Запустить клиент Minecraft с модом (dev-окружение) |
| `.\gradlew.bat runServer` | Запустить dev-сервер (нужен `run/eula.txt` с `eula=true`) |
| `.\gradlew.bat runData` | Сгенерировать ассеты/данные в `src/generated/resources` |
| `.\gradlew.bat build` | Собрать мод: `build/libs/fablemech-0.1.0.jar` |
| `.\gradlew.bat compileJava` | Быстрая проверка компиляции |

## Структура

```
docs/GDD.md                     — дизайн-документ (главный источник истины)
src/main/java/com/fablemech/
    Fablemech.java              — точка входа мода
    registry/                   — блоки, предметы, креативная вкладка
    config/                     — конфиг (балансные числа)
    datagen/                    — генераторы ресурсов и данных
src/main/resources/             — текстуры (PNG) и шаблоны
src/main/templates/             — шаблон neoforge.mods.toml
src/generated/resources/        — сгенерированные JSON (не править руками)
gradle.properties               — версии NeoForge/Minecraft и свойства мода
build.gradle                    — конфигурация ModDevGradle
```

## Технологии

- Minecraft **1.21.1**, NeoForge **21.1.269**, ModDevGradle **2.0.152**, Gradle **9.2.1**, Java **21**
- Parchment `2024.11.17`
