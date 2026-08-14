## About
Fabric mod that rotates gravity per-player/per-entity in **Minecraft 1.21.11**. Gravity direction and strength are stored as attributes and can be changed at runtime. Gravity zones apply a per-region directional gravity without touching the persistent attribute.

Unofficial port/fork of [GravityChanger](https://github.com/NightEpiphany/GravityChanger).

## Features
- Per-entity gravity direction (attribute `nr:gravity_direction`, values 0..5 = DOWN, UP, NORTH, SOUTH, WEST, EAST) and strength (`nr:gravity_strength`, default 9.8, range 5..15)
- Gravity zones (`/gravityzone`) with positional, stateless directional gravity
- Rotated camera, rendering, entity animation and physics for non-down gravity
- Falling blocks and fall-dust particles follow zone gravity
- ModMenu + Cloth Config integration

## Commands
Set gravity via the vanilla attribute command:
```
/attribute @p nr:gravity_direction base set <0..5>
/attribute @p nr:gravity_strength base set <5..15>
```
directionValue ref:
> 0 -> DOWN  
> 1 -> UP  
> 2 -> NORTH  
> 3 -> SOUTH  
> 4 -> WEST  
> 5 -> EAST  

Gravity zones (permission level 2):
```
/gravityzone create <name> <direction> <x1> <z1> <x2> <z2> <y> [thickness]
/gravityzone createworld <name> <direction> <y> [thickness]
/gravityzone remove <name>
/gravityzone list
/gravityzone clear
```

## Commands (legacy, removed in this port)
No longer present: `/gravity set_base_direction`, `set_base_strength`, `view`, `reset`, `randomize_base_direction`, `set_relative_base_direction`, `set_dimension_gravity_strength`, `view_dimension_info`.

## License
[MIT](LICENSE)
