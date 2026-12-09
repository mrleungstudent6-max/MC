# convert_data

`convert.py <data_dir>` rewrites upstream 1.21.1/NeoForge Farmer's Delight data to MC 26.4 + Fabric formats (run once on pristine upstream data; it was already applied to src/main/resources/data). `validate.py [data_dir]` runs structural checks (loot conditions/modifiers, ingredient forms, advancement keys, worldgen feature format, no `neoforge:`).

Main transforms: loot `condition`->`type`, `conditions`/`functions` lists -> single `condition`/`modifier`, `block_state_property`->`match_block`, entity predicate keys namespaced, ingredients -> plain id / `#tag` / id list / `fabric:any|difference`, `item_ability` -> tags, `neoforge:conditions` -> `fabric:load_conditions`, advancement `recipe`->`recipes`, background path, worldgen `configured_feature`->`feature` flattened (no `config`, `simple_state_provider`->`{id,properties}`).
