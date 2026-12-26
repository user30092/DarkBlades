# Phase 06 — Items, Crafting & Magic

## Реализовано
- Cleansing Tonic и Ashen Ward Charm.
- Ashen Core и Ancient Seal как редкие компоненты/реликвии.
- Региональные руды и материалы: Ashen Ore, Frost Crystal Ore, Gloom Ore.
- Руды имеют требования к уровню кирки, отдельные ресурсы, Fortune-бонус к количеству и опыт.
- Ресурсные жилы генерируются через chunk Random, только в камне и в пределах генерирующего чанка.
- Dark Alloy — первый общий сплав из трёх региональных ресурсов.
- Scavenger Meat и Field Ration — первые собственные пищевые предметы; используются добычей падальщика, торговлей Выжившего и заданием Last Rations.
- Основные рецепты оружия, Тёмной кузницы, Очищающего тоника и ножа падальщика используют только материалы DarkBlades.

## Баланс ресурсов
- Ashen Ore: Ashen Wastes, Y 12–48, stone-tier pickaxe, 1–3 XP.
- Frost Crystal Ore: Frostlands, Y 10–34, iron-tier pickaxe, 2–5 XP.
- Gloom Ore: Cursed Mountains, Y 8–24, iron-tier pickaxe, 3–7 XP.
- Руды редкие и не заменяют базовую каменную геологию.

## Dark Forge — кузнечный ремонт
- Станция сохраняет стандартный интерфейс верстака 3×3.
- Дополнительное действие: нажать ПКМ по кузнице, держа повреждённое оружие DarkBlades или часть комплекта Dark Alloy.
- Ремонт расходует 1 Dark Alloy и восстанавливает до 25% максимальной прочности предмета.
- Проверка и расход ресурса выполняются на сервере; неподходящие предметы и неповреждённое снаряжение не изменяются.

## Следующий пакет
Расширить инструменты следующими региональными уровнями, добавить полноценную обработку сплавов/фермерство и проверить весь стартовый цикл в свежем мире.


## Authored food foundation
- `dark:scavenger_meat`: food item (2 hunger, 0.3 saturation), stack size 16; dropped by Scavengers.
- `dark:field_ration`: food item (6 hunger, 0.6 saturation), stack size 16; used by Survivor trade, donation, quest reward, and hamlet loot.
- Both items use the DarkBlades creative tab and have EN/RU names and item models.
- Item model textures are currently temporary vanilla beef/bread references and must be replaced with original assets.


## Rootbound starter tools
- Rootbound Planks, Fiber and Shafts form the first authored material chain.
- Rootbound Pickaxe, Axe and Shovel use a custom `DARK_ROOTBOUND` tool material (harvest level 1, 160 durability, 2.5 efficiency, repairable with Rootbound Fiber).
- All six starter recipes use DarkBlades-only ingredients; the standard crafting grid remains unchanged.

- Ashen Pickaxe/Axe/Shovel form the second authored tool tier (harvest level 2) and unlock Frost Crystal/Gloom Ore after the player mines Ashen Ore with Rootbound tools.
