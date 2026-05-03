---
name: Plant Health Design System
colors:
  surface: '#f4fbf4'
  surface-dim: '#d4dcd5'
  surface-bright: '#f4fbf4'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#eef6ee'
  surface-container: '#e8f0e9'
  surface-container-high: '#e3eae3'
  surface-container-highest: '#dde4dd'
  on-surface: '#161d19'
  on-surface-variant: '#3c4a42'
  inverse-surface: '#2b322d'
  inverse-on-surface: '#ebf3eb'
  outline: '#6c7a71'
  outline-variant: '#bbcabf'
  surface-tint: '#006c49'
  primary: '#006c49'
  on-primary: '#ffffff'
  primary-container: '#10b981'
  on-primary-container: '#00422b'
  inverse-primary: '#4edea3'
  secondary: '#505f76'
  on-secondary: '#ffffff'
  secondary-container: '#d0e1fb'
  on-secondary-container: '#54647a'
  tertiary: '#a43a3a'
  on-tertiary: '#ffffff'
  tertiary-container: '#fc7c78'
  on-tertiary-container: '#711419'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#6ffbbe'
  primary-fixed-dim: '#4edea3'
  on-primary-fixed: '#002113'
  on-primary-fixed-variant: '#005236'
  secondary-fixed: '#d3e4fe'
  secondary-fixed-dim: '#b7c8e1'
  on-secondary-fixed: '#0b1c30'
  on-secondary-fixed-variant: '#38485d'
  tertiary-fixed: '#ffdad7'
  tertiary-fixed-dim: '#ffb3af'
  on-tertiary-fixed: '#410005'
  on-tertiary-fixed-variant: '#842225'
  background: '#f4fbf4'
  on-background: '#161d19'
  surface-variant: '#dde4dd'
typography:
  display:
    fontFamily: Inter
    fontSize: 36px
    fontWeight: '700'
    lineHeight: '1.2'
    letterSpacing: -0.02em
  h1:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: '1.3'
  h2:
    fontFamily: Inter
    fontSize: 20px
    fontWeight: '600'
    lineHeight: '1.4'
  h3:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '600'
    lineHeight: '1.5'
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: '1.6'
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: '1.5'
  body-sm:
    fontFamily: Inter
    fontSize: 13px
    fontWeight: '400'
    lineHeight: '1.5'
  label-md:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '600'
    lineHeight: '1.2'
    letterSpacing: 0.02em
  label-sm:
    fontFamily: Inter
    fontSize: 11px
    fontWeight: '500'
    lineHeight: '1.1'
rounded:
  sm: 0.125rem
  DEFAULT: 0.25rem
  md: 0.375rem
  lg: 0.5rem
  xl: 0.75rem
  full: 9999px
spacing:
  base: 8px
  xs: 4px
  sm: 8px
  md: 16px
  lg: 24px
  xl: 32px
  gutter: 16px
  margin: 24px
---

## Brand & Style

This design system is built on the principles of **Modern Corporate Minimalism**, specifically tailored for the intersection of agricultural science and high-performance software. It evokes the reliability of a laboratory and the efficiency of a world-class productivity tool like Airtable or Notion.

The target audience consists of agronomists, greenhouse managers, and researchers who require a high-density, data-driven environment that remains legible under various lighting conditions. The UI prioritizes clarity over decoration, using whitespace as a functional separator to reduce cognitive load during complex diagnostic tasks. The emotional response is one of "calm authority"—the system feels like a precise instrument that is both powerful and easy to master.

## Colors

The palette is anchored by **Emerald Green (#10B981)**, representing both the biological subject matter and the "active/brand" state. The background architecture utilizes a clean White and Light Gray scale to create a "paper-like" workspace common in SaaS environments.

Functional colors are critical for immediate diagnostic feedback:
- **Soft Reds:** Used for disease detection, alerts, and critical issues.
- **Sage Greens:** Used for healthy states, employing a lower-contrast background with dark text to ensure it remains distinct from the vibrant primary brand green.
- **Amber:** Reserved for pending scans, warnings, or processing states.
- **Neutrals:** A range of Slate grays provides a balanced hierarchy for text, icons, and borders.

## Typography

The design system utilizes **Inter** for all interfaces. Inter’s tall x-height and neutral character make it ideal for high-density data tables and technical plant descriptions.

Hierarchy is established through weight and color rather than drastic size changes. Most interface text resides at the 14px (Body MD) level to maximize information density. Display and H1 styles are reserved for dashboard overviews and report titles. Small labels (11px-12px) should be used for metadata and pill-shaped tags to maintain a compact, "software" aesthetic.

## Layout & Spacing

The design system follows a **Fluid Grid** model with fixed-width sidebars. The layout is divided into a "Workspace" area that stretches to accommodate wide data tables, and a "Navigation" area that remains constant.

A strict 8px spacing rhythm is enforced across the system. Components should align to this grid to ensure visual harmony. Use 16px gutters between data cards and 24px outer margins for main page containers. Within complex forms or tables, the spacing can be reduced to 4px (XS) to allow for the display of comprehensive diagnostic details without excessive scrolling.

## Elevation & Depth

This design system uses **Tonal Layering** combined with **Subtle Ambient Shadows** to define hierarchy. 

1.  **Base Layer:** The main canvas uses `background_subtle` (#F9FAFB).
2.  **Surface Layer:** Content cards, sidebars, and data containers use `background_main` (#FFFFFF). These surfaces are defined by a 1px border (`#E5E7EB`).
3.  **Elevation Levels:** 
    *   **Level 0 (Flat):** Tables and grid items, defined only by borders.
    *   **Level 1 (Subtle):** Hover states for cards and navigation items, using a soft shadow (0px 1px 3px rgba(0,0,0,0.1)).
    *   **Level 2 (Overlay):** Modals, dropdowns, and popovers, using a more diffused shadow (0px 10px 15px -3px rgba(0,0,0,0.1)).

This approach avoids "heavy" interfaces, keeping the focus entirely on the plant images and diagnostic data.

## Shapes

The design system uses a **Soft** shape language. A standard radius of **8px (0.5rem)** is applied to main containers, cards, and input fields to soften the "technical" edge of the data. 

Pill-shaped elements (Full Radius) are reserved specifically for status tags (e.g., "Healthy," "Diseased," "Processing"). This distinct shape differentiation allows users to scan a list and immediately identify status indicators among other square-cornered or slightly rounded data points.

## Components

- **Buttons:** Primary buttons use a solid Emerald Green fill with white text. Secondary buttons use a white fill with a 1px gray border. All buttons have 8px rounded corners and 14px medium-weight text.
- **Chips / Tags:** Pill-shaped with a 100px border radius. Use subtle background tints (e.g., Soft Red background with Dark Red text) to indicate health status.
- **Lists / Tables:** Airtable-inspired. Row heights are tight (32px-40px). Cell borders are 1px light gray. Headers are 12px uppercase bold with a subtle gray background.
- **Input Fields:** 8px rounded corners, 1px border, 14px text. Focus states should use a 2px Emerald Green ring.
- **Cards:** White background, 8px radius, 1px border. Used for plant profiles or individual disease reports.
- **Image Preview:** A specialized component for plant photography with a subtle inner stroke to ensure white leaves or bright backgrounds don't bleed into the UI.
- **Diagnostic Timeline:** A vertical list component with thin gray lines connecting nodes, used to track the progression of a plant's health over time.