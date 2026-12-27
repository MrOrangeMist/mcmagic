# mcmagic

Магический мод для Minecraft Java на Fabric.

## v0.1.0 tech demo

- Minecraft 26.4.1, Fabric Loader 0.20.1, Fabric API 0.170.1+26.4.1, Java 25.
- HUD-слоты навыков с иконками, rarity-рамками, биндами и кулдаунами.
- По умолчанию: `R` — Fireball, `F` — Frost Nova, `V` — Arc Lightning.
- Геометрические эффекты через custom geometry: руны, орбитальные объекты и балки. Particles не используются.
- Локализация: English и русский.

## Установка

1. Установите Java 25, Fabric Loader 0.20.1 и Fabric API 0.170.1+26.4.1.
2. Поместите `mcmagic-0.1.0.jar` в папку `mods`.
3. Запустите Minecraft 26.4.1 с Fabric.

## Текущий scope

Это client-side tech demo HUD, keybinds, кулдаунов и визуальных эффектов. Урон, телепорт, сохранение loadout, мутации и серверная синхронизация пока не реализованы.

## Сборка

```bash
./gradlew build
```

Готовый JAR: `build/libs/mcmagic-0.1.0.jar`.
