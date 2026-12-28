# Art pass — ревью и откат текстур

Здесь лежат материалы art-pass’а (A1): черновики, решения и старые версии текстур для отката.
Галерея первого пакета — [`index.html`](index.html) (открывается в браузере, самодостаточная).

## Пакет 1 — растения и блоки мира (внесён в игру)

**Принято и заменено в `src/main/resources/assets/fablemech/textures/block/` (20 текстур):**

- Светоцвет: `glowbloom_stage0..3.png`
- Пепельная лилия: `ash_lily_stage0..3.png`
- Колокольчик-резонатор: `chimebell_stage0..3.png`
- Турбинный тюльпан: `turbine_tulip_stage0..3.png`
- Сердечный цветок: `heart_flower_lit.png`, `heart_flower_dormant.png`
- Металлы: `zinc_block.png`, `raw_zinc_block.png`

**Старые версии этих 20 текстур сохранены для отката:**
`docs/art_review/rollback/batch1/block/<имя>.png`

Как откатить одну текстуру или весь пакет (PowerShell из корня проекта):

```powershell
# одну текстуру (пример — колокольчик)
Copy-Item docs\art_review\rollback\batch1\block\chimebell_stage3.png src\main\resources\assets\fablemech\textures\block\chimebell_stage3.png -Force

# весь пакет 1
Copy-Item docs\art_review\rollback\batch1\block\*.png src\main\resources\assets\fablemech\textures\block\ -Force
```

**Не принято / отложено:**

- Звёздное древо (`starwood_sapling`, `starwood_log`, `starwood_log_top`, `starwood_planks`, `starwood_leaves`) — старые текстуры оставлены; ждём референс для полной переработки.
- Латунный блок (`brass_block`) — оба варианта (старый и предложенный) не подошли; старый оставлен, новый вариант отклонён.
- Машины и предметы — обсуждение вернёмся позже (пакеты 2 и 3).

Черновики пакета 1 (включая отклонённые) лежат в `docs/art_review/proposed/batch1/`.
