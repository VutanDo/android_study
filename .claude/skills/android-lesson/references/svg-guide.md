# SVG figure guide

Figures are hand-written inline SVG inside `<figure class="diagram">` (offline, crisp, editable). The page background switches between light and dark (`prefers-color-scheme`), while the figure card sits on `--surface`.

## Rules that keep figures readable in both themes
- Boxes use **light pastel fills with a darker stroke**, and text inside boxes is dark `#1d2330`. These read well on both card backgrounds.
- Text placed **directly on the card** (labels, arrows' captions): `fill="currentColor"` (inline SVG inherits the page's text colour, so it flips with the theme) or mid-tone `#8a93a6` for secondary labels. Never a fixed `#1d2330` or white directly on the card — one of the themes makes it invisible.
- Arrows/lines: `#8a93a6`, width 2, with a marker. Give marker ids a per-figure prefix (`f3-arrow`) — ids are global to the page.
- `viewBox` plus a `width`; no fixed height. Keep ≤ 860 wide so it fits `main`.
- `role="img"` and an `aria-label` describing what the figure shows; a `<figcaption><b>Hình N.</b> …</figcaption>` that states the takeaway, numbered 1..N per page.
- `font-family="sans-serif"`, sizes 12–16. Vietnamese diacritics need some vertical room: line spacing ≥ 20px.

## Palette (fill / stroke)
| meaning | fill | stroke |
|---|---|---|
| primary / Android / "đúng" | `#cfe9dc` | `#2e7d5b` |
| info / data / state | `#d6e4fb` | `#2f6fd6` |
| attention / intermediate | `#f8e6c4` | `#b7791f` |
| error / destroyed / "sai" | `#f6d5d0` | `#c0392b` |
| neutral | `#eef0f4` | `#8a93a6` |

## Good figure types
- **Flow / sequence**: state → recomposition → UI → event; lifecycle callbacks on rotation (lanes per actor, time downward).
- **Tree**: composition tree, project folder tree, navigation graph.
- **Before/after**: Modifier order, list with/without key.
- **Annotated mockup**: a phone frame or IDE panel with numbered callouts (label clearly as minh họa if it is not a screenshot).
- **Stack / timeline**: back stack push/pop, coroutine scope lifetimes.

## Snippet
```html
<figure class="diagram">
  <svg viewBox="0 0 640 140" width="640" role="img" aria-label="State thay đổi kích hoạt recomposition">
    <defs><marker id="f1-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto"><path d="M0,0 L10,5 L0,10 z" fill="#8a93a6"/></marker></defs>
    <g font-family="sans-serif" font-size="14" text-anchor="middle">
      <rect x="20" y="40" width="160" height="60" rx="10" fill="#d6e4fb" stroke="#2f6fd6" stroke-width="2"/>
      <text x="100" y="76" fill="#1d2330">State đổi</text>
      <line x1="180" y1="70" x2="300" y2="70" stroke="#8a93a6" stroke-width="2" marker-end="url(#f1-a)"/>
      <text x="240" y="60" font-size="12" fill="#8a93a6">báo cho Compose</text>
      <rect x="300" y="40" width="160" height="60" rx="10" fill="#cfe9dc" stroke="#2e7d5b" stroke-width="2"/>
      <text x="380" y="76" fill="#1d2330">Recomposition</text>
    </g>
  </svg>
  <figcaption><b>Hình 1.</b> Chỉ khi giá trị nằm trong State, Compose mới được báo để vẽ lại.</figcaption>
</figure>
```
