# mcmagic

Магический мод для Minecraft Java на Fabric.

## v0.2.0 tech demo

- Minecraft 26.4.1, Fabric Loader 0.20.1, Fabric API 0.170.1+26.4.1, Java 25.
- Инвентарные HUD-слоты в левом нижнем углу с иконками, rarity-рамками, биндами и кулдаунами.
- Пять заклинаний: `R` Fireball, `F` Frost Nova, `V` Arc Lightning, `C` Meteor, `G` Mend.
- Серверный AoE-урон, поджог, замедление, chain damage и лечение.
- Касты синхронизируются между клиентом и сервером через custom payloads.
- Геометрические эффекты через custom geometry: руны, орбитальные объекты, балки и падающий метеорит. Particles не используются.
- Локализация: English и русский.

## Установка

1. Установите Java 25, Fabric Loader 0.20.1 и Fabric API 0.170.1+26.4.1.
2. Поместите `mcmagic-0.2.0.jar` в папку `mods`.
3. Запустите Minecraft 26.4.1 с Fabric.

## Текущий scope

Это tech demo HUD, keybinds, кулдаунов, серверного урона и визуальных эффектов. Мутации, сохранение loadout и расширенная балансировка пока не реализованы.

## Сборка и тесты

```bash
./gradlew clean build
```

Готовый JAR: `build/libs/mcmagic-0.2.0.jar`.
