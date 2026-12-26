# Оружие

Оружие регистрируется в DarkWeaponItems. Все четыре предмета — ItemDarkWeapon, наследник ItemSword; собственная вкладка DarkBlades.

| Registry ID | Материал-основа | Stamina за атаку | Recovery (ticks) | Guard efficiency |
|---|---:|---:|---:|---:|
| dark:scavenger_knife | WOOD | 7.0 | 8 | 0.30 |
| dark:rusted_sword | STONE | 11.0 | 12 | 0.55 |
| dark:heavy_cleaver | IRON | 17.0 | 18 | 0.42 |
| dark:oathbreaker | DIAMOND | 22.0 | 24 | 0.38 |

## Общая механика
- ЛКМ-атака оплачивается выносливостью и запускает recovery; при недостатке ресурса или активном recovery удар отменяется.
- ПКМ поднимает оружие в защитную стойку (vanilla BLOCK action).
- Защита расходует 1.25 stamina каждые 10 ticks; при нехватке ресурса стойка опускается.
- Во время защиты регенерация stamina отключается.
- Dodge использует отдельную серверную проверку и cooldown.

Значения материала определяют базовые характеристики ItemSword Minecraft; перечисленные выше stamina/recovery/guard — параметры DarkBlades.