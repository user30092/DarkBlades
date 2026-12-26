# Phase 09 — World Expansion & Endgame

**Цель:** расширить уже устойчивое ядро новыми измерениями, поздними зонами и долгосрочными целями.

## Измерения

Планируемые направления:
- Бездонье — искажённое пространство, связанное с порчей;
- Пепельный предел — выжженный мир древней катастрофы;
- Забытое царство — остатки исчезнувшей цивилизации.

Каждое измерение требует собственного генератора/правил, биомов, структур, ресурсов, существ, погодных условий и точки входа/выхода. Переход должен быть безопасен для данных игрока и сущностей.

## Поздняя прогрессия

- материалы высокого уровня;
- уникальные наборы экипировки;
- редкие артефакты;
- сложные рецепты;
- испытания и необязательные боссы;
- сюжетные развилки и раскрытие лора;
- повторяемые активности с ограниченным, осмысленным вознаграждением.

## Секреты и исследование

- скрытые области и проходы;
- необязательные арены;
- секретные рецепты;
- коллекционные записи;
- альтернативные способы получить знания;
- события, зависящие от состояния мира и игрока.

## Концовки и состояние мира

Если предусмотрены концовки, они должны вытекать из игровых решений и состояния ключевых систем. Не блокировать свободную игру после завершения основной сюжетной линии.

## Реализованный контент

### Settlement inhabitants
Hamlet generation may place one persistent NPC at the central hut. The spawn is decided by the chunk generation random source, and the NPC stores its profession in entity NBT.

### Relic progression
- Ancient Seal is a rare relic found in crypt, shrine, and fortress chest loot.
- Oathbreaker is a high-tier diamond-material weapon with a deliberately expensive stamina profile and slower recovery.
- Its shaped recipe requires an Ancient Seal, two diamonds, two iron ingots, and two sticks, gating it behind exploration.
- Both items have localized names and inventory models.

### Trial Grounds
- Rare, deterministic arena landmark in Cursed Mountains and Forgotten Plains.
- Uses the unused major-structure placement slot, so it does not compete with crypts, settlements, fortresses, or existing landmarks.
- The complete 10×10 footprint is kept inside its source chunk and requires a flat, natural site.
- Four pillars and a central dais create a recognizable encounter space; the chest uses a dedicated loot table.
- Trial Grounds are currently exploration landmarks, not an active wave/boss encounter. Encounter activation and boss content remain future work.

## Критерии приёмки

- Все измерения корректно регистрируются и загружаются на dedicated server.
- Переходы не теряют инвентарь, характеристики и квестовые данные.
- Генерация воспроизводима по seed.
- Контент поздней игры имеет проверяемые рецепты, источники и награды.
- Баланс не требует обязательного бесконечного повторения одной активности.
