# Stretchy label (id 18, Effects)

Status: 3D rebuild pending.

## What it is
An effect. Seek bar reference (`SeekBarScenes.STRETCH`): a soft coral label with the percentage; held, a
second one is pulled out of it like dough (SeekBarGpu draws the numbers).

## Reference notes
Invented. Rubber/elastic motion = damped spring: https://en.wikipedia.org/wiki/Damping

## Palette
- Coral `#ED6B52` / `#ED3D6B` (seek bar)
- Dark coral `#B2382B`, shadow `#47120D`
- Highlight `#FFCCB8`
- Chat cream `#FAE6D6`

## Defining shapes
1. A thick round rubber band.
2. A V where a fingertip hooks it.
3. Damped wobble running off.

## Ring (full)
Now (`ScenesC.STRETCH_RING`): a coral rubber band; every 3 s an unseen finger hooks it at a new spot, pulls it
in towards the photo and lets go: it boings, the wobble spreading and dying. Rebuild: the band as a real
round rubber tube (analytic normal, satin specular, soft shadow on the photo edge), the hooked V with
stretch thinning.

## Small ring
Now (`ScenesSmallB.STRETCH`): the coral band hooked by a fingertip, pulled in and let go. Rebuild: same,
with a tube gradient and one highlight line.

## Chat scene
Now (`ScenesC.STRETCH_CHAT`): an elastic grid of soft coral lines on cream, slowly breathing; every 30 s
something drops near an edge and the grid boings out in rings. Rebuild: grid as raised soft cords with
shading, the dropped thing a small 3D ball.

## Do not
- No hands (keep the finger unseen), no brand rubber-band/eraser looks.
