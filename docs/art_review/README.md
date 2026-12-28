# Art pass — ревью и откат текстур

Здесь лежат материалы art-pass’а (A1): черновики, решения и старые версии текстур для отката.
Галереи для ревью (самодостаточные, открываются в браузере):

- [`index.html`](index.html) — пакет 1: растения и блоки мира;
- [`starwood.html`](starwood.html) — Звёздное древо по референсам (два направления листвы + общая древесина);
- [`proposed/cables_pipes_vines/index.html`](proposed/cables_pipes_vines/index.html) — примеры до внедрения: Медная жила и Ростовая труба по принципу IC2-кабеля, Светолиана-провода как в Immersive Engineering, макет новой механики Ростовой трубы (режимы концов + отдельный фильтр);
- [`proposed/lightvine_anchor/index.html`](proposed/lightvine_anchor/index.html) — крепление Светолианы в виде обычного сказочного гриба (внесено в игру): красная шляпка с кремовыми пятнами, светящиеся пластинки, капля Сияния;
- [`proposed/machines_redesign/index.html`](proposed/machines_redesign/index.html) — редизайн функциональных блоков машин: 3 направления стиля (технология + магия, лианы, явная лицевая сторона) и 2 варианта «настоящих мельниц» для Ветряка и Мельницы-тюльпана (примеры для выбора, в игру не внесено);
- [`proposed/mills_rotors/index.html`](proposed/mills_rotors/index.html) — варианты роторных Ветряка и Мельницы-тюльпана в стиле A «Живой звёздный механикум»: ножка + медный разъём + крутящийся ротор (3 варианта для каждого, в игру не внесено).

## Пакет 1 — растения и блоки мира (внесён в игру)

**Принято и заменено в `src/main/resources/assets/fablemech/textures/block/` (20 текстур):**

- Светоцвет: `glowbloom_stage0..3.png`
- Пепельная лилия: `ash_lily_stage0..3.png`
- Колокольчик-резонатор: `chimebell_stage0..3.png`
- Турбинный тюльпан: `turbine_tulip_stage0..3.png`
- Сердечный цветок: `heart_flower_lit.png`, `heart_flower_dormant.png`
- Металлы: `zinc_block.png`, `raw_zinc_block.png`

**Не принято:** латунный блок (`brass_block`) — оба варианта не подошли, оставлен старый; машины и предметы — обсуждение позже.

## Звёздное древо по референсам (внесено в игру)

Стиль: тёплый янтарный ствол с волнистой резьбой и золотыми прожилками + фиолетовая кристаллическая листва.

**Принято (вариант A «Аметист» + общая древесина), заменено 5 текстур:**

- `starwood_leaves.png` — вариант A (аметистовая кристаллическая листва);
- `starwood_sapling.png` — вариант A (янтарный ствол + фиолетовая кристаллическая крона);
- `starwood_log.png` — янтарный ствол с волнистой резьбой и прожилками;
- `starwood_log_top.png` — янтарные кольца с фиолетовым кристаллическим сердцем;
- `starwood_planks.png` — тёплые янтарные доски с латунными гвоздиками.

**Старые версии всех заменённых текстур (25 шт.: 20 из пакета 1 + 5 звёздного древа) сохранены для отката:**
`docs/art_review/rollback/batch1/block/<имя>.png`

Как откатить одну текстуру или весь пакет (PowerShell из корня проекта):

```powershell
# одну текстуру (пример — колокольчик)
Copy-Item docs\art_review\rollback\batch1\block\chimebell_stage3.png src\main\resources\assets\fablemech\textures\block\chimebell_stage3.png -Force

# всё из rollback/batch1
Copy-Item docs\art_review\rollback\batch1\block\*.png src\main\resources\assets\fablemech\textures\block\ -Force
```

## Отложено на будущие измерения

**Бирюзовое Звёздное древо** (вариант B «Лунный ручей» + старый бирюзовый ствол/спил/доски) сохранено в
`docs/art_review/future/teal_starwood/block/` — пригодится для будущих измерений (например, бирюзового/болотного леса).
В текущих ассетах не используется.

Черновики лежат в `docs/art_review/proposed/` (`batch1/` — пакет 1, `starwood/` — оба варианта древа).

## M11 — блоки для построек и декор леса

Добавлены новые текстуры (не замены старых, поэтому откат не нужен):

- `block/amethyst_shingles.png` — фиолетово-пурпурная черепица (используется блоками `amethyst_shingles`, ступенями и плитой);
- `block/tower_bricks.png` — сине-серые башенные кирпичи (`tower_bricks`, ступени, плита);
- `block/starwood_door_bottom.png`, `block/starwood_door_top.png`, `item/starwood_door.png` — дверь из звёздных досок (верх с арочным окошком-вырезом);
- ступени и плита из звёздных досок используют обновлённую `block/starwood_planks.png`.

Превью новых блоков и изометрические рендеры структур «Башня Звёздного шпиля» и «Хижина травницы» — [`m11_buildings_preview.png`](m11_buildings_preview.png).
