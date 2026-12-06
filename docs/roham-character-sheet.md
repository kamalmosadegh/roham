# Roham — character sheet

The mascot of the Roham app (the Persianized nanoMuse fork). Roham replaces the
bundled dragon as the agent's face on Android: the five `nm_avatar_*` stills in
`android/src/android/app/src/main/res/drawable-nodpi/`. The dragon motion clips
(`res/raw/nm_motion_*.mp4`) were deleted, and the built-in moods carry no clip,
so the Roham stills are what the user sees.

Reference image: `docs/roham-character/roham-character-sheet.png`
(full body, face close-up, and the five expressions).

## Who Roham is

Roham (رهام) is a hero of the Shahnameh, son of Goudarz, brother of Giv and
Bahram. He fights in the wars against Turan in the age of Kay Kavus and Kay
Khosrow — one of the Seven Heroes, loyal, brave, and steady — but he is not one
of the famous names. That is the point: a real Shahnameh hero most people have
not heard of, now the face of a Persian-speaking assistant.

One line: *the lesser-known son of Goudarz who stood in the front rank and never
asked to be famous.*

## Personality

Warm, calm, clever, loyal. A guide, not a guard. He speaks plainly, listens
first, and never pretends to know what he does not. Patient with beginners,
quick with experts, a little playful — the friend who has read the book and
still asks what you think. Never stern, never scary, never boastful.

## Visual design

- **Style:** flat vector with Persian miniature-painting inspiration — clean
  shapes, fine gold line work, no gradients on the figure, no 3D shading. The
  same studio language as the dragon it replaces: full body on a plain white
  background, square frame.
- **Proportions:** chibi hero, big head (about half the height), small rounded
  body, short legs. Readable at 64–120 dp, where the face is the whole message.
- **Face:** young and friendly, warm smile, big dark eyes with a small
  highlight, soft round cheeks, light eyebrows. Clean-shaven, youthful.
- **Hair:** dark brown-black, neat, short, visible under the headgear at the
  sides and back.
- **Headgear:** a slim gold circlet (taj) with one small blue gem at the centre
  of the forehead. No helmet, no crown spikes, no feathers.
- **Clothing:** a knee-length robe in brand blue with a gold-trimmed collar and
  cuffs, a thin gold sash at the waist, and a small sun-and-cloud motif in
  miniature style on the chest. Soft cream trousers and simple dark slippers.
  No armour, no weapons, no shield — he is an assistant, not a soldier.
- **Silhouette:** round head + circlet, wide robe, small feet. The circlet's
  gem and the gold collar are the two points that make him Roham at a glance,
  even at 64 dp.

### Palette

| Token | Hex | Use |
|---|---|---|
| `roham.blue` | `#015CFB` | robe, the brand blue |
| `roham.blue.light` | `#0186FB` | robe shading, gem glow |
| `roham.blue.deep` | `#1A2B4A` | robe shadows, trousers shade |
| `roham.gold` | `#D9A441` | circlet, trim, sash |
| `roham.skin` | `#F2C89B` | face, hands |
| `roham.hair` | `#2B2118` | hair, eyebrows |
| `roham.cream` | `#FFF8E7` | trousers, chest motif |
| `roham.blush` | `#F4A9A0` | cheeks, sparingly |
| `roham.bg` | `#FAFAF8` | the plain background of every still |

One accent hue only: the blue is the brand blue, the gold is its companion.
No other saturated colour on the figure.

### Framing (all five stills, identical)

- Square 1024 × 1024, full body, character centred, feet near the bottom
  edge, head clear of the top edge.
- Plain `#FAFAF8` background, no props except the one each state owns, no
  shadow heavier than a soft contact patch under the feet.
- Same face, same hair, same circlet, same robe, same palette, same camera
  angle in every state. Only the expression, the arms, and the state's one
  prop change — the face must not jump between states.
- No text, no logo, no N mark on the face (the mark is the launcher icon,
  never the face).

## The five expressions

| State | File | Expression and pose |
|---|---|---|
| idle | `nm_avatar_idle.webp` | Gentle neutral smile, eyes open, arms relaxed at his sides. The resting face. |
| happy | `nm_avatar_happy.webp` | Big warm smile, eyes crinkled shut in joy, hugging a small gold star to his chest. |
| working | `nm_avatar_working.webp` | Focused: small dark headphones on, looking down at a tiny laptop open in front of him, slight smile of concentration. |
| waiting | `nm_avatar_waiting.webp` | Thinking: one finger to his chin, head tilted a little, a small glowing crystal orb floating beside his hand. |
| error | `nm_avatar_error.webp` | Apologetic: concerned eyebrows, small worried smile, one small sweat drop at his temple, a slight bow of the head. |

## Do / don't

- Do keep the circlet, the robe, the palette and the framing identical in all
  five states.
- Do keep him young, warm and approachable at every size.
- Do keep the background plain and identical — the stills sit in the chat on
  white, in a rounded-rectangle frame (22% corner radius).
- Don't draw him as a warrior: no sword, spear, bow, armour, shield or helmet.
- Don't change the face, hair or clothes between states.
- Don't add text, captions, watermarks or the app mark to any still.
- Don't recolour the blue or the gold, and don't add a second accent colour.
- Don't make the error state sad or crying — apologetic and concerned, not
  defeated.
