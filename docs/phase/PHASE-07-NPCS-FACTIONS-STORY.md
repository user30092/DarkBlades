# Phase 07 — NPCs, Factions & Story

**Цель:** сделать мир населённым и раскрывать его историю через персонажей, места и последствия решений.

## NPC и роли
Торговцы, кузнецы, алхимики, стражники, охотники, исследователи, служители орденов, наёмники и сюжетные персонажи. NPC получают ограниченное расписание, реакции на угрозы и безопасное поведение при выгрузке чанка.

## Базовая внешность и модель
- На первом этапе используется стандартная модель игрока Minecraft (Steve/ModelPlayer) и базовый скин Стива.
- Отдельный humanoid-скелет и индивидуальные скины сейчас не создаются.
- Роли различаются профессией, именем, экипировкой и предметами в руках.
- Нечеловеческие существа сохраняют собственные модели.

## Диалоги, задания и фракции
Диалоги должны поддерживать условия и ветвление. Квесты имеют стабильные ID, серверное состояние, цели и защиту уникальных наград от повторного получения. Репутация хранится отдельно по фракциям: Орден Пепла, Чёрные кузнецы, Последние люди, Культ Бездны и Стражи Древних. Отношения и конфликты должны быть объяснимыми.

## Поселения и сюжет
Поселения содержат жителей и точки интереса, локальные события и возможность восстановления. История раскрывается через окружение, записки, книги, диалоги, артефакты и необязательных боссов без жёсткого линейного порядка.

## Реализованный фундамент (код, runtime-проверка отложена)
- Сохраняемый EntitySettlementNPC с ролями Survivor/Trader, Blacksmith и Ash Keeper.
- SettlementProfession использует стабильные числовые ID в NBT.
- Все роли используют ModelPlayer и стандартную текстуру Steve.
- Серверное взаимодействие: обычное использование предлагает профессиональный обмен, приседание открывает соответствующее задание.
- Выживший обменивает 2 куска мяса падальщика на полевой паёк; кузнец — 4 железных слитка на ржавый меч; хранитель — Пепельное ядро на очищающий тоник.
- Обмен выполняется только на сервере, проверяет и списывает предметы из инвентаря, выдаёт награду или выбрасывает её рядом при полном инвентаре.
- dark:settlement_npc зарегистрирован с яйцом призыва для ручного размещения.
- Автоматический спавн в поселениях отложен до готовности системы безопасного размещения жителей.
- Репутация пяти фракций хранится в PlayerData, сохраняется в NBT и переносится при Clone/смерти; диапазон от -100 до +100.
- Успешная сделка повышает репутацию соответствующей фракции на 2.
- Репутация преобразуется в пять уровней отношений: враждебность (-100…-50), неприязнь (-49…-20), нейтралитет (-19…24), дружелюбие (25…59), союз (60…100).
- Враждебные NPC отказываются от торговли и новых заданий; неприязнь повышает цену обмена на один предмет; дружелюбие снижает цену на один, союз — на два (минимум один предмет).
- Журнал «Летопись» показывает название уровня отношений для каждой фракции.
- Существуют три серверных задания с постоянными ID и состояниями 0/1/2:
  - **Last Rations / Последние припасы** — Выживший просит 8 кусков мяса падальщика; награда — 4 полевых пайка и +8 репутации Последним людям.
  - **Tempered Edge / Закалённое лезвие** — Кузнец просит 6 кусков пепельной руды; награда — 2 Тёмных сплава и +8 репутации Чёрным кузнецам.
  - **Ashen Remnants / Пепельные останки** — Хранитель пепла просит 3 Пепельных ядра; награда — Пепельный оберег и +8 репутации Ордена Пепла.
- Проверка требований, списание предметов, фиксация завершения и выдача наград происходят на сервере. Награды можно получить только один раз; при заполненном инвентаре предмет выбрасывается рядом с игроком.
- Журнал «Летопись» отображает состояния всех трёх заданий и репутацию фракций.
- Добавлена система подношений: при взаимодействии крадучись можно передать Выжившему полевой паёк (+2 Последним людям), Кузнецу Тёмный сплав (+3 Чёрным кузнецам), Хранителю пепла очищающий тоник (+2 Ордену Пепла).
- Ограничение против фарма: каждая фракция принимает не более одного подношения от игрока за игровой день. День и маска уже полученных подношений сохраняются в PlayerData (версия 6); при максимальной репутации предмет не расходуется.
- Подношения доступны даже при враждебной репутации, предоставляя медленный путь к восстановлению отношений.
- Пакет PlayerDataSync передаёт все три состояния заданий клиенту; сами состояния остаются в сохраняемом PlayerData NBT.

## Критерии приёмки
- NPC сохраняются без дублирования.
- Диалоги и задания работают в multiplayer с серверной проверкой.
- Репутация сохраняется, синхронизируется и влияет на реакции.
- Уникальные награды защищены от повторного получения.
- Журнал заданий восстанавливает состояние после перезахода.

### Hamlet survivors
- A generated hamlet has a 38% chance to contain one persistent survivor NPC.
- The survivor receives one of the existing Trader, Blacksmith, or Ash Keeper professions and uses the shared Steve player-like model.
- Empty hamlets remain common; survivors are not inserted into every structure.

### Cult of the Void and Ancient Guardians — first active content
- Added two settlement professions: Void Acolyte (ID 3) and Ancient Sentinel (ID 4). Existing profession IDs 0–2 are unchanged.
- Hamlet profession selection now naturally includes both new roles because it selects from the profession enum; the existing 38% resident chance and empty-hamlet frequency are unchanged.
- Normal interaction presents reputation-sensitive dialogue for all five standing bands. Sneak interaction starts, advances or turns in the profession's contract.
- **Void Pilgrimage** has two server-validated delivery stages: 3 Gloom Shards, then 2 Ashen Cores. Reward: 2 Cleansing Tonics and +12 Cult of the Void reputation.
- **Oath of Stone** has two server-validated delivery stages: 4 Frost Crystals, then 2 Dark Alloy. Reward: 1 Ancient Seal and +12 Ancient Guardians reputation.
- Quest states 0/1/2/3 are persisted in PlayerData. The original three one-stage contracts retain their existing 0/1/2 semantics; their old saves are not reinterpreted.
- Player-data sync and the Chronicle journal now include both new contracts and distinguish their second stage from completion.
- Both faction chains reject hostile standing, validate and remove each stage's materials on the server, and award the final reward only once.


### Faction rivalry consequences
- Added a centralized, deterministic faction rivalry matrix: Order of Ash vs Cult of the Void, and Cult of the Void vs Ancient Guardians.
- Effective NPC standing now considers rival reputation without changing the player's persisted raw reputation: Friendly rivals impose one tier of diplomatic pressure, Allied rivals impose two, and Hostile rivals grant one tier of relief.
- Rival pressure stacks and is clamped to the five standing tiers. NPC hostility, quest access, barter prices and reputation-sensitive dialogue use the effective standing.
- The Chronicle continues to show raw reputation alongside the derived effective standing, so players can distinguish their actual record from diplomatic consequences.


### Branching NPC dialogue foundation
- Added a non-pausing client dialogue screen with localized NPC name, opening line and contextual response buttons.
- Right-click opens the dialogue for all five settlement professions. Sneak-use with a valid profession offering retains the existing daily donation behavior.
- Choices include asking about the region, profession-specific undertakings and trade where the profession supports it.
- An additional insight choice appears only when Intellect or Willpower is at least 3. The server repeats this condition check when handling the response.
- Hostile effective faction standing removes the undertaking choice; the server also revalidates the current standing and available choice list.
- Quest and trade consequences reuse the existing server-side validation, inventory transactions, one-time reward states and reputation system.
- Added dedicated dialogue-open and dialogue-choice network messages. The server verifies NPC existence, life state, six-block interaction range and current choice availability before applying a choice.
- PlayerData version 7 stores story flags. First-time lore and insight conversations are remembered per profession and receive follow-up responses on later visits.
- Added English and Russian dialogue text and `docs/content/DIALOGUES.md`.
- This is a profession-driven foundation, not yet a full arbitrary dialogue graph. Per-NPC memory, journal entries for discovered lore, branching quest endings and content-defined dialogue graphs remain planned.


### Persistent settlement atlas — first implementation

- Added a world-persistent settlement registry in overworld MapStorage, shared across dimensions.
- DarkBlades hamlets are registered only after successful generation; each receives a deterministic name derived from world seed and center coordinates.
- Server-side proximity discovery runs once per second. Reaching 96 blocks of an uncharted hamlet discovers it and charts already registered settlements within 768 blocks of that hamlet.
- Discovered names and coordinates survive world reloads and are sent to the client only as a server-authored snapshot.
- Press **M** to open the non-pausing parchment-style atlas. It shows the player position, discovered settlement markers and a nearest-first name/coordinate list.
- Client snapshots are restricted to the current dimension, 4096-block radius and 256 nearest entries.
- Current indexing scope is DarkBlades' generated hamlets; vanilla and third-party village structures are not yet indexed.
- Automated NBT persistence, discovery filtering and snapshot-bound tests have been added. Live generation, discovery, restart and multiplayer behavior still require runtime validation.


### Vanilla village atlas integration
- The Settlement Atlas now imports village centers from Minecraft 1.12.2's existing `VillageCollection` on the server.
- Indexing runs at most once per 100 world ticks per dimension/world instance, avoiding a full village-list scan on every player tick.
- Annihilated villages are skipped. Existing DarkBlades hamlets and vanilla villages share the same persistent registry, discovery rules and M-key map.
- Region-aware deterministic name pools distinguish ordinary vanilla villages from ash, frost, marsh and forest settlements.
- Added regression coverage for deterministic naming and region-specific name pools. Dedicated runtime discovery/persistence tests remain outstanding.


### Settlement resident day/night routines
- Generated hamlet residents now persist a home anchor inside the first hut and a clear daytime work point in the central square.
- Residents travel to the work point during the 0–11999 world-time interval and return home during 12000–23999.
- Routine positions are stored in entity NBT; old NPC saves and manually spawned NPCs without anchors retain their existing free-wander behavior.
- Path retries are throttled, and the routine yields to other movement tasks when the resident reaches the current destination.
- Added deterministic schedule boundary tests. Live pathfinding and save/reload behavior still require in-game validation.


### Authored survival food — first decoupling pass
- Added `dark:scavenger_meat`, a stackable food item dropped by Scavengers.
- Added `dark:field_ration`, a stackable food item used by the Survivor.
- Last Rations now requests 8 Scavenger Meat and rewards 4 Field Rations; the existing quest ID and 0/1/2 saved-state semantics are unchanged.
- Survivor trade exchanges 2 Scavenger Meat for 1 Field Ration; the daily offering now accepts Field Ration.
- Abandoned hamlet loot now uses DarkBlades food instead of vanilla bread/wheat/carrot/potato.
- Current item models temporarily reuse vanilla beef/bread textures. Original DarkBlades food textures remain required; see `docs/architecture/VANILLA-DEPENDENCY-AUDIT.md`.

- The Blacksmith's Tempered Edge contract now consumes 6 Ashen Ore Chunks, and the Blacksmith trade exchanges 4 Ashen Ore Chunks for a Rusted Sword; vanilla iron is no longer required by NPC progression.
