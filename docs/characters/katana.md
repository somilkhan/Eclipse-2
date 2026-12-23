# Katana (id 16, Effects)

Status: 3D rebuild pending.

## What it is
A Japanese sword. Seek bar reference (`SeekBarScenes.KATANA`): the blade is drawn out of its black sheath as
the reel plays (the drawn blade is what you have watched), brass collar, black iron guard, cord-wrapped hilt
over pale ray skin.

## Reference notes
- Mountings (https://en.wikipedia.org/wiki/Japanese_sword_mountings): habaki = wedge-shaped metal collar at
  the blade base; tsuba = hand guard; seppa = washers each side of the tsuba; fuchi = collar between hilt
  and guard; kashira = pommel cap; tsuka = hilt, covered in same (ray skin) and wrapped in tsuka-ito
  (cord) with menuki ornaments under the wrap; saya = lacquered wooden scabbard.
- Hamon = the visible temper line from differential hardening, misty wavy border:
  https://en.wikipedia.org/wiki/Hamon_(swordsmithing)
- Curvature (sori), single edge, spine (mune), point (kissaki): https://en.wikipedia.org/wiki/Katana

## Palette
- Steel `#6B7585` -> `#B2BDC9`, edge `#EDF0F2`
- Brass/gold collar `#D9A847` / `#9E752E`
- Guard iron `#1F1C1F`, wrap dark `#211F33`, ray skin `#EDE6D1`
- Sheath lacquer `#0B0B0E`

## Defining shapes
1. Gently curved single-edge blade with a misty hamon.
2. Oval tsuba with a brass habaki.
3. Diamond-wrapped hilt (ito over same).

## Ring (full)
Now (`ScenesC.KATANA_RING`): the ring is the sword, curved steel blade with wavy temper line, oval guard and
wrapped hilt; every 6 s it slashes a quarter turn and a glint runs down the steel. Rebuild: blade with a real
bevel (shinogi ridge line, polished edge facet), anisotropic glint, hamon in the steel; tsuba and wrap
marched in a small box at the hilt with soft shadow.

## Small ring
Now (`ScenesSmallB.KATANA`): one bold curved blade with oval guard and dark hilt. Rebuild: same, steel
gradient with one specular line, thick outline.

## Chat scene
Now (`ScenesC.KATANA_CHAT`): moonlit bamboo grove, stalks sway at the sides, leaves drift, once a minute a
silver slash flashes across the sky. Rebuild: bamboo as lit cylinders with nodes and moon rim, mist depth.

## Own effects
- Ring: the ring is the sword: steel blade, temper line, guard
- Chat background: moonlit bamboo grove with drifting leaves
- Like: the blade flashes, the heart bursts into cherry petals and steel glints
- Typing dots: a petal, a glint and a red petal hop
- Story bar: a petal rides the tip, glints and petals drift behind
- Pull to refresh: petals and glints swirl round the blade

## Do not
- No blood, no famous named swords, no anime swords (Zangetsu, etc.), no samurai figure, no clan crests
  (mon) on the tsuba.
