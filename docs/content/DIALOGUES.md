# NPC Dialogue System

## Goals
The dialogue layer separates presentation from authoritative gameplay. Client screens display localized text and choices; the server reconstructs the available choices and validates every request before applying a consequence.

## Current implementation
- Right-clicking a settlement NPC opens a non-pausing dialogue screen.
- The screen presents the NPC's localized name, an introductory line and contextual response options.
- All five professions are supported: Trader, Blacksmith, Ash Keeper, Void Acolyte and Ancient Sentinel.
- Common choices include asking about the region, discussing the profession's undertaking and (where supported) trading.
- The insight response is conditionally offered when Intellect or Willpower is at least 3. The server checks the requirement again when the choice is submitted.
- Hostile faction standing removes the quest/undertaking response from the available list. The server independently rechecks standing and quest eligibility.
- Existing one-stage and multi-stage quests are invoked through the dialogue option. Existing item checks, item removal, reward delivery and reputation changes remain server-side.
- The server checks that the NPC still exists, is alive and is within six blocks before accepting a choice. It rebuilds the choice list, so a modified client cannot select a hidden option by index.
- Player story flags are stored in the PlayerData capability (data version 7). The first lore conversation and first insight conversation are remembered per profession; later conversations use follow-up text.
- The dialogue protocol uses dedicated server-to-client open and client-to-server choice messages.
- NPC dialogue openings are spoken through Minecraft 1.12.2's built-in `NarratorChatListener`; DarkBlades does not bundle MaryTTS or contact a cloud speech service.
- Narration is client-side and optional. It follows the game's narrator availability/mode and can be disabled with `enableNpcNarration=false` in the DarkBlades configuration.
- The opening NPC name and introductory line are spoken once when the dialogue screen is opened. Existing server-side response messages continue through Minecraft's normal system-chat path.
- The narrator voice and language are provided by the host system's speech backend; DarkBlades does not select a Google voice or guarantee a particular voice.
- If narration is silent, enable Minecraft's narrator (Ctrl+B in Java Edition) and confirm that the operating system has a working speech backend. Linux installations may require Flite.

## Extension contract
Future dialogue content should be represented as stable dialogue IDs and choice IDs rather than relying on translated strings as identifiers. Conditions should be evaluated on the server and may inspect faction standing, attributes, quest states, story flags, inventory and world state. Consequences should be expressed as validated actions: set a story flag, start/advance a quest, adjust reputation, unlock a service, or deliver a reward. Client-provided text, item counts and reward definitions must never be trusted.

## Current limitations
- The current content registry is intentionally small and profession-driven; it is not yet a general data-pack dialogue authoring system.
- Choices are linear response actions, not yet a graph with arbitrary branching nodes and multiple endings.
- NPC memory is currently player-wide per profession, not per individual NPC identity.
- Journal presentation of discovered dialogue memories and major decisions remains a follow-up task.
- Runtime/build validation has not yet been run for this implementation batch.
