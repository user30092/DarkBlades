# Оружие

Оружие регистрируется в DarkWeaponItems. Все пять предметов — ItemDarkWeapon, наследник ItemSword; собственная вкладка DarkBlades.

| Registry ID | Материал-основа | Stamina за атаку | Recovery (ticks) | Guard efficiency |
|---|---:|---:|---:|---:|
| dark:scavenger_knife | DARK_SCAVENGER | 7.0 | 8 | 0.30 |
| dark:rusted_sword | DARK_RUSTED | 11.0 | 12 | 0.55 |
| dark:heavy_cleaver | DARK_HEAVY | 17.0 | 18 | 0.42 |
| dark:darkforge_blade | DARK_FORGE | 18.0 | 20 | 0.50 |
| dark:oathbreaker | DARK_RELIC | 22.0 | 24 | 0.38 |

## Общая механика
- ЛКМ-атака оплачивается выносливостью и запускает recovery; при недостатке ресурса или активном recovery удар отменяется.
- ПКМ поднимает оружие в защитную стойку (vanilla BLOCK action).
- Защита расходует 1.25 stamina каждые 10 ticks; при нехватке ресурса стойка опускается.
- Во время защиты регенерация stamina отключается.
- Dodge использует отдельную серверную проверку и cooldown.

Каждый уровень — собственный EnumHelper ToolMaterial DarkBlades с отдельной прочностью, скоростью, базовым уроном и уровнем добычи. ItemSword остаётся только технической основой удара и предметного поведения; баланс не наследуется от ванильных WOOD/STONE/IRON/DIAMOND.