# Run as a player: builds a 3-level showcase south of you, facing north.
# Stand ~10 blocks south of the platform and look north.
function morewolfs_showcase:clear_wolves
fill ~-2 ~-3 ~-2 ~20 ~8 ~10 minecraft:air
# level 1 (front, lowest)
fill ~-1 ~-3 ~5 ~19 ~-2 ~7 minecraft:dirt
fill ~-1 ~-1 ~5 ~19 ~-1 ~7 minecraft:grass_block
# level 2 (middle)
fill ~-1 ~-3 ~2 ~19 ~-1 ~4 minecraft:dirt
fill ~-1 ~0 ~2 ~19 ~0 ~4 minecraft:grass_block
# level 3 (back, highest)
fill ~-1 ~-3 ~-1 ~19 ~0 ~1 minecraft:dirt
fill ~-1 ~1 ~-1 ~19 ~1 ~1 minecraft:grass_block
time set day
weather clear
# level 1: natural spawns
summon minecraft:wolf ~0.5 ~0 ~6.5 {variant:"morewolfs:white_spotted",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"white_spotted"}'}
summon minecraft:wolf ~2.5 ~0 ~6.5 {variant:"morewolfs:mountain",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"mountain"}'}
summon minecraft:wolf ~4.5 ~0 ~6.5 {variant:"morewolfs:golden",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"golden"}'}
summon minecraft:wolf ~6.5 ~0 ~6.5 {variant:"morewolfs:patch",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"patch"}'}
summon minecraft:wolf ~8.5 ~0 ~6.5 {variant:"morewolfs:brown_fluffy",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"brown_fluffy"}'}
summon minecraft:wolf ~10.5 ~0 ~6.5 {variant:"morewolfs:white_fluffy",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"white_fluffy"}'}
summon minecraft:wolf ~12.5 ~0 ~6.5 {variant:"morewolfs:black_fluffy",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"black_fluffy"}'}
summon minecraft:wolf ~14.5 ~0 ~6.5 {variant:"morewolfs:ginger",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"ginger"}'}
summon minecraft:wolf ~16.5 ~0 ~6.5 {variant:"morewolfs:tricolor",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"tricolor"}'}
# level 2: first-generation crossbreeds
summon minecraft:wolf ~4.5 ~1 ~3.5 {variant:"morewolfs:hunter",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"hunter"}'}
summon minecraft:wolf ~6.5 ~1 ~3.5 {variant:"morewolfs:golden_fluffy",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"golden_fluffy"}'}
summon minecraft:wolf ~8.5 ~1 ~3.5 {variant:"morewolfs:black_coat",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"black_coat"}'}
summon minecraft:wolf ~10.5 ~1 ~3.5 {variant:"morewolfs:gray_coat",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"gray_coat"}'}
summon minecraft:wolf ~12.5 ~1 ~3.5 {variant:"morewolfs:brown_coat",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"brown_coat"}'}
# level 3: splash crossbreeds and silkies (rarest)
summon minecraft:wolf ~1.5 ~2 ~0.5 {variant:"morewolfs:black_brown_splash",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"black_brown_splash"}'}
summon minecraft:wolf ~3.5 ~2 ~0.5 {variant:"morewolfs:black_white_splash",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"black_white_splash"}'}
summon minecraft:wolf ~5.5 ~2 ~0.5 {variant:"morewolfs:white_brown_splash",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"white_brown_splash"}'}
summon minecraft:wolf ~7.5 ~2 ~0.5 {variant:"morewolfs:white_gray_splash",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"white_gray_splash"}'}
summon minecraft:wolf ~9.5 ~2 ~0.5 {variant:"morewolfs:white_black_splash",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"white_black_splash"}'}
summon minecraft:wolf ~11.5 ~2 ~0.5 {variant:"morewolfs:red_silky",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"red_silky"}'}
summon minecraft:wolf ~13.5 ~2 ~0.5 {variant:"morewolfs:golden_silky",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"golden_silky"}'}
summon minecraft:wolf ~15.5 ~2 ~0.5 {variant:"morewolfs:black_silky",Rotation:[0f,0f],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Tags:["mw_showcase"],CustomName:'{"text":"black_silky"}'}
