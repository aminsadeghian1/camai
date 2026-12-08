# CAMAI Design Language and UI/UX Reference

**Evergreen Glass — Premium Dark, Photography-First**

| Field | Value |
|---|---|
| Document | `mobile/android/DESIGN.md` |
| Version | 1.0 |
| Date | 2026-11-14 |
| Status | **APPROVED — sole Android visual authority.** Owner decision, 2026-11-14. |
| Supersedes | `mobile/android/DESIGN_SYSTEM.md` v1.3 (removed 2026-11-14). |
| Visual reference | `mobile/android/ignoreAssets/sample.jpg` — 736 × 1308, four-screen "Leafora" concept. |
| Source of product truth | `docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md` |
| Android implementation rules | `mobile/android/AGENTS.md`, repository-root `AGENTS.md` |
| Scope | Visual language, tokens, components, screens, motion, accessibility, and implementation guidance for the native Android client. |
| Nature | Documentation only. It does not implement screens, change Kotlin or Gradle files, alter resources, add dependencies, or modify the backend. |

This document replaces `DESIGN_SYSTEM.md` completely. Where the two disagree,
this document wins. Product behavior, API contracts, data ownership, and
security still come from the master specification and the `AGENTS.md` files.

---

## 0. How to use this document

### 0.1 Authority order

1. An explicit instruction from the human partner.
2. Repository-root `AGENTS.md` and `mobile/android/AGENTS.md` for cross-project
   and Android engineering rules.
3. The master specification for product behavior, terminology, and contracts.
4. **`DESIGN.md` (this document) for visual language, tokens, components, and
   screen appearance.**
5. Installed design skills, which are advisory only.

If a design skill recommends Material You dynamic color, a different palette, a
different type system, or a different visual direction, this document wins.
`ui-ux-pro-max` remains read-only and must never be modified.

### 0.2 Status vocabulary

Every implementation claim in this document uses one of these labels:

| Label | Meaning |
|---|---|
| **Implemented** | Verified present in source on 2026-11-14. |
| **Partial** | Present but incomplete or inconsistent with this document. |
| **Planned** | Specified here; no implementation exists. |
| **Legacy** | Exists in source but is superseded and awaiting a scoped migration. |

### 0.3 Important implementation truth

`core/designsystem` currently implements the **retired amber/ink palette**
(`CamaiInk*`, `CamaiAmber*`, `CamaiTeal*`, `CamaiSlate*`, `CamaiCream*`). The
Evergreen palette defined here is the **target authority**, not a claim that it
is already coded. Section 17 records the exact gap and the migration order.
Do not describe the Evergreen tokens as implemented until a scoped migration
task lands with tests.

### 0.4 What this document is for

- Designers: the single reference for color, type, spacing, shape, glass,
  components, screens, motion, and content.
- Android engineers: the contract that `core/designsystem` must express as
  Compose tokens and reusable composables.
- Reviewers: the checklist for visual QA and accessibility sign-off.
- Product: an honest map from each mockup pattern to a real CAMAI surface.

---

## 1. Design language

### 1.1 Name and concept

The design language is **Evergreen Glass**: a nocturnal botanical darkroom for
learning photography.

The interface is a deep, low-noise forest of surfaces. The photograph — a
camera preview, a lesson image, a submitted frame, a critique crop — is the
brightest and most important object on screen. A sage-lime accent behaves like
a safelight: it marks the single action or state that matters. Frosted glass is
used sparingly, only where something must float above photography or chrome.
Editorial serif type gives titles a printed, gallery-like confidence; a precise
sans-serif carries everything functional.

Evergreen is a growth metaphor that fits a learning product, but it is never
literal. There are no leaves, vines, plant illustrations, or botanical
ornaments in the UI. The reference mockup is a plant shop; CAMAI borrows its
**atmosphere and composition**, not its subject matter.

### 1.2 Why this direction fits CAMAI

| CAMAI need | How Evergreen Glass answers |
|---|---|
| Photography is the product | Full-bleed media leads; chrome recedes into forest tones. |
| Calm, focused learning | Low-noise dark surfaces, one accent, generous spacing. |
| Premium without neon | Depth comes from glass, hairline borders, and soft shadow — not glow. |
| Growth and progress | Sage and lime read as living, natural progress rather than gamified neon. |
| A tool, not a toy | Editorial serif titles plus utilitarian sans body; no mascots, no 3D blobs. |
| Trust in AI critique | Honest surfaces, explicit confidence labels, no decorative data. |

### 1.3 Design principles

1. **The photograph is the interface.** Media is the hero; UI is the frame.
2. **One lit action per screen.** A single lime action owns the accent. If two
   things compete, one is wrong.
3. **Dark by intent, not inversion.** Dark surfaces are chosen as a palette,
   never generated by flipping the light scheme.
4. **Glass is a layer, not a theme.** Use glass only over photography or chrome,
   never as the default card material.
5. **Editorial display, utilitarian body.** Serif is for titles and wordmarks;
   sans is for reading, labels, data, and controls.
6. **Organic geometry with discipline.** Generous radii and pills feel soft, but
   every radius comes from the scale; no arbitrary one-offs.
7. **Hierarchy through scale and space.** One dominant element per screen; avoid
   walls of equally weighted cards.
8. **Motion explains state.** If it moves, something changed. No ambient motion.
9. **Honest states.** Loading, empty, error, offline, and pending states are
   designed and visible.
10. **Accessible by default.** Contrast, target size, semantics, scaling, and
    reduced motion are part of the design, not an audit afterthought.
11. **Tokens are the only styling API.** No hardcoded colors, radii, spacing,
    durations, or type sizes in feature code.
12. **Restraint is the premium signal.** No neon, no 3D objects, no glow, no
    decorative gradient noise, no emoji as icons.

### 1.4 What this direction is not

- Not a plant shop, garden app, or wellness brand.
- Not a Lightroom clone, and not a generic "AI dark app" with purple gradients.
- Not glassmorphism everywhere. A screen with more than two glass layers is
  suspect.
- Not serif body copy. Serif below 22sp is forbidden.
- Not pure black. `#000000` appears only inside camera preview and scrims.
- Not a place for invented statistics, fake EXIF, or placeholder scores.

---

## 2. Reference image analysis

### 2.1 Inspection record

| Item | Detail |
|---|---|
| File | `mobile/android/ignoreAssets/sample.jpg` |
| Dimensions | 736 × 1308 px, RGB |
| Content | Four mobile screens for a botanical commerce concept named "Leafora" |
| Screens | (1) Welcome, (2) Home/shop, (3) Product detail, (4) Cart |
| Analysis method | Opened at full resolution; four screen crops inspected; dominant colors quantized; key element regions sampled; approximate geometry measured against a ~393dp phone reference (≈0.86 px per dp). |
| Precision | Color values are measured medians and are accurate to within JPEG noise. Geometry is approximate and is expressed through the token scale, not copied pixel-for-pixel. |

### 2.2 Screen anatomy

#### Screen 1 — Welcome

- Full-bleed, heavily blurred botanical photograph as the entire background.
- A single, very large frosted-glass panel (radius ≈ 32–36dp) sits centered with
  a 1dp translucent white hairline and a faint inner top highlight.
- A thin-stroke leaf mark in pale lime sits above a large serif wordmark
  ("Leafora") in warm cream.
- A single sage-lime subtitle line, then three short centered lines of body copy
  in soft green-white.
- A full-width pill CTA with a pale lime-to-sage gradient, deep forest label,
  and a trailing arrow. Height ≈ 52dp; horizontal margins inside the panel.
- Three pagination dots below the panel: active dot lime, inactive dots
  translucent gray-green.
- Status bar content is light. There is no app bar and no visible navigation.

**Composition lesson:** one glass object, one photograph, one action, three
text tiers. Nothing else competes.

#### Screen 2 — Home / shop

- Deep forest background (`#20362A` measured) with a subtle vertical gradient.
- Header row: hamburger at leading, centered serif wordmark in cream, cart icon
  at trailing with a small lime count badge.
- Search pill: darker translucent fill, leading magnifier, muted placeholder,
  and a separate circular filter button with a hairline border.
- Hero card (radius ≈ 24dp): photo of a plant on the right, dark green gradient
  scrim on the left carrying a three-line serif headline, two-line body copy,
  and a small lime pill CTA.
- Three progress dots centered beneath the hero; active dot lime.
- Category rail: five rounded-square tiles (≈ 64dp, radius ≈ 18dp). The active
  tile has a forest-to-sage fill, a bright lime icon, a light label, and a soft
  inner highlight. Inactive tiles are dark, hairline-outlined, with outline
  icons and muted labels.
- Section heading ("Best Sellers") in bold sans, with a small "View All →"
  affordance in muted sage on the trailing edge.
- Three-column product cards: rounded ≈ 20dp, very dark green fill, product
  photo, small sans name, price in muted light green, outline heart.
- Floating bottom navigation pill (radius ≈ 28dp, height ≈ 64dp, translucent
  forest fill with blur). Five items with outline icons and small labels; the
  active Home item uses a filled lime icon and lime label.

**Composition lesson:** the top third is a photographic editorial hero, the
middle is a horizontal choice rail, the bottom is a compact product rhythm, and
navigation floats above content.

#### Screen 3 — Product detail

- Full-bleed photograph occupies the top 60% of the screen.
- Three circular glass icon buttons float over the photo: back at leading,
  favorite and share at trailing. Each is ≈ 40dp with a 1dp light hairline.
- A translucent bottom sheet (top radius ≈ 32dp) overlaps the photograph. It
  uses a blurred forest fill, a hairline top edge, and a faint highlight.
- Serif title in cream (≈ 32sp), botanical subtitle in sage, a metadata row with
  an outline star, rating, and a sun icon label.
- Two-line body description in soft gray-green.
- A four-column stat row separated by vertical hairlines: icon, label, and
  value (water, light, humidity, pet friendliness).
- Bottom action row: a large price in cream sans, and a lime gradient pill CTA
  with a trailing icon.
- Small segmented indicator dots sit on the product pot, showing the photo
  gallery position.

**Composition lesson:** the glass sheet is the only chrome over the image. It
groups title, facts, and action into one calm surface with clear internal
dividers.

#### Screen 4 — Multi-item summary (cart)

- Deep forest background with a faint diagonal light falloff.
- Header: circular glass back button at leading, centered serif screen title.
- Three item cards (radius ≈ 20dp): thumbnail left, name and subtitle, price,
  a compact quantity stepper, and a trash outline icon.
- Promo row: pill input with leading tag icon and muted placeholder, plus a
  rounded sage "Apply" button.
- Summary card: three rows (subtotal, shipping, total) with a hairline divider
  before the total; the total row is larger and uses the lime accent.
- Full-width lime-sage gradient checkout pill with dark label and trailing
  arrow.
- A small lock icon and "Secure Checkout" caption centered below.

**Composition lesson:** repeated item rows are quiet and uniform; the only
strong surface is the final action.

### 2.3 Measured palette

Dominant colors sampled from the mockup. These are reference evidence, not
tokens to copy literally; the harmonized primitives are in Section 3.

| Measured hex | Where it appears | Share |
|---|---|---:|
| `#101C1A` | Deepest background, welcome top | 5.2% |
| `#142620` | App background / deep forest | 6.4% |
| `#182C21` | Background variation | 5.6% |
| `#1E3328` | Surface / dark card | 4.6% |
| `#21352A` | Home background | 5.8% |
| `#283E30` | Raised surface | 4.5% |
| `#344737` | Elevated surface / active tile | 3.8% |
| `#5D6E62` | Muted text / borders | 4.4% |
| `#809282` | Secondary text | 4.1% |
| `#98A79B` | Secondary text / outline icon | 5.4% |
| `#C0CEBD` | Soft light text | 2.3% |
| `#B0C29F`–`#CCDAC1` | Primary CTA gradient | element sample |
| `#C7D9A9` | Active icon / accent text | element sample |
| `#F7FDF9` | Wordmark / brightest text | element sample |

The palette is monochromatic green with one warm-neutral cream for type. There
is no second hue competing for attention. That single-hue discipline is the
core of the look.

### 2.4 Adopt, adapt, reject

| Pattern | Decision for CAMAI | Reason |
|---|---|---|
| Full-bleed photographic hero | **Adopt** | Photography is the product. |
| Deep single-hue forest surfaces | **Adopt** | Calm, premium, distinct from generic black apps. |
| Sage-lime accent | **Adopt** | Natural progress and action without neon. |
| Editorial serif for display | **Adopt** | Gallery-like confidence; distinguishes CAMAI from tool-gray competitors. |
| Pill CTAs and generous radii | **Adopt** | Soft, premium, touch-friendly. |
| Labelled five-item bottom navigation | **Adopt** | Clear, standard, and already the CAMAI IA shape. |
| Category/tile rail | **Adopt** | Maps directly to skill areas and learning filters. |
| Glass panels and circular icon buttons | **Adopt with limits** | Only over photography or chrome, always with a scrim behind text, at most two layers. |
| Translucent detail sheet | **Adopt** | Perfect for lesson detail and critique over media. |
| Cart, quantity steppers, promo codes, checkout | **Do not adopt as product** | CAMAI has no commerce. Reuse the item-row, stepper, and summary *anatomy* only for submissions, practice kits, and export selection. |
| Plant names, prices, botanical copy | **Do not copy** | Content is photography learning, not commerce. |
| Serif for every heading and body | **Adapt** | Serif only at display/title sizes; body and data stay sans. |
| Decorative leaves, pot illustrations, product photography | **Do not copy** | Use real CAMAI photography; no botanical ornament. |
| Glass on every card and surface | **Reject** | Kills contrast, hides the image, costs GPU. |
| Soft wellness color casts in text | **Reject** | Text must hit contrast targets. |
| Low-contrast gray-on-green secondary text | **Reject** | Use `Mist300` or brighter for informational text. |

### 2.5 From mockup screens to CAMAI screens

| Mockup screen | CAMAI equivalent | What transfers | What must change |
|---|---|---|---|
| Welcome | Welcome / Auth | Full-bleed image, glass panel, wordmark, single CTA, dots | Product copy, auth actions, legal links, no "Get Started" commerce framing |
| Home / shop | Home dashboard | Header, search, hero, tile rail, section rhythm, bottom nav | "Continue learning" hero, skill areas, recommended lessons, progress |
| Product detail | Lesson detail / practice detail | Photo hero, glass sheet, serif title, metadata, stat row, primary CTA | Lesson title, skill, duration, exercises, resume state |
| Cart | Submission queue / export summary / practice checklist | Item rows, stepper, summary card, final CTA | No prices or checkout; use counts, versions, and confirm actions |

---

## 3. Color system

### 3.1 Color model

Three layers, exactly as in the token architecture:

```text
Primitive tokens     raw Evergreen values, internal to :core:designsystem
        ↓
Semantic tokens      Material 3 roles + CAMAI extended roles
        ↓
Component tokens     private per-component values
```

No feature module defines a hex value. No composable reads a primitive token
directly. Glass and scrim values are semantic tokens too.

### 3.2 Primitive palette

#### Forest — deep green neutral

| Token | Hex | Use |
|---|---|---|
| `Forest950` | `#0A1510` | Deepest chrome, camera letterbox, scrim base |
| `Forest900` | `#101C16` | App background, default surface |
| `Forest850` | `#15241B` | Surface container lowest |
| `Forest800` | `#1A2C21` | Surface container low |
| `Forest750` | `#20362A` | Surface container, standard card |
| `Forest700` | `#263D2F` | Surface container high, inputs |
| `Forest650` | `#2C4536` | Surface container highest, selected rows |
| `Forest600` | `#35503F` | Raised controls, secondary container |
| `Forest550` | `#3F5C49` | Strong divider on raised surface |
| `Forest500` | `#4C6A56` | Strong outline, focus-adjacent border |
| `Forest400` | `#637F6B` | Outline on dark |
| `Forest300` | `#829B88` | Muted icon, disabled foreground |
| `Forest200` | `#A9BCAD` | Decorative text on photo scrim |
| `Forest100` | `#C9D6CB` | Inverse surface support |
| `Forest50` | `#E6EDE7` | Inverse text support |

#### Sage — desaturated green accent

| Token | Hex | Use |
|---|---|---|
| `Sage600` | `#5F7A63` | Deep sage for light-mode fills |
| `Sage500` | `#78956F` | Sage primitive |
| `Sage400` | `#8FA989` | Secondary support |
| `Sage300` | `#A3B79C` | Secondary text and icons on dark |
| `Sage200` | `#C2D1B8` | On secondary container |
| `Sage100` | `#DCE6D5` | Soft sage surface |

#### Lime — primary action accent

| Token | Hex | Use |
|---|---|---|
| `Lime600` | `#8FA36F` | Deep lime for light-mode fill |
| `Lime500` | `#A6B98A` | Gradient start on dark |
| `Lime400` | `#B0C29F` | Primary CTA mid-stop |
| `Lime300` | `#C7D9A9` | Primary text/icon accent on dark |
| `Lime200` | `#D8E8BC` | Primary container, bright accent |
| `Lime100` | `#E9F2D7` | CTA highlight, selected fill |
| `Lime50` | `#F3F8E9` | Lightest accent wash |

#### Cream — warm light neutral

| Token | Hex | Use |
|---|---|---|
| `Cream50` | `#F7F8F0` | Primary text on dark |
| `Cream100` | `#EFF1E7` | Secondary bright text |
| `Cream200` | `#E2E6D9` | Inverse surface support |
| `Cream300` | `#CFD6C7` | Light-mode decoration |

#### Mist — cool green-gray neutral

| Token | Hex | Use |
|---|---|---|
| `Mist600` | `#5F7266` | Light-mode outline |
| `Mist500` | `#6F8275` | Outline, non-text border |
| `Mist400` | `#7E9184` | Disabled text only; not informational |
| `Mist300` | `#9DAFA3` | Secondary text, metadata |
| `Mist200` | `#BAC7BD` | On secondary container |
| `Mist100` | `#D7DFD8` | Soft neutral surface |

#### Eucalyptus — tertiary guidance accent

| Token | Hex | Use |
|---|---|---|
| `Eucalyptus400` | `#6E9B86` | Deep guidance accent |
| `Eucalyptus300` | `#8FB8A4` | Tertiary text/icon on dark |
| `Eucalyptus200` | `#B7D5C6` | On tertiary container |
| `Eucalyptus900` | `#1B3A30` | Tertiary container on dark |

### 3.3 Dark semantic scheme (primary presentation)

| Role | Hex | Key contrast | Usage |
|---|---|---:|---|
| `primary` | `#C7D9A9` | 11.61:1 | Primary accent text/icon, active nav, progress |
| `onPrimary` | `#0A1510` | 12.35:1 on primary | Content on primary fill |
| `primaryContainer` | `#E9F2D7` | — | Selected chips, bright tonal CTA |
| `onPrimaryContainer` | `#101C16` | 15.13:1 | Content on primary container |
| `secondary` | `#A3B79C` | 8.18:1 | Secondary action, supporting accent |
| `onSecondary` | `#0A1510` | 8.70:1 on secondary | Content on secondary |
| `secondaryContainer` | `#35503F` | — | Secondary selection, metadata grouping |
| `onSecondaryContainer` | `#EFF1E7` | 7.76:1 | Content on secondary container |
| `tertiary` | `#8FB8A4` | 7.97:1 | Guidance, learning, AI coaching |
| `onTertiary` | `#0A1F18` | 7.82:1 on tertiary | Content on tertiary |
| `tertiaryContainer` | `#1B3A30` | — | Guidance cards and containers |
| `onTertiaryContainer` | `#B7D5C6` | 7.88:1 | Content on tertiary container |
| `error` | `#FF9A8F` | 8.56:1 | Error text and destructive action |
| `onError` | `#3A0A0A` | 8.37:1 on error | Content on error |
| `errorContainer` | `#4A1D1D` | — | Error banners and validation |
| `onErrorContainer` | `#FFD9D9` | 10.9:1 | Content on error container |
| `background` | `#101C16` | — | App background |
| `onBackground` | `#F7F8F0` | 16.37:1 | Primary text |
| `surface` | `#101C16` | — | Default surface |
| `onSurface` | `#F7F8F0` | 16.37:1 | Primary text and icons |
| `surfaceVariant` | `#263D2F` | — | Alternate surface, input base |
| `onSurfaceVariant` | `#9DAFA3` | 5.51:1 on `#22372C` card | Secondary text, metadata |
| `surfaceTint` | `#C7D9A9` | — | Tonal elevation tint; use sparingly |
| `inverseSurface` | `#F7F8F0` | — | Snackbar/tooltip container |
| `inverseOnSurface` | `#101C16` | — | Content on inverse surface |
| `outline` | `#6F8275` | 4.27:1 | Input border, strong divider (non-text) |
| `outlineVariant` | `#35503F` | 1.98:1 | Decorative hairline only |
| `scrim` | `#000000` at 60% | — | Modal scrim |
| `surfaceContainerLowest` | `#0A1510` | — | Camera chrome, deepest panel |
| `surfaceContainerLow` | `#15241B` | — | Quiet rows and low cards |
| `surfaceContainer` | `#20362A` | — | Standard card and panel |
| `surfaceContainerHigh` | `#263D2F` | — | Inputs, raised cards |
| `surfaceContainerHighest` | `#2C4536` | — | Dialogs, menus, sheets |

### 3.4 Light semantic scheme (secondary presentation)

Light mode preserves the same brand hues in an accessible inversion. It is
supported for OS light settings but is not the primary design target.

| Role | Hex | Key contrast | Usage |
|---|---|---:|---|
| `primary` | `#2F5233` | 7.97:1 on bg; 8.84:1 with white | Primary action fill |
| `onPrimary` | `#FFFFFF` | 8.84:1 | Content on primary |
| `primaryContainer` | `#D7E4C2` | — | Tonal selection |
| `onPrimaryContainer` | `#17301F` | 10.66:1 | Content on primary container |
| `secondary` | `#3F5B3A` | 6.84:1 | Secondary text/action |
| `onSecondary` | `#FFFFFF` | 7.58:1 on secondary | Content on secondary |
| `secondaryContainer` | `#DCE6D5` | — | Secondary selection |
| `onSecondaryContainer` | `#17301F` | 11.04:1 | Content on secondary container |
| `tertiary` | `#2F6152` | 6.41:1 | Guidance and learning |
| `onTertiary` | `#FFFFFF` | 7.11:1 on tertiary | Content on tertiary |
| `tertiaryContainer` | `#CFE8DB` | — | Guidance containers |
| `onTertiaryContainer` | `#0A1F18` | 13.27:1 | Content on tertiary container |
| `error` | `#B3261E` | 5.89:1 | Error |
| `onError` | `#FFFFFF` | 6.54:1 on error | Content on error |
| `errorContainer` | `#FFD9D9` | — | Error banners |
| `onErrorContainer` | `#3A0A0A` | 13.18:1 | Content on error container |
| `background` | `#F2F4EC` | — | App background |
| `onBackground` | `#1A2A20` | 13.56:1 | Primary text |
| `surface` | `#FAFBF6` | — | Default surface |
| `onSurface` | `#1A2A20` | 14.47:1 | Primary text |
| `surfaceVariant` | `#E4E9DC` | — | Alternate surface |
| `onSurfaceVariant` | `#3E5347` | 6.71:1 | Secondary text |
| `outline` | `#6B7F70` | 3.87:1 | Input border (non-text) |
| `outlineVariant` | `#C8D1C3` | 1.42:1 | Decorative divider |
| `surfaceContainerLowest` | `#FFFFFF` | — | Brightest panel |
| `surfaceContainerLow` | `#F7F9F2` | — | Quiet rows |
| `surfaceContainer` | `#EEF1E7` | — | Standard card |
| `surfaceContainerHigh` | `#E4E9DC` | — | Inputs |
| `surfaceContainerHighest` | `#DAE1D2` | — | Dialogs and sheets |

### 3.5 Extended status roles

Material 3 has no success, warning, or info roles. CAMAI defines them
explicitly and always pairs them with an icon or label.

| Role | Dark hex | Key contrast (dark) | Light hex | Key contrast (light) |
|---|---|---:|---|---:|
| `success` | `#9AD6A0` | 10.42:1 | `#1F6B3A` | 5.87:1 |
| `onSuccess` | `#0A2417` | 9.78:1 on success | `#FFFFFF` | — |
| `successContainer` | `#173A26` | — | `#D7F5E3` | — |
| `onSuccessContainer` | `#B8F0D4` | 9.85:1 | `#0C2A20` | 13.2:1 |
| `warning` | `#F2C46B` | 10.74:1 | `#7A4500` | 7.07:1 |
| `onWarning` | `#2A1A00` | 10.34:1 on warning | `#FFFFFF` | — |
| `warningContainer` | `#4A3315` | — | `#FFE2B8` | — |
| `onWarningContainer` | `#FFE7C2` | 9.83:1 | `#2A1A00` | 13.5:1 |
| `info` | `#9CC4E4` | 9.53:1 | `#1F5F9E` | 5.94:1 |
| `onInfo` | `#08243B` | 8.62:1 on info | `#FFFFFF` | — |
| `infoContainer` | `#1B3448` | — | `#D9E9F8` | — |
| `onInfoContainer` | `#D9E9F8` | 10.4:1 | `#08243B` | 12.8:1 |

### 3.6 Glass and scrim tokens

Glass is a functional layer over media or chrome, never a default surface.

| Token | Dark value | Light value | Notes |
|---|---|---|---|
| `glassFill` | `#101C16` at 55% | `#FAFBF6` at 65% | Base translucent panel |
| `glassFillStrong` | `#101C16` at 78% | `#FAFBF6` at 82% | Behind body text on glass |
| `glassBorder` | `#FFFFFF` at 14% | `#14261B` at 10% | 1dp hairline |
| `glassHighlight` | `#FFFFFF` at 10% | `#FFFFFF` at 40% | 1dp inner top highlight |
| `glassBlur` | 24dp | 24dp | Maximum 32dp |
| `scrimBottom` | `#000000` 0% → 72% | same | Bottom gradient for text over images |
| `scrimTop` | `#000000` 55% → 0% | same | Status bar legibility |
| `scrimFlat` | `#0A1510` at 55% | same | Whole-image darkening behind text |

Rules:

- If text sits on glass over a photograph, apply `glassFillStrong` **or** a
  `scrimFlat`; a 55% glass panel alone does not guarantee contrast.
- Never stack glass on glass. One glass panel may contain solid cards; it may
  not contain another blurred panel.
- Maximum two glass elements per screen (for example, a floating nav and one
  sheet).
- Glass blur is a performance and battery cost. See Section 6.4 and 15.6.

### 3.7 Measured contrast table

Calculated with the WCAG relative-luminance formula. These are design-time
targets; runtime verification is still required.

#### Dark mode

| Foreground | Background | Ratio | Verdict |
|---|---|---:|---|
| `#F7F8F0` primary text | `#101C16` | 16.37:1 | AAA |
| `#F7F8F0` primary text | `#20362A` card | 12.1:1 | AAA |
| `#9DAFA3` secondary text | `#101C16` | 7.58:1 | AAA |
| `#9DAFA3` secondary text | `#22372C` card | 5.51:1 | AA |
| `#A3B79C` sage text | `#20362A` card | 5.94:1 | AA |
| `#C7D9A9` lime accent | `#101C16` | 11.61:1 | AAA |
| `#C7D9A9` lime accent | `#20362A` card | 8.58:1 | AAA |
| `#7E9184` disabled text | `#101C16` | 5.23:1 | Disabled only |
| `#7E9184` disabled text | `#22372C` card | 3.80:1 | Non-text only |
| `#0A1510` on lime | `#C7D9A9` | 12.35:1 | AAA |
| `#17301F` on CTA gradient | `#B0C29F` | 7.48:1 | AAA |
| `#17301F` on CTA light stop | `#CCDAC1` | 9.71:1 | AAA |
| `#9AD6A0` success | `#101C16` | 10.42:1 | AAA |
| `#F2C46B` warning | `#101C16` | 10.74:1 | AAA |
| `#FF9A8F` error | `#101C16` | 8.56:1 | AAA |
| `#9CC4E4` info | `#101C16` | 9.53:1 | AAA |
| `#6F8275` outline | `#101C16` | 4.27:1 | Non-text UI |
| `#35503F` outline variant | `#101C16` | 1.98:1 | Decorative only |

#### Light mode

| Foreground | Background | Ratio | Verdict |
|---|---|---:|---|
| `#1A2A20` primary text | `#F2F4EC` | 13.56:1 | AAA |
| `#3E5347` secondary text | `#F2F4EC` | 7.47:1 | AAA |
| `#5A6F61` muted text | `#F2F4EC` | 4.88:1 | AA |
| `#3F5B3A` sage text | `#F2F4EC` | 6.84:1 | AA |
| `#FFFFFF` on primary | `#2F5233` | 8.84:1 | AAA |
| `#17301F` on lime container | `#D7E4C2` | 10.66:1 | AAA |
| `#1F6B3A` success | `#F2F4EC` | 5.87:1 | AA |
| `#7A4500` warning | `#F2F4EC` | 7.07:1 | AA |
| `#B3261E` error | `#F2F4EC` | 5.89:1 | AA |
| `#1F5F9E` info | `#F2F4EC` | 5.94:1 | AA |
| `#6B7F70` outline | `#F2F4EC` | 3.87:1 | Non-text UI |

### 3.8 Color usage rules

Target balance per screen: **roughly 90% forest/neutral, 7% lime, 3% sage or
status.** This is a design target, not a pixel counter.

- **Lime (`primary`)**: one primary filled action, capture, focus lock, active
  navigation, primary progress. Never body text, never a large background,
  never every icon.
- **Sage (`secondary`)**: supporting accent, metadata emphasis, quiet selected
  states. Never compete with the primary CTA.
- **Eucalyptus (`tertiary`)**: learning guidance, AI coaching, progress
  context, non-destructive explanatory states.
- **Cream (`onSurface`)**: primary text and icons.
- **Mist (`onSurfaceVariant`)**: secondary text and metadata. Never use
  `Mist400` for informational text.
- **Status colors**: only for state, always with an icon or text label. Never
  rely on color alone.
- **Error**: destructive actions, validation, failed uploads, AI unavailability.
- **Warning**: attention without failure (low storage, unsupported control,
  pending review).
- **Info**: neutral explanatory callouts. Not a second primary.
- **Photograph colors are never UI colors.** Do not sample a photo to theme a
  screen.
- **One accent rule:** if a second element needs lime, demote the first to sage
  or a tonal container.

### 3.9 Forbidden colors and treatments

- Purple, blue, or cyan neon gradients and glows.
- Glass on cards, lists, settings rows, or every surface.
- Colored shadows, glowing borders, halo/pulse dots, aura rings.
- Pure `#000000` as the app background.
- Lime text on a light background (use `#2F5233` for text instead).
- Gray-on-gray text that fails AA.
- Saturated green-on-green status pairs without an icon or label.
- Material You dynamic color. The Evergreen palette is fixed.
- Sampling a photograph to build a palette.

---

## 4. Typography system

### 4.1 Families

| Role | Family | Weights | License | Status |
|---|---|---|---|---|
| Display / serif | **Playfair Display** | 400, 500, 600 | SIL Open Font License | Planned; not bundled |
| UI / sans | **Inter** | 400, 500, 600 | SIL Open Font License | Planned; not bundled |
| Fallback serif | Platform `serif` | — | System | Implemented via platform default |
| Fallback sans | Platform system sans | — | System | Implemented via platform default |

The mockup's wordmark and titles match a high-contrast transitional serif in
the Playfair Display family. Inter is chosen for UI text because it is highly
legible at small sizes, has excellent tabular figures, and pairs calmly with the
serif without competing.

Both families are OFL and can be bundled later. Until fonts are bundled, the
platform defaults apply; no screen should assume the final font metrics in
pixel-perfect comparisons.

### 4.2 Why serif display is now approved

The retired design system rejected serif display. The approved Evergreen
direction reverses that decision **for display and title sizes only**, because:

- The reference's editorial confidence depends on the serif/sans contrast.
- Serif at large sizes strengthens the "gallery / printed photography"
  association that fits CAMAI's premium positioning.
- Sans body text preserves reading speed, data legibility, and accessibility.

Guardrails are mandatory:

- Serif is never used below **22sp**.
- Serif is never used for body copy, labels, buttons, inputs, metadata, or
  numeric data.
- Serif is never set in long all-caps strings.
- Numbers in serif are limited to decorative display; scores, prices, EXIF, and
  timers use sans with tabular figures.

### 4.3 Type scale

| Token | Family | Size / line | Weight | Tracking | Use |
|---|---|---|---|---:|---|
| `displayLarge` | Playfair | 48 / 56 | 500 | -0.5 | Onboarding wordmark, largest editorial moment |
| `displayMedium` | Playfair | 40 / 48 | 500 | -0.25 | Welcome headline, major empty-state title |
| `displaySmall` | Playfair | 34 / 42 | 500 | -0.2 | Hero headline, large section opener |
| `headlineLarge` | Playfair | 30 / 38 | 500 | -0.1 | Screen title in a glass sheet |
| `headlineMedium` | Playfair | 26 / 34 | 500 | 0 | Detail title |
| `headlineSmall` | Playfair | 22 / 30 | 500 | 0 | Card title with editorial weight |
| `titleLarge` | Inter | 20 / 28 | 600 | 0 | Section heading, dialog title |
| `titleMedium` | Inter | 18 / 24 | 600 | 0 | Card heading, app bar title |
| `titleSmall` | Inter | 16 / 22 | 600 | 0.1 | List heading, emphasized row |
| `bodyLarge` | Inter | 16 / 26 | 400 | 0.1 | Long-form lesson reading |
| `bodyMedium` | Inter | 14 / 22 | 400 | 0.1 | Default body, descriptions |
| `bodySmall` | Inter | 12 / 18 | 400 | 0.2 | Supporting copy, captions with text |
| `labelLarge` | Inter | 14 / 20 | 600 | 0.1 | Button labels, primary tabs |
| `labelMedium` | Inter | 12 / 16 | 500 | 0.2 | Chips, nav labels, metadata |
| `labelSmall` | Inter | 11 / 14 | 500 | 0.3 | Micro labels, badges |
| `overline` | Inter | 11 / 16 | 600 | 1.2 | Section overline, uppercase sparingly |
| `numericDisplay` | Inter | 28 / 34 | 600 | 0 | Scores, prices, large counts (tabular) |
| `numericBody` | Inter | 14 / 20 | 600 | 0 | Inline data (tabular) |

### 4.4 Type rules

- Body line length: 30–42 characters on phones; 45–70 on tablets.
- Body line height: 1.5–1.6× the font size.
- Titles: tight tracking only at 30sp and above; never negative tracking below
  24sp.
- Use sentence case for all UI copy except the short overline style.
- Do not use more than two weights of one family on a single screen unless data
  hierarchy requires it.
- Numerals in data contexts use tabular figures so counts and timers do not
  jitter.
- Truncate titles at two lines with an ellipsis; never let a title push the
  primary action below the fold.
- Do not simulate bold with stroke or shadow.
- Do not set type over a busy photograph without a scrim.

### 4.5 Font scaling

- All type uses `sp`; never `dp` for text.
- Support up to 200% font scale without clipping or overlap.
- Fixed-height rows must grow; never clip text to preserve a row height.
- Avoid single-line constraints on values that can grow.
- Reflow hero and glass-panel layouts when text exceeds two lines at large
  scales.
- Test at 100%, 130%, 150%, and 200% in light and dark.

### 4.6 Language and direction

- The product ships in **English LTR only**.
- Use `start`/`end` in layouts and string resources for copy.
- No Persian, RTL, or bilingual typography is in scope.
- Do not hardcode user-facing strings; use string resources.

---

## 5. Spacing and layout

### 5.1 Base unit and grid

- Base unit: **4dp**.
- Layout grid: **8dp**.
- All spacing comes from the scale below. No one-off values.

### 5.2 Spacing scale

| Token | Value | Use |
|---|---:|---|
| `none` | 0dp | Reset |
| `xxs` | 2dp | Hairline offsets |
| `xs` | 4dp | Icon-to-text micro gap |
| `sm` | 8dp | Tight pairs, chip padding |
| `md` | 12dp | Inline gaps, compact padding |
| `lg` | 16dp | Default gap and component padding |
| `xl` | 20dp | Screen side margin, group gap |
| `xxl` | 24dp | Section padding |
| `3xl` | 32dp | Between logical sections |
| `4xl` | 40dp | Hero breathing room |
| `5xl` | 48dp | Major section separation |
| `6xl` | 64dp | Empty-state and onboarding spacing |
| `7xl` | 80dp | Maximum vertical rhythm on large screens |

The current `CamaiSpacing` implements 2/4/8/12/16/24/32/48/64. It is missing
20/40/80; add them in the token migration.

### 5.3 Screen margins and content widths

| Context | Side margin | Max content width |
|---|---:|---:|
| Phone, standard | 20dp | Full width minus margins |
| Phone, edge-to-edge media | 0dp for media; 20dp for text | Full bleed |
| Tablet portrait | 32dp | 720dp |
| Tablet landscape / foldable | 40dp | 960dp |
| Desktop / freeform | 48dp | 1120dp, centered |

- Media hero sections may bleed edge-to-edge.
- Text and controls never touch the screen edge.
- Bottom navigation floats 16dp above the navigation bar inset.
- Floating action areas keep 16dp from the trailing edge and 24dp from the
  bottom content edge.

### 5.4 Grid

- Phone: 4 columns, 20dp margins, 12dp gutters.
- Tablet: 8 columns, 32dp margins, 16dp gutters.
- Desktop: 12 columns, 48dp margins, 24dp gutters.
- A card may span any whole number of columns; it never straddles a gutter.
- Three-column media grids on phones are allowed only for square thumbnails
  with 8dp gaps.

### 5.5 Component padding

| Component | Horizontal | Vertical |
|---|---:|---:|
| Primary/secondary button | 24dp | 16dp (52dp height) |
| Small pill CTA | 20dp | 12dp (40dp height) |
| Input / search field | 16dp | 14dp (48–52dp height) |
| Standard card | 16dp | 16dp |
| Media card body | 12dp | 12dp |
| Glass sheet | 24dp | 24dp top, 20dp bottom |
| List row | 16dp | 14dp |
| Chip | 14dp | 8dp |
| Bottom nav item | 8dp | 8dp |
| Stat tile | 12dp | 16dp |

### 5.6 Safe areas and insets

- The app is edge-to-edge via `enableEdgeToEdge()`.
- Consume system bar insets once, at the correct owner.
- Media may draw under the status bar; text must not.
- Apply status-bar padding to top app bars and hero text.
- Apply navigation-bar and IME insets to bottom actions, sheets, and the
  floating nav.
- Do not double-apply insets in nested scaffolds.
- Landscape and display cutouts keep content inside the safe area.

### 5.7 Responsive behavior

| Window width | Layout |
|---|---|
| `< 600dp` | Single column, bottom navigation, full-bleed media |
| `600–839dp` | Centered single column or list-detail, navigation rail |
| `840–1199dp` | Two-pane list-detail, 8-column grid |
| `>= 1200dp` | Three-pane or list-detail with supporting pane, 12-column grid |

- Use window size classes, not device categories.
- Preserve navigation and scroll state across resizing, folding, and rotation.
- Avoid fixed dp widths for text containers; use max-width constraints.

### 5.8 Vertical rhythm

- Section gap: 32dp.
- Heading-to-content gap: 12dp.
- Card-to-card gap: 12dp in rails, 8dp in dense grids.
- Hero-to-first-section gap: 24dp.
- Bottom content padding: 24dp above navigation, plus insets.

### 5.9 Direction

- Use `start`/`end`, `paddingStart`, `paddingEnd`, and `Arrangement.Start`.
- Icons that encode direction must be chosen deliberately, not mirrored
  blindly.
- Number and unit order follows English conventions.

---

## 6. Shape, elevation, and glass

### 6.1 Corner-radius scale

| Token | Value | Use |
|---|---:|---|
| `radiusXs` | 4dp | Tags, tiny badges |
| `radiusSm` | 8dp | Small controls, thumbnails |
| `radiusMd` | 12dp | Inputs, compact cards |
| `radiusLg` | 16dp | Buttons, list containers |
| `radiusXl` | 20dp | Standard cards, media cards |
| `radius2xl` | 24dp | Hero cards, large cards |
| `radius3xl` | 28dp | Bottom navigation, dialogs |
| `radius4xl` | 32dp | Glass sheets, welcome panel |
| `radiusFull` | 999dp | Pills, chips, circular buttons |

Current `CamaiShapes` implements 4/8/12/20/28 only. Add 16/24/32 and a pill
shape in the migration.

### 6.2 Nested corners

- A child inside a rounded parent uses `parentRadius - padding`, never the same
  radius.
- A full-bleed image inside a 24dp card is clipped to 24dp; an inset image uses
  16dp if the card padding is 8dp.
- Pills inside cards keep the pill shape; do not square them.

### 6.3 Elevation levels

| Level | Name | Treatment | Use |
|---|---|---|---|
| 0 | Flat | Background only | Screen background, inline sections |
| 1 | Card | 1dp hairline + tonal surface | Standard cards, list rows |
| 2 | Floating | Soft shadow + hairline | Floating nav, small menus |
| 3 | Glass | Blur + translucent fill + hairline | Panel over media/chrome |
| 4 | Modal | Scrim + strong surface | Sheets, dialogs |

- Elevation is communicated primarily by surface tone and hairline, not by
  large shadows.
- Shadow recipe: `0 8 24 rgba(0,0,0,0.35)` for floating; `0 16 40
  rgba(0,0,0,0.45)` for modal. No colored shadows.
- Maximum tonal elevation for content surfaces: 3dp.
- Do not simulate elevation with translucency on non-glass surfaces.

### 6.4 Glass recipe

```text
Fill:      glassFill (dark #101C16 @ 55%)
Strong:    glassFillStrong (dark #101C16 @ 78%) behind body text
Blur:      24dp (max 32dp)
Border:    1dp glassBorder (#FFFFFF @ 14%)
Highlight: 1dp glassHighlight (#FFFFFF @ 10%) at the top inner edge
Radius:    24–32dp depending on the container
Shadow:    optional, level 2 only
```

Rules:

- Glass only over photography, camera preview, or floating chrome.
- Text on glass over an image requires `glassFillStrong` or a flat scrim.
- One glass layer per stacking context.
- Maximum two glass elements per screen.
- Glass panels never contain scrollable lists that also use glass rows.
- Static blur only. Never animate blur radius or blur a moving camera preview
  continuously; use a solid scrim over live preview instead.

Android implementation notes:

- `Modifier.blur()` requires API 31+. On API 26–30, use `glassFillStrong` with
  no blur. The visual result must remain readable.
- Prefer a pre-blurred static background image for onboarding glass when the
  background does not scroll.
- Cap blur radius at 24dp on phones and 32dp on large screens.
- Do not stack multiple `RenderEffect` blurs.
- Measure frame time on a mid-range device before shipping glass-heavy screens.

### 6.5 Scrims

| Scrim | Recipe | Use |
|---|---|---|
| Bottom | Vertical `#000000` 0% → 72% | Text and CTA over the lower part of an image |
| Top | Vertical `#000000` 55% → 0% | Status bar legibility over media |
| Flat | `#0A1510` at 55% | Whole-image darkening for dense text |
| Modal | `#000000` at 60% | Behind sheets and dialogs |

- Scrims are black, never colored.
- Scrims sit above the image and below text.
- Do not use a scrim as a substitute for a proper empty or error state.

### 6.6 Image shapes and aspect ratios

| Token | Ratio | Use |
|---|---|---|
| `mediaHero` | 4:5 | Welcome, lesson hero, practice subject |
| `mediaWide` | 16:9 | Camera preview, video, banner |
| `mediaCard` | 4:3 | Learning card, critique evidence |
| `mediaSquare` | 1:1 | Thumbnails, gallery tiles, avatars |
| `mediaPortrait` | 3:4 | Photo library grid |

- Images inherit the host container radius.
- Never letterbox with a visible empty bar; crop with a deliberate focal point.
- Use `ContentScale.Crop` for hero and grid imagery; `ContentScale.Fit` for
  evidence where the whole frame matters.
- Provide a tinted placeholder that matches the image's dominant tone; never a
  bright white flash.

### 6.7 Borders and dividers

- Hairline width: 1dp.
- Decorative hairline: `outlineVariant` at full opacity.
- Interactive border: `outline` (3:1 non-text contrast).
- Vertical dividers in stat rows: `outlineVariant`, 1dp, inset 8dp from the
  row edges.
- Do not use a border and a shadow on the same card unless the card floats.

---

## 7. Iconography

### 7.1 Style

- Outline icons, 1.5dp stroke, rounded caps and joins.
- Geometry is simple, geometric, and slightly rounded; no filled detail inside
  outline glyphs.
- Active navigation icons may use a filled variant; the filled variant must
  share the outline's silhouette.
- One icon family only. Do not mix Material, custom, and third-party styles.
- No emoji as structural icons.

### 7.2 Sizes

| Token | Size | Use |
|---|---:|---|
| `iconSm` | 16dp | Inline with small labels |
| `iconMd` | 20dp | Metadata rows, chips |
| `iconLg` | 24dp | Default controls, nav |
| `iconXl` | 28dp | Hero actions, sheet headers |
| `icon2xl` | 32dp | Empty-state illustration accents |

### 7.3 Map

| Concept | Icon direction |
|---|---|
| Home | House outline; filled active |
| Learn | Open book or layered cards |
| Smart Camera | Aperture or camera outline; filled active |
| Practice | Target or checklist |
| Profile | Person outline |
| Photo Library | Stacked photos |
| AI Teacher | Sparkle or chat bubble with a lens motif; never a robot face |
| Notes | Pencil on paper |
| Settings | Sliders or gear |
| Search | Magnifier |
| Filter | Sliders |
| Back | Chevron start |
| Share | Box with arrow |
| Favorite | Heart outline; filled when saved |
| Delete | Trash outline |
| Add | Plus |
| Remove | Minus |
| Check | Checkmark |
| Lock | Padlock |
| Upload | Arrow into tray |
| Flash | Lightning bolt |
| Grid | 3×3 grid |
| Timer | Clock |
| Exposure | Plus/minus inside a sun or scale |
| Warning | Triangle with exclamation |
| Success | Circle with check |
| Error | Circle with exclamation |

### 7.4 Accessibility

- Icon-only buttons need a content description that names the action.
- Decorative icons use `contentDescription = null`.
- Icon touch targets are at least 48×48dp even when the glyph is 20–24dp.
- Do not use color alone to indicate selected state; pair with fill or a label.
- Icons must remain distinguishable at 200% font scale.

---

## 8. Imagery and photography direction

- Real photography only. No illustrations, 3D renders, blobs, or stock clip art.
- The photograph is the subject, not a background texture.
- Choose images with a clear subject and an intentional focal point.
- Grade consistently: deep shadows, natural color, no heavy filters.
- The green palette belongs to the interface, not to a required image grade.
  Photographs may contain any colors; do not force a green cast.
- Use full-bleed crops for heroes and inset crops for cards.
- Avoid text baked into images. Add localization-ready captions in the UI.
- Provide meaningful content descriptions for informational images. Decorative
  images use `null`.
- Never show a real user photo outside the user's account without explicit
  action.
- Media is private: signed URLs only, never public paths; never log URLs or
  storage keys.
- Loading: show a tinted skeleton or a low-resolution preview, never a blank
  white block.
- Failure: show a neutral placeholder and a retry action; never a broken-image
  icon alone.

---

## 9. Component system

### 9.1 Shared rules

- Every component uses semantic tokens only.
- Default height for interactive controls: 48dp minimum.
- Every interactive element has a visible pressed, focused, disabled, and
  selected state.
- Components accept `modifier: Modifier = Modifier` as the last optional
  parameter and apply it at the root.
- Components do not own business state. State comes in; events go out.
- Components crossing composable boundaries use immutable models.
- Components provide previews for light, dark, and large-font states.
- A component belongs in `:core:designsystem` once it is shared by more than one
  feature.

### 9.2 Button family

#### Primary (Lime) button

| Property | Spec |
|---|---|
| Height | 52dp (default), 44dp compact, 40dp small pill |
| Shape | Pill (`radiusFull`) |
| Fill | Linear gradient 135°: `Lime400` → `Lime100` |
| Label | `labelLarge`, `#17301F`, centered |
| Icon | Optional trailing 20dp, same color as label |
| Padding | 24dp horizontal |
| Pressed | Brightness −8%, 120ms |
| Disabled | `Forest600` fill, `Mist400` label, no gradient |
| Loading | Label replaced by a 20dp progress indicator; width is preserved |

- One primary button per screen.
- Do not place two gradients on one screen.
- Do not use the gradient for destructive actions.

#### Secondary (Glass) button

| Property | Spec |
|---|---|
| Height | 52dp |
| Shape | Pill |
| Fill | `glassFill` |
| Border | 1dp `glassBorder` |
| Label | `labelLarge`, `Cream50` |
| Use | Cancel, alternate action, over photography |

#### Tertiary (Text) button

| Property | Spec |
|---|---|
| Height | 48dp |
| Fill | Transparent |
| Label | `labelLarge`, `Lime300` |
| Pressed | `Lime300` at 8% background |
| Use | "View all", "Skip", low-emphasis navigation |

#### Icon button

| Property | Spec |
|---|---|
| Size | 40dp visual, 48dp target |
| Shape | Circle |
| Fill | `glassFill` over media; transparent on flat surfaces |
| Border | 1dp `glassBorder` over media |
| Icon | 20–24dp, `Cream50` |

#### Destructive button

- Text or outline style with `error`.
- Never a lime gradient.
- Requires confirmation for irreversible actions.

#### Capture button (camera)

| Property | Spec |
|---|---|
| Size | 72dp |
| Shape | Circle |
| Fill | `Lime300` ring with `Cream50` inner disc |
| Pressed | Inner disc scales to 0.92 |
| Disabled | `Forest500` ring, `Mist400` disc |

### 9.3 Search field

| Property | Spec |
|---|---|
| Height | 48dp |
| Shape | Pill |
| Fill | `surfaceContainerHigh` |
| Leading icon | 20dp `Mist300` |
| Text | `bodyMedium`, `Cream50` |
| Placeholder | `bodyMedium`, `Mist300` |
| Trailing | Optional clear icon 20dp |
| Focus | 1.5dp `Lime300` border, no heavy glow |
| Filter | Separate 44dp circular icon button beside the field |

- Search is not a primary action; it never uses the lime gradient.
- The field must remain legible at 200% font scale; the height grows.

### 9.4 Choice chips and category tiles

#### Chip

| Property | Spec |
|---|---|
| Height | 36dp |
| Shape | Pill |
| Fill (unselected) | `surfaceContainerHigh` |
| Label (unselected) | `labelMedium`, `Mist200` |
| Fill (selected) | `primaryContainer` |
| Label (selected) | `labelMedium`, `onPrimaryContainer` |
| Border | None for chips |

#### Category tile

| Property | Spec |
|---|---|
| Size | 64 × 64dp minimum, 72dp preferred |
| Shape | 18dp radius |
| Fill (inactive) | `surfaceContainer` |
| Border (inactive) | 1dp `outlineVariant` |
| Fill (active) | `Forest600` → `Sage500` gradient |
| Icon | 24dp; `Cream50` inactive, `Lime300` active |
| Label | `labelSmall` beneath, `Mist200` inactive, `Cream50` active |
| Glow | None. A 1dp inner top highlight is allowed |

- The active tile must be distinguishable without color: add a filled icon or a
  selected indicator.
- Never exceed five tiles in a single rail; scroll horizontally beyond that.

### 9.5 Cards

#### Media card (lesson, practice, library)

| Property | Spec |
|---|---|
| Radius | 20dp |
| Fill | `surfaceContainer` |
| Border | 1dp `outlineVariant` |
| Image | 4:3 or 3:4, clipped to 20dp top corners |
| Body padding | 12dp |
| Title | `titleSmall`, `Cream50`, max 2 lines |
| Metadata | `labelSmall`, `Mist300` |
| Pressed | Scale 0.98, elevation unchanged |
| Focus | 2dp `Lime300` border inset |

#### List row

| Property | Spec |
|---|---|
| Min height | 64dp |
| Padding | 16dp horizontal, 14dp vertical |
| Leading | 40dp icon or 48dp thumbnail |
| Title | `bodyLarge`, `Cream50` |
| Subtitle | `bodySmall`, `Mist300` |
| Trailing | Chevron, value, or action |
| Divider | 1dp `outlineVariant`, inset start 16dp |
| Pressed | `surfaceContainerHigh` |

#### Stat tile

| Property | Spec |
|---|---|
| Fill | Transparent or `surfaceContainerLow` |
| Padding | 12dp |
| Value | `numericDisplay`, `Cream50` |
| Label | `labelSmall`, `Mist300` |
| Divider | Vertical 1dp `outlineVariant` between columns |

#### Summary card

| Property | Spec |
|---|---|
| Radius | 20dp |
| Fill | `surfaceContainer` |
| Rows | 44dp minimum |
| Label | `bodyMedium`, `Mist200` |
| Value | `numericBody`, `Cream50`, tabular |
| Total row | `titleMedium` label, `numericDisplay` value, `Lime300` |
| Divider | Above the total |

### 9.6 Stepper and sliders

#### Stepper

| Property | Spec |
|---|---|
| Height | 36dp |
| Shape | Pill |
| Fill | `surfaceContainerLowest` |
| Border | 1dp `outlineVariant` |
| Buttons | 40dp targets, 16dp icons |
| Value | `numericBody`, `Cream50`, tabular |
| Disabled | `Mist400` icons and values |

- Used for counts, steps, and exposure increments — not for cart commerce.
- Long-press repeats at a controlled rate.

#### Slider

- Track 4dp, `outlineVariant`; active track `Lime300`.
- Thumb 20dp, `Lime300`, 48dp touch target.
- Value label appears above the thumb while dragging.
- Haptic tick at defined stops only; never continuous haptics.

### 9.7 Badges and indicators

| Token | Spec |
|---|---|
| Badge | 18dp height, pill, `Lime300` fill, `#17301F` label `labelSmall` |
| Dot indicator | 6dp; active `Lime300`, inactive `Mist400` at 60% |
| Status dot | 8dp + label; never color alone |
| Progress ring | 4dp stroke, `Lime300` on `Forest600` track |
| Progress bar | 6dp height, pill, `Lime300` on `Forest600` |

### 9.8 Inputs

| Property | Spec |
|---|---|
| Height | 52dp |
| Radius | 16dp |
| Fill | `surfaceContainerHigh` |
| Border | 1dp `outlineVariant`; 1.5dp `Lime300` on focus |
| Label | `labelMedium`, `Mist200` above the field |
| Text | `bodyLarge`, `Cream50` |
| Placeholder | `bodyLarge`, `Mist400` |
| Error | `error` border and helper text; icon + text, never color alone |
| Disabled | `surfaceContainerLow`, `Mist400` text |

- Labels are always visible; placeholders are never the only label.
- Helper text sits below the field and does not overlap the keyboard.
- Password fields provide a show/hide action with an accessible label.

### 9.9 Bottom navigation

| Property | Spec |
|---|---|
| Shape | Floating pill, 28dp radius |
| Height | 64dp + navigation bar inset |
| Margin | 16dp horizontal, 12dp above the inset |
| Fill | `glassFill` over content, or `surfaceContainer` on flat screens |
| Border | 1dp `glassBorder` |
| Items | 5 maximum |
| Icon | 24dp; outline inactive, filled active |
| Label | `labelSmall`; always visible |
| Active | `Lime300` icon and label |
| Inactive | `Mist300` icon and label |
| Selected indicator | None beyond the colored icon and label; no pill highlight |

- Do not hide labels on phones.
- Do not use more than five destinations.
- Do not place a second navigation bar on the same screen.

### 9.10 Top app bars

| Variant | Anatomy |
|---|---|
| Home / root | Leading menu icon, centered serif wordmark, trailing action with optional badge |
| Detail | Leading circular back button, centered serif title, trailing actions |
| Modal | Leading close, centered title, trailing confirm |

- Height: 56dp plus status bar inset.
- Titles use `headlineSmall` or `titleLarge` depending on context; the home
  wordmark uses a display token.
- Actions are icon buttons with 48dp targets.
- Do not place more than two trailing actions plus one badge.

### 9.11 Sheets

| Property | Spec |
|---|---|
| Shape | 32dp top corners |
| Fill | `glassFillStrong` over media; `surfaceContainerHighest` on flat screens |
| Blur | 24dp only when over media |
| Handle | 32 × 4dp, `Mist400` at 60%, centered, 8dp from the top |
| Padding | 24dp horizontal, 20dp bottom + inset |
| Border | 1dp `glassBorder` or `outlineVariant` |
| Scrim | 60% black |
| Enter | Slide up + fade, 300ms emphasized |
| Exit | Slide down + fade, 200ms accelerate |
| Drag | Vertical drag-to-dismiss with velocity threshold |
| Scroll | Content scrolls; the handle and primary action remain reachable |

- A sheet with a primary action pins that action above the navigation inset.
- Do not nest a sheet inside another sheet.

### 9.12 Dialogs, snackbars, and tooltips

- Dialog: `surfaceContainerHighest`, 28dp radius, 24dp padding, max width
  560dp, 60% scrim, title `titleLarge`, body `bodyMedium`.
- Snackbar: `inverseSurface`, `inverseOnSurface` text, 12dp radius, 16dp
  padding, action in `Lime300` (dark) or `#2F5233` (light), max two lines.
- Tooltip: `surfaceContainerHighest`, 8dp radius, `bodySmall`, 8dp padding.
- Never use a snackbar for an error that requires a decision; use a dialog or
  inline error.

### 9.13 Tabs and segmented controls

- Segmented control: 40dp height, `surfaceContainerHigh` track, 12dp radius,
  selected segment `primaryContainer` with `onPrimaryContainer` label.
- Tabs: text-only, active `Lime300` with a 2dp underline; inactive `Mist300`.
- Never combine tabs and a segmented control on the same screen.
- Selected state is conveyed by fill **and** label weight, not color alone.

### 9.14 Universal state views

| State | Content | Action |
|---|---|---|
| Loading | Skeleton matching the final layout, or a centered 24dp indicator | None |
| Empty | 48dp outline icon, `titleLarge` title, one line of `bodyMedium` copy | One primary action |
| Error | `error` icon, `titleLarge` title, plain-language cause | Retry / secondary path |
| Offline | `warning` icon, honest copy, last-updated time | Retry |
| Pending | `warning` or `info` badge + label, never a fake success | Explicit status |

- Keep existing content visible during refresh; do not blank the screen.
- Skeletons use `surfaceContainerHigh` with a subtle 1.2s shimmer; respect
  reduced motion by showing static blocks.
- Empty states invite the next action; they never show invented metrics.

### 9.15 Photography-specific components

| Component | Key specification |
|---|---|
| Camera preview frame | 16:9 or full-bleed; black letterbox `Forest950`; no rounded corners in fullscreen; controls in a glass cluster |
| Camera control cluster | Glass pill at the bottom; shutter 72dp; secondary controls 48dp; safe-area aware |
| Suggestion card | Glass or solid card above the control cluster; one suggestion; title `titleSmall`; reason `bodySmall`; Learn/Explain actions |
| Exposure rail | Vertical or horizontal rail; ticks every 1/3 stop; active value in `Lime300`; haptic stops |
| Photo tile | Square or 3:4; 8dp radius; selection check in `Lime300`; metadata on demand |
| Lesson card | 4:3 media, progress bar, title, duration, skill chip |
| Skill progress ring | 4dp stroke; `Lime300` progress on `Forest600`; center `numericDisplay` |
| Challenge tracker | Step dots + label; completed steps `Lime300`, pending `Mist400` |
| Critique finding card | Severity icon (info/success/warning), title, evidence thumbnail, explanation; no numeric score unless deterministic |
| Score badge | Deterministic score only; `numericDisplay`; label states the scale; never decorative |
| EXIF chip row | `labelSmall` chips; horizontal scroll; tabular values; no invented data |
| AI message bubble | Learner `primaryContainer` right-aligned; AI `surfaceContainer` left-aligned; AI label always visible |
| Note composer | 52dp input, multiline growth to 6 lines, save action, timestamp |

---

## 10. Motion system

### 10.1 Principles

- Motion explains change: navigation, state, hierarchy, and direct manipulation.
- Enter is slightly slower than exit.
- Movement follows a spatial path; elements do not teleport or spin.
- No ambient, looping, or decorative motion.
- Respect the system animation scale and reduced-motion setting.

### 10.2 Tokens

| Token | Duration | Easing | Use |
|---|---:|---|---|
| `instant` | 0ms | — | Reduced motion |
| `fast` | 120ms | Standard | Press, ripple, small state changes |
| `standard` | 200ms | Standard | Fade, color, icon swap |
| `medium` | 300ms | Emphasized | Sheet open, screen transition |
| `slow` | 400ms | Emphasized | Large layout change |
| `exit` | 160ms | Accelerate | Dismiss, fade out |

Easings:

- Standard: cubic-bezier(0.2, 0, 0, 1).
- Emphasized: cubic-bezier(0.05, 0.7, 0.1, 1).
- Accelerate: cubic-bezier(0.3, 0, 1, 1).
- Decelerate: cubic-bezier(0, 0, 0, 1).
- Sheet drag: spring with stiffness 420, damping 42; no bounce beyond 2%.

### 10.3 Pattern catalogue

| Pattern | Spec |
|---|---|
| Screen enter | Fade 200ms + 8dp slide from end; no scale |
| Screen exit | Fade 160ms + 8dp slide to end |
| Bottom sheet | Translate Y + fade, 300ms emphasized |
| Dialog | Fade + scale 0.96 → 1.0, 200ms |
| Nav indicator | Color/icon crossfade 150ms; no sliding blob |
| Press | Scale 0.98 + tonal overlay, 120ms |
| Toggle | Thumb slide 200ms standard; color crossfade 120ms |
| Capture | Shutter flash 80ms + subtle haptic; thumbnail flies to library over 300ms |
| Progress | Animate to the new value over 400ms; never animate from zero on each recomposition |
| Skeleton | 1.2s shimmer; static under reduced motion |
| Error shake | None. Use color, icon, and inline text instead |

### 10.4 Reduced motion contract

- Detect `Settings.Global.ANIMATOR_DURATION_SCALE == 0`.
- Route all durations through `CamaiMotion.duration(base)`.
- When reduced: instant transitions, no shimmer movement, no flying thumbnails,
  no spring, no parallax.
- Fades may remain at 0–80ms if needed to avoid a hard visual pop; content must
  never be hidden behind an animation that cannot finish.
- Test with the system animation scale at 0 and at 10.

---

## 11. Navigation and information architecture

### 11.1 Destinations

Five top-level destinations, matching the master specification's primary areas:

| Destination | Purpose |
|---|---|
| Home | Resume learning, recommendations, recent activity |
| Learn | Learning catalog, courses, modules, lessons |
| Camera | Smart Camera live guidance |
| Practice | Challenges, assignments, submissions |
| Profile | Identity, progress, notes, library, settings |

Contextual destinations (not in the bottom bar): Photo Lab, AI Teacher, Photo
Library, Notes, Settings, Auth, Media viewer.

- Keep destination definitions in one sealed source of truth
  (`CamaiDestination`).
- Route arguments are IDs and primitives, never serialized domain objects.
- Validate deep links and intent extras before navigation.

### 11.2 Visual behavior

- Floating bottom nav as specified in 9.9.
- Camera is the visual center of gravity but is not oversized unless it is the
  active destination; if emphasized, use a subtle 4dp lift, not a glow.
- Active destination uses `Lime300` filled icon and label.
- Navigation never overlays a primary action; if a screen has a pinned CTA, the
  nav moves or hides contextually.
- On tablets, replace the bottom bar with a 96dp navigation rail using the same
  icon and label rules.

### 11.3 Top bars and back

- Root screens use the home top bar.
- Detail screens use a circular glass back button over media, or a standard
  app bar on flat surfaces.
- The system back gesture and the visible back control must do the same thing.
- Unsaved work prompts before discard.
- Predictive back previews the previous screen; do not animate the current
  screen away in a conflicting direction.

### 11.4 Transitions

- Tab switch: fade 150ms; no lateral slide between top-level destinations.
- Push detail: fade + 8dp slide from end, 200ms.
- Pop: reverse, 160ms.
- Modal sheet: from the bottom, 300ms.
- Shared-element transitions are allowed only when the media truly continues
  (photo tile → viewer); keep them under 320ms.

### 11.5 State preservation

- Preserve scroll position per destination.
- Preserve camera state across rotation where the hardware allows.
- Do not reload lists on every recomposition or tab return.
- Restore navigation state deliberately across process death.

---

## 12. Screen specifications

Each screen below describes the target visual composition. Backend readiness is
tracked in `CAMAI_ANDROID_MASTER_IMPLEMENTATION_PLAN.md` and the status handoff;
this document does not imply that a feature's API exists.

### 12.1 Welcome and authentication

- Background: full-bleed photograph with a bottom-heavy scrim.
- One glass panel centered: 32dp radius, `glassFillStrong` if it contains body
  text; 24dp internal padding.
- Content order: 40dp line logo mark → `displayLarge` serif wordmark → one
  `headlineSmall` sage line → up to three lines of `bodyMedium` `Cream100`.
- Primary pill CTA full width inside the panel: "Create account" or "Continue".
- Secondary text actions below: "Log in", "Continue offline".
- Three dot pagination only if the onboarding truly has three pages.
- Legal copy at the bottom in `labelSmall` `Mist300`, outside the glass.
- Error and validation appear inline, never only as a snackbar.

### 12.2 Home dashboard

- Header: menu icon, centered serif wordmark, notifications icon with badge.
- Search pill + filter button.
- Hero card: "Continue learning" lesson or current skill; 4:5 media on the
  right, left gradient scrim, serif headline, one-line reason, small pill CTA.
- Three dot indicator only if the hero is carousel; otherwise omit.
- Skill tile rail: 5 tiles for the learner's current areas (Exposure,
  Composition, Light, Focus, Color), each with progress.
- Section "Recommended for you" with 3 media cards and a "View all" text
  action.
- Recent activity list: 2–3 rows.
- Floating bottom nav.
- States: loading skeleton matching this layout; empty state invites the first
  lesson; offline banner above the hero with last-sync time; error card with
  retry, never a blank screen.

### 12.3 Smart Camera

- Full-bleed camera preview; `Forest950` letterbox if the aspect ratio requires.
- Top: circular glass back/close, flash and settings icon buttons; optional
  grid toggle.
- Overlay: composition grid (1px `Cream50` at 25%), horizon line (`Lime300`
  when confident).
- Suggestion card above the controls: one suggestion, one-sentence reason,
  "Learn" and "Why" actions. Glass only if it sits over the preview; otherwise
  solid `surfaceContainerHigh`.
- Exposure rail on the side when manual controls are supported.
- Bottom control cluster: gallery thumbnail, shutter 72dp, camera switch.
- Capture feedback: 80ms flash + haptic; no shutter sound unless the user
  enabled it.
- Permission rationale before requesting; denial state explains how to enable
  in Settings and offers a non-camera path.
- Never upload the live feed. Remote analysis is an explicit action.

### 12.4 Learning catalog

- Header with back or menu, centered serif title "Learn", search action.
- Search field and filter chips (Level, Topic, Duration).
- "Continue" card at the top when a lesson is in progress.
- Course sections: 2-column or 3-column media cards depending on width, with
  progress bars and duration.
- Empty state for a filtered result with a clear reset action.
- Keep filters visible while results refresh.

### 12.5 Lesson detail

Adapted from the mockup's product-detail composition:

- Full-bleed lesson image (4:5) at the top with circular glass back and
  bookmark actions.
- Glass sheet over the lower 55–60%: `glassFillStrong` or solid
  `surfaceContainerHighest` on low-end devices.
- `headlineLarge` serif lesson title; `bodyMedium` sage skill subtitle.
- Metadata row: duration, level, exercise count, progress.
- Two-to-four-line summary in `bodyMedium` `Cream100`.
- Four-stat row: Duration, Level, Exercises, Prerequisite.
- Primary pinned action: "Start lesson" or "Resume at 42%".
- Secondary text action: "Preview concepts".
- If backend progress is unavailable, do not fake a resume percentage; show
  "Start lesson".

### 12.6 Photo Lab

- Dark simulation surface, no photograph unless the lab uses one.
- Controls in solid cards: sliders, steppers, segmented modes.
- A single "predicted outcome" preview area with an honest label.
- Deterministic scoring is shown only after submission; never animate to a fake
  score.
- Primary action: "Check result" or "Submit prediction".
- Explain panel uses `tertiary` / Eucalyptus, not lime.

### 12.7 Practice and challenges

- Assignment hero with the subject and constraints.
- Constraint chips (light, subject, time, gear).
- Checklist card with step states.
- Evidence section: capture or upload tiles; upload states are explicit
  (queued, uploading, failed, complete).
- `MEDIA_UPLOAD_FAILED` is shown as its own error with retry; never collapse it
  into a generic network error.
- Primary action: "Submit practice".
- Submission summary uses the multi-item summary anatomy from 12.13.

### 12.8 AI Teacher and critique

- Evidence photo at the top, full width, with a scrim for the header.
- Score badge only when the score is deterministic; otherwise show qualitative
  findings.
- Finding cards: severity icon, short title, evidence crop, explanation.
- Confidence label is always visible; never imply certainty the system does not
  have.
- Actions: "Ask a follow-up", "Practice this", "Save note".
- AI messages are visually distinct from learner messages and always labelled.
- Unavailable state: `warning` or `info` with a clear retry; no fabricated
  critique.

### 12.9 Photo Library

- Header with title and select action.
- Segmented filter (All, Lessons, Practice, Saved) or chips.
- 3-column square grid on phones; 4–6 columns on tablets.
- 8dp gaps; 8dp radius.
- Selection mode: check overlay in `Lime300`; bottom action bar replaces the
  nav.
- Empty state invites the first capture.
- Media viewer: black `Forest950` background, swipe between items, metadata
  sheet.
- Delete requires confirmation; never a silent destructive swipe without undo.

### 12.10 Profile and progress

- Header: avatar, display name, active role, settings action.
- Progress ring for overall mastery, with a plain-language label.
- Stat tiles: lessons completed, practice submitted, streak, skills.
- Section list: Notes, Photo Library, Achievements, Account.
- Grouped rows with 1dp dividers.
- No invented social metrics.

### 12.11 Notes

- Composer at the bottom or top of the list, depending on platform convention.
- Note rows: excerpt, linked lesson/photo, timestamp.
- Empty state explains what notes are for.
- Autosave with a subtle "Saved" indicator; never a blocking dialog.

### 12.12 Settings

- Grouped sections: Account, Camera, Guidance, Notifications, Privacy, Storage,
  About.
- Rows: label, optional description, trailing control.
- Destructive actions (logout, delete account) separated and confirmed.
- Privacy controls state clearly what is stored locally and what is synced.

### 12.13 Multi-item summary (submission queue, export, practice kit)

Adapted from the mockup's cart anatomy, with no commerce semantics:

- Header: circular back, centered serif title.
- Item rows: thumbnail, title, subtitle, count or version, stepper if
  applicable, remove action.
- Optional code/field row for a practice code or export format.
- Summary card: totals are counts, sizes, or estimated durations; the final row
  uses the lime accent.
- Primary pinned CTA: "Submit", "Export", or "Start practice".
- Footer trust line: lock or offline icon with a short honest caption.
- No prices, promo codes, shipping, or payment language.

### 12.14 Universal overlays

- Media viewer: `Forest950`, no chrome except close, share, and metadata.
- Permission rationale: dialog or sheet with a plain reason and one action.
- Offline banner: `warningContainer` with icon, text, and retry; does not cover
  the top bar.
- Update prompt: non-blocking unless the backend requires the new version.

---

## 13. Accessibility

### 13.1 Targets

- WCAG 2.2 AA minimum; AAA where practical for primary text.
- 48×48dp minimum touch targets.
- Complete TalkBack flows for every screen.
- 200% font scale without clipping.
- Reduced-motion support.
- No information conveyed by color alone.

### 13.2 Contrast

- Normal text: 4.5:1 minimum.
- Large text (≥ 24sp regular or ≥ 18.66sp bold): 3:1 minimum.
- Icons and non-text UI: 3:1 minimum.
- Disabled text is exempt but must remain visibly disabled.
- Text on glass over a photo must be verified against the **worst-case** region
  of the image, not the average.
- The measured token table in Section 3.7 is the starting point; runtime
  screenshots must be checked with an eyedropper on the actual composited
  background.

### 13.3 Touch and interaction

- All targets at least 48dp, even when the visual is 24–40dp.
- Spacing between adjacent targets at least 8dp.
- Drag gestures have a non-drag alternative.
- Long-press actions also appear in an overflow menu.
- Focus order is logical and follows reading order.

### 13.4 Semantics

- Buttons expose a role and a label that names the action.
- Icon-only buttons have a content description.
- Decorative images and icons use `null`.
- Compound rows merge semantics and expose one label.
- Custom states use `stateDescription`.
- Selection state uses `selected` semantics, not only color.
- Progress uses `progressBarRangeInfo`.

### 13.5 Font scale

- Rows grow with text; no fixed heights that clip.
- Buttons allow two lines or truncate with an accessible full label.
- Bottom nav labels remain visible or the nav switches to a rail.
- Test all screens at 100%, 130%, 150%, and 200%.

### 13.6 Focus, keyboard, and switch access

- Visible focus indicator: 2dp `Lime300` outline with 2dp offset.
- Focus is never obscured by the IME or nav bar.
- Hardware keyboard: Tab/arrow navigation, Enter activates, Escape closes.
- No keyboard trap.

### 13.7 Motion and vestibular safety

- Honor the system animation scale.
- No parallax, zoom, or large translational motion when reduced motion is on.
- No flashing content above 3 Hz.
- Camera capture feedback is brief and non-repeating.

### 13.8 Testing matrix

| Area | Check |
|---|---|
| Contrast | Token table + runtime composited screenshots |
| TalkBack | Every destination, form, sheet, and error state |
| Font scale | 100/130/150/200% in light and dark |
| Touch | 48dp targets, spacing, reachability |
| Motion | Animation scale 0 and 10 |
| Focus | Keyboard and switch access on phone and tablet |
| Glass | Worst-case image behind text; low-end device performance |

---

## 14. Content and tone

- Voice: calm, precise, encouraging, never childish or salesy.
- Use sentence case. No exclamation marks except in celebratory moments, and
  even then sparingly.
- Use photography terms correctly: exposure, aperture, shutter speed, ISO,
  focal length, composition, light, frame, crop.
- Do not promise outcomes ("Take perfect photos") that the product cannot
  guarantee.
- AI copy is honest: "Suggested", "Based on this frame", "Confidence: medium".
  Never "The AI knows".
- Errors state what happened, why if known, and what to do next. No blame.
- Empty states invite an action; no fake numbers or testimonials.
- Dates use ISO-8601 in data contexts; display dates follow English conventions.
- Numbers use tabular figures where they change.
- No hardcoded user-facing strings; use string resources.

---

## 15. Android and Compose implementation mapping

### 15.1 Token ownership

All tokens live in `:core:designsystem` under
`com.camai.core.designsystem.theme`.

| Concern | Proposed API | Current state |
|---|---|---|
| Color primitives | `CamaiColors.kt` with `Forest*`, `Sage*`, `Lime*`, `Mist*`, `Cream*`, `Eucalyptus*` | Legacy `Ink*`, `Amber*`, `Teal*`, `Slate*`, `Cream*` |
| Color scheme | `CamaiColorScheme.kt`, fixed dark and light | Amber/teal/slate schemes |
| Extended colors | `CamaiExtendedColors` with status roles | Present |
| Typography | `CamaiTypography` with Playfair/Inter families | Platform font, 15 roles |
| Spacing | `CamaiSpacing` | 2/4/8/12/16/24/32/48/64 |
| Shape | `CamaiShapes` + `CamaiRadius` | 4/8/12/20/28 |
| Elevation | `CamaiElevation` | 0/1/3/8 |
| Motion | `CamaiMotion` + `CamaiDurations` | Present; no emphasized easing token |
| Glass | New `CamaiGlass` token object | Not present |
| Icons | `CamaiIcons` size tokens | `IconSize.kt` present |

### 15.2 Semantic mapping to Compose

| Design role | Compose source |
|---|---|
| Background | `MaterialTheme.colorScheme.background` |
| Standard card | `surfaceContainer` |
| Raised card/input | `surfaceContainerHigh` |
| Glass fill | `CamaiGlass.fill` |
| Primary action | `colorScheme.primary` + gradient brush |
| Secondary text | `colorScheme.onSurfaceVariant` |
| Guidance | `colorScheme.tertiary` |
| Status | `CamaiExtendedColors` |
| Screen padding | `CamaiSpacing.screenHorizontal` (to be added) |
| Pill shape | `CamaiShapes.pill` (to be added) |

### 15.3 Component APIs

- `CamaiButton` gains variants: primary gradient, secondary glass, tertiary
  text, destructive, icon, capture.
- `CamaiScreen` supports top bar variants, bottom bar slot, snackbar host, and
  edge-to-edge insets.
- Add `CamaiSearchField`, `CamaiCategoryTile`, `CamaiMediaCard`, `CamaiListRow`,
  `CamaiStatTile`, `CamaiStepper`, `CamaiBottomNav`, `CamaiGlassPanel`,
  `CamaiBottomSheet`, `CamaiProgressRing`, `CamaiStateView`.
- Every component accepts `modifier` last and exposes previews.

### 15.4 Theme and dynamic color

- `CamaiTheme` uses fixed `CamaiDarkColorScheme` and `CamaiLightColorScheme`.
- Dynamic color is disabled; do not reference `dynamicDarkColorScheme`.
- Dark is the default presentation; light follows the system only when the
  product enables it. If light is not enabled at launch, document that
  explicitly in the theme.

### 15.5 Typography implementation

- Bundle Playfair Display and Inter as static or variable fonts in
  `core/designsystem/src/main/res/font` once approved.
- Define `FontFamily` objects in `Type.kt`.
- Keep the platform default as the fallback until fonts are bundled.
- Do not rely on downloadable fonts at runtime for the primary UI.

### 15.6 Glass and performance

- `Modifier.blur(24.dp)` only on API 31+.
- On API 26–30, use `glassFillStrong` and no blur.
- Never blur a live camera preview; use a scrim.
- Do not animate blur.
- Limit glass layers to two per screen.
- Test on a mid-range device and record frame timing before release.
- Use `graphicsLayer` for parallax only when motion is enabled.

### 15.7 Previews and tests

- Provide `@Preview` for every reusable component in light, dark, and 200%
  font scale where practical.
- Add token tests that assert the semantic roles resolve to the expected
  primitives.
- Add screenshot tests for the welcome, home hero, lesson sheet, bottom nav,
  and universal states.
- Test contrast at the composited level for glass surfaces.

### 15.8 What this document does not authorize

- It does not authorize rewriting `core/designsystem` today.
- It does not authorize adding font assets, glass utilities, or new
  dependencies as a side effect of reading it.
- Migration is a separate, scoped task with tests, as required by
  `AGENTS.md` Section 16 and 22.

---

## 16. Visual QA checklist

Before a screen is considered visually complete:

- [ ] One clear primary action; the lime accent is not duplicated.
- [ ] The photograph is the visual focus; chrome does not compete.
- [ ] All colors come from semantic tokens; no hex literals in feature code.
- [ ] All spacing comes from the scale; no one-off values.
- [ ] All radii come from the scale; nested corners are correct.
- [ ] Serif is used only at 22sp and above; no serif body or data.
- [ ] Body line length is within 30–42 characters on phones.
- [ ] Contrast passes for text, icons, and controls, including over glass.
- [ ] Glass appears at most twice and only over media or chrome.
- [ ] Text over glass has a strong fill or scrim.
- [ ] Touch targets are at least 48dp.
- [ ] Focus is visible and not obscured.
- [ ] 200% font scale does not clip or overlap.
- [ ] Reduced motion produces an instant, complete state.
- [ ] Loading, empty, error, offline, and pending states exist.
- [ ] No invented statistics, EXIF, scores, or progress.
- [ ] Icons are one family, consistent stroke, no emoji.
- [ ] Images are real, correctly cropped, and have descriptions.
- [ ] Bottom nav has at most five labelled destinations.
- [ ] The screen matches the Evergreen Glass principles, not a generic template.

---

## 17. Migration from the retired design system

### 17.1 What changed and why

`DESIGN_SYSTEM.md` v1.3 was the approved Premium Dark authority built on a warm
ink/amber palette with no glass and no serif. On 2026-11-14 the product owner
decided that the Leafora reference (`sample.jpg`) is the main visual reference:
deep forest green, sage-lime accents, frosted glass over media, and editorial
serif display. `DESIGN_SYSTEM.md` was removed and this document replaces it.

This is a deliberate reversal of several earlier decisions:

| Earlier decision | Current decision |
|---|---|
| Amber primary | Sage-lime primary |
| Warm ink neutrals | Forest green neutrals |
| No glass | Glass permitted over media/chrome, with limits |
| No serif | Serif for display and titles only |
| Slate secondary | Sage secondary, Eucalyptus guidance |
| No gradient CTA | Defined lime gradient CTA |
| Bottom nav solid | Floating glass nav |

The product behavior, architecture, and accessibility bar do not change.

### 17.2 Current implementation gap

Verified against source on 2026-11-14:

| Area | Current | Target | Gap |
|---|---|---|---|
| Color primitives | Ink/Amber/Teal/Slate/Cream | Forest/Sage/Lime/Mist/Cream/Eucalyptus | Full replacement |
| Semantic scheme | Amber primary, slate secondary, teal tertiary | Lime primary, sage secondary, eucalyptus tertiary | Full replacement |
| Typography | Platform font, 15 roles | Playfair Display + Inter, revised scale | Font bundling + role update |
| Spacing | 2/4/8/12/16/24/32/48/64 | Adds 20/40/80 | Add three tokens |
| Shape | 4/8/12/20/28 | Adds 16/24/32/pill | Add four shapes |
| Elevation | 0/1/3/8 | 0/1/2/3/4 semantic levels | Remap |
| Motion | 0/120/200/300/400 | Adds emphasized easing and spring specs | Add easing tokens |
| Glass | None | Glass tokens + fallback | New |
| Bottom nav | Not implemented | Floating glass nav | New, gated by IA |
| Buttons | Primary/secondary/text | Add gradient, glass, icon, destructive, capture | Extend |

Do not treat the target column as implemented. The gap is a planned migration.

### 17.3 Legacy section map

Use this map when an older document references `DESIGN_SYSTEM.md`:

| Retired section | Read here |
|---|---|
| §1 Executive summary | §1 Design language |
| §2 Reference image analysis | §2 Reference image analysis |
| §3 Design principles | §1.3 |
| §4 Color system | §3 Color system |
| §5 Typography | §4 Typography |
| §6 Spacing and layout | §5 Spacing and layout |
| §7 Shapes and elevation | §6 Shape, elevation, and glass |
| §8 Iconography | §7 Iconography |
| §9 Component design system | §9 Component system |
| §10 Photography components | §9.15 |
| §11 Navigation | §11 Navigation |
| §12 Screen specifications | §12 Screen specifications |
| §13 Motion | §10 Motion |
| §14 Accessibility | §13 Accessibility |
| §15 Content | §14 Content and tone |
| §16 Implementation | §15 Implementation mapping |
| §17–§21 Planning/decision records | Historical; superseded by this migration section |

### 17.4 Migration order

1. Replace color primitives and both color schemes; add token tests.
2. Add spacing, shape, elevation, and motion tokens.
3. Bundle fonts and update the type scale; verify fallback first.
4. Add glass tokens and the API 31+ fallback path.
5. Extend `CamaiButton`, `CamaiScreen`, and add the shared components.
6. Add the floating bottom navigation when the IA task authorizes it.
7. Run contrast, TalkBack, font-scale, reduced-motion, and performance
   verification.
8. Update `DESIGN.md` statuses and the implementation plan evidence.

Each step is a separate scoped task. Do not combine them into an unrelated
change.

### 17.5 Open decisions

| ID | Question | Default if not decided |
|---|---|---|
| DD-01 | Bundle fonts at launch or use platform fallback first? | Platform fallback first; bundle in the type task |
| DD-02 | Is light mode shipped at launch or dark-only? | Dark primary; keep the light scheme defined and tested |
| DD-03 | Is the floating glass nav used on all phones or only on media-rich screens? | Media-rich screens; solid surface elsewhere |
| DD-04 | Serif wordmark vs. a drawn logotype? | Serif wordmark until brand assets exist |
| DD-05 | Glass blur on camera-adjacent screens? | No blur over live preview; solid scrim only |

---

## 18. Change log

| Version | Date | Change |
|---|---|---|
| 1.0 | 2026-11-14 | Initial Evergreen Glass authority. Derived from `ignoreAssets/sample.jpg`; supersedes and removes `DESIGN_SYSTEM.md` v1.3. Defines palette, typography, spacing, shape, glass, components, screens, motion, accessibility, and migration. |