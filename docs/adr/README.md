# Architecture Decision Records

These records capture **why** Nightborn is built the way it is. They are not specifications: what the mod does lives in [`../prd.md`](../prd.md), and the acceptance criteria for a specific piece of work live on the issue that owns it.

A record is historical. When a decision changes, add a new record superseding the old one rather than editing it, so the reasoning behind the original choice is not lost.

The engineering standards for every mod in this family are the [shared mod standards](https://github.com/grabartley/grabartley-plugins/blob/main/plugins/minecraft-modding/standards.md).

| Record | Decision |
|---|---|
| [0001](0001-a-linter-forbids-comments-rather-than-a-formatter-stripping-them.md) | A linter forbids comments rather than a formatter stripping them |
| [0002](0002-player-state-lives-in-fabric-attachments.md) | Player state lives in Fabric attachments |
| [0003](0003-animated-furniture-is-one-geckolib-block-entity-driven-by-a-block-state.md) | Animated furniture is one GeckoLib block entity driven by a block state |
| [0004](0004-every-setting-is-declared-once.md) | Every setting is declared once |
| [0005](0005-blood-replaces-the-hunger-tick-for-vampires.md) | Blood replaces the hunger tick for vampires |
| [0006](0006-feeding-rides-vanillas-held-use-packets.md) | Feeding rides vanilla's held-use packets |
| [0007](0007-turning-happens-where-the-player-stands.md) | Turning happens where the player stands |
| [0008](0008-vampire-rules-apply-to-any-vampire-entity.md) | Vampire rules apply to any vampire entity |
| [0009](0009-skills-are-data-in-synced-registries.md) | Skills are data in synced registries |
| [0010](0010-coffins-are-vanilla-beds-drawn-with-vanilla-wood.md) | Coffins are vanilla beds drawn with vanilla wood |
| [0011](0011-vampire-structures-share-one-structure-type.md) | Vampire structures share one structure type |
| [0012](0012-wards-are-found-near-vampires-and-indexed-on-block-change.md) | Wards are found near vampires and indexed on block change |
| [0013](0013-players-play-the-vampire-rigs-clips.md) | Players play the vampire rig's clips |
| [0014](0014-coffins-are-geckolib-models-with-a-texture-per-material.md) | Coffins are GeckoLib models with a texture per material |
| [0015](0015-placed-blood-follows-the-gore-option-on-each-client.md) | Placed blood follows the gore option on each client |
| [0016](0016-coffin-owners-live-in-one-server-wide-record.md) | Coffin owners live in one server-wide record |
| [0017](0017-hunter-camps-are-generated-templates-and-contracts-are-items.md) | Hunter camps are generated templates and contracts are items |
| [0018](0018-mobs-choose-powers-through-one-brain-that-scores-uses-from-data.md) | Mobs choose powers through one brain that scores uses from data |
| [0019](0019-lectern-books-are-a-structure-processor-over-tagged-books.md) | Lectern books are a structure processor over tagged books |
| [0020](0020-lost-limbs-are-decided-once-on-the-server-and-kept-in-one-attachment.md) | Lost limbs are decided once on the server and kept in one attachment |
| [0021](0021-mobs-help-allies-from-one-shared-look-around.md) | Mobs help allies from one shared look around |
| [0022](0022-mobs-think-outside-a-fight-from-the-route-they-already-walk.md) | Mobs think outside a fight from the route they already walk |
| [0023](0023-built-in-mob-actions-are-scored-beside-powers-from-data.md) | Built-in mob actions are scored beside powers from data |
| [0024](0024-a-moment-plays-from-a-script-in-data.md) | A moment plays from a script in data |
| [0025](0025-mobs-leave-a-fight-to-recover-and-return.md) | Mobs leave a fight to recover and return |
| [0026](0026-guns-run-on-the-shared-guns-module.md) | Guns run on the shared guns module |
