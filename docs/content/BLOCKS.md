# Блоки DarkBlades — каталог и план развития

Документ задаёт архитектуру блоков для всей игры, а не только перечень текущих регистраций. Статусы:
- **Реализован** — зарегистрирован в коде, имеет blockstate/model/item model и текстуру.
- **Запланирован** — входит в целевую систему, но пока не должен появляться в мире как готовая механика.
- **Отложен** — требует отдельной механики (дроп, TileEntity, GUI, взаимодействие или worldgen).

## 1. Принципы дизайна

1. У каждого блока есть понятная игровая роль: строительство, добыча, ориентирование, опасность или взаимодействие.
2. Биомные материалы должны визуально и механически отличаться, но не превращаться в десятки бесполезных перекрасок.
3. Одна порода имеет логичную строительную линейку: природный камень → кирпич → потрескавшийся/замшелый вариант → плитка/декоративная деталь.
4. Структуры используют собственные материалы. Ванильные блоки остаются для временных/обычных объектов, но не подменяют фирменную архитектуру.
5. Редкие материалы должны иметь источник, применение и понятную ценность до добавления в игру.
6. Новые блоки должны быть пригодны для выживания: адекватная прочность, добыча, инструмент и отсутствие случайного разрушения мира.
7. Registry ID после релиза не переименовываются без миграции сохранений.

## 2. Реализованные природные блоки

| Registry ID | Биом / слой | Hardness | Resistance | Роль |
|---|---|---:|---:|---|
| dark:dead_soil | Dead Forest, Ancient Thicket | 0.6 | 2.0 | Мёртвая почва |
| dark:marsh_mud | Black Marsh | 0.5 | 1.5 | Влажная болотная поверхность |
| dark:rootbound_soil | Ancient Thicket | 0.7 | 2.5 | Почва, пронизанная древними корнями |
| dark:peat_bricks | Строительный материал | 1.1 | 4.0 | Уплотнённый торф, болотная архитектура |
| dark:marshstone | Black Marsh, пещеры | 1.6 | 7.0 | Плотная болотная порода |
| dark:ashstone | Ashen Wastes | 1.8 | 8.0 | Пористая вулканическая порода |
| dark:froststone | Frostlands | 2.0 | 9.0 | Промерзший минерал |
| dark:darkstone | Cursed Mountains, Dead Forest | 3.0 | 18.0 | Плотная тёмная порода |
| dark:corrupted_stone | Зоны высокой порчи / Trial Grounds | 3.2 | 20.0 | Камень, изменённый порчей |

Все перечисленные блоки зарегистрированы в DarkBlocks и доступны как ItemBlock в строительной вкладке.

## 3. Реализованные строительные семейства

### Ashstone — пепельная архитектура
| Registry ID | Назначение |
|---|---|
| dark:ashstone_bricks | Целый кладочный блок |
| dark:cracked_ashstone_bricks | Разрушенные стены и старые укрепления |

### Darkstone — крепости и суровые горные руины
| Registry ID | Назначение |
|---|---|
| dark:darkstone_bricks | Основная кладка |
| dark:cracked_darkstone_bricks | Изношенные кромки, пол и повреждённые стены |

### Froststone — холодные святилища
| Registry ID | Назначение |
|---|---|
| dark:froststone_bricks | Кладка ледяных святилищ |
| dark:froststone_tiles | Плоский орнаментальный пол |

### Ruin Brick — человеческие руины
| Registry ID | Назначение |
|---|---|
| dark:ruin_brick | Основной кирпич |
| dark:ruin_brick_cracked | Повреждённая кладка |
| dark:ruin_brick_mossy | Заросшая кладка |

### Ancient Stone — древняя цивилизация
| Registry ID | Назначение |
|---|---|
| dark:ancient_stone | Обработанный камень для оснований и колонн |
| dark:ancient_stone_bricks | Монументальная кладка крипт и древних сооружений |
| dark:cracked_ancient_stone | Следы разрушения и старения |

Для всех 15 новых блоков добавлены отдельные 16×16 текстуры, blockstates, block models, item models и локализация. Это первая согласованная палитра; дальнейшая художественная полировка должна сохранить контраст и читаемость на расстоянии.

## 4. Привязка блоков к миру

| Регион / структура | Материалы |
|---|---|
| Dead Forest | Dead Soil, Darkstone, Ruin Brick, Ancient Stone |
| Ancient Thicket | Rootbound Soil, Ancient Stone, Ruin Brick Mossy |
| Black Marsh | Marsh Mud, Marshstone, Peat Bricks |
| Ashen Wastes | Ashstone, Ashstone Bricks |
| Cursed Mountains | Darkstone, Darkstone Bricks, Corrupted Stone |
| Frostlands | Froststone, Froststone Bricks, Froststone Tiles |
| Ruins | Ruin Brick, Cracked Ruin Brick, Mossy Ruin Brick |
| Crypts | Ancient Stone Bricks, Mossy Ruin Brick |
| Fortresses | Ashstone Bricks или Darkstone Bricks по биому |
| Trial Grounds | Darkstone Bricks, Cracked Darkstone Bricks, Corrupted Stone |

Генераторы уже используют соответствующую кладку. Surface strata использует Rootbound Soil в Ancient Thicket и Marshstone в подземной геологии Black Marsh. Ground-cover использует переданный seed Random; генерация не должна зависеть от системного времени.

## 5. Следующие обязательные семейства (план, не реализовано)

### 5.1 Руды и добываемые жилы — Phase 06/09
- Ashen Ore → Ashen Shard: компонент пепельной ковки и устойчивых к жару предметов.
- Frost Crystal Ore → Frost Crystal: холодные инструменты, утепление и морозные реликвии.
- Gloom Ore → Gloom Fragment: редкий материал для защиты от порчи и поздней магии.
- Ancient Deposit → Ancient Alloy fragments: поздняя технологическая ветка.

Руды реализованы с отдельными дропами, Fortune, опытом, уровнями кирки и региональной генерацией. Три сырьевых компонента объединяются в Тёмный сплав; сплав используется в рецепте Клинка Тёмной Кузни. Баланс и фактическую частоту жил проверить на общем этапе валидации.

### 5.2 Древесина и растительность — Phase 02/06
- Deadwood Log / Stripped Deadwood / Deadwood Planks: строительный набор Dead Forest.
- Rootwood Log / Rootwood Planks: редкая древесина Ancient Thicket.
- Marsh Reed, Thorn Bush, Ashen Shrub, Frost Shrub: биомные растения с корректным размещением и дропом.
- Корни, сухие ветви, мох и лианы как декоративные природные блоки.

### 5.3 Функциональные блоки — Phase 06/07
- Field Campfire: тепло, приготовление еды, безопасная точка привала.
- Blacksmith Forge (`dark:dark_forge`): зарегистрированный рабочий блок с полноценным 3×3 crafting-интерфейсом; создаётся из железа, Frost Crystal и Darkstone. На первом этапе использует серверную механику ванильного верстака; специализированные операции закалки, ремонта и улучшения экипировки остаются следующим расширением.
- Alchemy Table: тоники, реагенты и расходники.
- Rune/Relic Workbench: работа с печатями и реликвиями.
- Cleansing Shrine: снижение порчи в обмен на редкие ресурсы или ограниченный заряд.
- Storage: тематические сундуки/контейнеры только при наличии реальной серверной логики.

Функциональные блоки не добавляются как пустые кубы: каждый получает серверную проверку, сохранение состояния, GUI/интерфейс при необходимости и защиту от дублирования предметов.

### 5.4 Опасные и магические блоки — Phase 03/09
- Corruption Vein / Corruption Growth: локальные источники порчи.
- Blighted Soil / Blighted Stone: заражённые поверхности.
- Ashfall Deposit: оседающий пепел в Ashen Wastes.
- Frost Crystal Cluster: природные кристаллические образования.
- Ancient Seal Pedestal: точка для реликвий и сюжетных взаимодействий.

Их появление должно зависеть от региона, погоды и состояния мира, а эффекты — быть предсказуемыми и обратимыми.

### 5.5 Архитектурные формы
После завершения базовых семейств добавить stairs, slabs, walls, pillars, carved/rune variants и декоративные cap-блоки. Формы должны наследовать текстуры семейства, корректно соединяться и иметь согласованные рецепты.

## 6. Что не следует добавлять
- Десятки почти одинаковых камней без отдельной роли.
- Руды без предметов-дропов и применения.
- Функциональные блоки без серверной логики.
- Бесконечные источники ценных ресурсов.
- Блоки, которые дают необратимую порчу или опасный эффект без предупреждения и контрмеры.
- Случайные ванильные материалы в важных фирменных сооружениях, если для них уже существует подходящая палитра DarkBlades.

## 7. Критерии готовности блока
- стабильный Registry ID;
- регистрация Block и ItemBlock;
- blockstate, block model, item model, texture;
- EN/RU локализация;
- определённые hardness/resistance и инструмент добычи;
- понятная роль в мире, строительстве или прогрессии;
- для добываемых ресурсов — корректные drops/Fortune/XP/loot;
- для функциональных блоков — сохранение состояния и серверная авторитетность;
- использование генератором или рецептом там, где это предусмотрено.


## Rootbound building and vegetation
- `dark:rootbound_log`: authored wood trunk block used by generated trees.
- `dark:rootbound_leaves`: cutout foliage with natural decay after the nearby trunk is removed.
- `dark:rootbound_sprout`: native low vegetation used by regional undergrowth generation.
- `dark:rootbound_planks`: starter building/crafting block made from Rootbound Logs.


## Harvest tiers
- Regional base stone (Marshstone, Ashstone, Froststone): pickaxe level 0.
- Darkstone and Darkstone Bricks: pickaxe level 1 (Rootbound tier).
- Corrupted Stone, Ancient Stone, Ancient Stone Bricks and cracked Ancient Stone: pickaxe level 3 (Dark Alloy tier).
