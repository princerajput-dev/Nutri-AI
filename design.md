# Nutri Ai — Design System

## 1. Color Palette

### Base & Surface
- **Canvas Base**: `#EEF0F4` (100%)
- **Primary Card Surface**: `#FFFFFF` (68%–75%)
- **Elevated Surface (Nav Bar / Active Pill)**: `#FFFFFF` (82%)
- **Chip / Secondary Pill Surface**: `#FFFFFF` (50%)

### Ambient Background Orbs
- **Orb 1 (Warm Peach)**: `#FDE2CE` (55%)
- **Orb 2 (Sky Blue)**: `#D4E6F9` (55%)
- **Orb 3 (Soft Lavender)**: `#E4E0F5` (40%)

### Accents & Semantics
- **Primary Accent (Vibrant Orange)**: `#F97316` (100%)
- **Primary Accent Deep**: `#EA580C` (100%)
- **Primary Accent Light**: `#FB923C` (100%)
- **Primary Soft Tint / Halo**: `#F97316` (12%–18%) / `#FFF2E8` (100%)
- **Neutral Track**: `#EFEFEF` (100%)

### Typography & Borders
- **Text Primary**: `#18181B` (100%)
- **Text Secondary / Muted**: `#6B7280` (100%)
- **Hairline Border (Static)**: `#E6E8EC` (100%, `1.dp`)
- **Glass Border Highlight (Top-Left)**: `#FFFFFF` (85%–90%, `1.dp`)
- **Glass Border Shadow Edge (Bottom-Right)**: `#D1D5DB` (35%, `1.dp`)

## 2. Theme System

- **Theme Style**: Light-first minimalist, edge-to-edge layout
- **Typography**: Geometric sans-serif with tabular numerals for metrics, dates, and timers
  - Hero Metric: `34.sp`, Bold
  - Screen Title: `22.sp`, Bold
  - Top Bar Title: `18.sp`, SemiBold
  - Body / Subtitle: `14.sp`, Regular / Medium
- **Corner Radii**:
  - Main Cards (`Today's Nutrition`, `Fasting`, `Premium Banner`, `Settings Group`): `26.dp` (`24.dp`–`28.dp`)
  - Agenda / List Rows: `18.dp` (`16.dp`–`20.dp`)
  - Floating Bottom Navigation Bar: `32.dp`–`36.dp` (capsule)
  - Chips, Toggles, Badges, Action Pills: `999.dp` (full pill / circle)
- **Touch Targets**: Minimum `48.dp`
- **Active Nav Indicator**: `48.dp` solid `#F97316` circle with white icon and soft orange ambient glow (`35%` opacity)

## 3. Glassmorphic Theme & Gradients

### Gradients
- **Ambient Mesh Background**: Radial gradients over `#EEF0F4`
  - Top-left: `#FDE2CE` (55%) → Transparent
  - Mid-right: `#D4E6F9` (55%) → Transparent
  - Bottom-center: `#E4E0F5` (40%) → Transparent
- **Glass Card Fill**: Diagonal linear gradient from `#FFFFFF` (78%) top-left to `#FFFFFF` (56%) bottom-right
- **Glass Card Border**: Diagonal linear gradient from `#FFFFFF` (90%) top-left to `#FFFFFF` (30%) bottom-right
- **Floating Bottom Bar Fill**: Vertical linear gradient from `#FFFFFF` (86%) top to `#FFFFFF` (70%) bottom
- **Upgrade To Premium Banner**: Linear gradient from `#FDE8D7` (Warm Peach) → `#FFFFFF` (85%) → `#DCEBFA` (Soft Sky Blue)
- **Fasting Progress Arc**: Sweep gradient from `#FB923C` → `#F97316` → `#EA580C`

### Blur & Elevation
- **Backdrop Blur**:
  - Main Cards & Chips: `16.dp`–`20.dp`
  - Floating Bottom Navigation Bar: `24.dp`–`28.dp`
  - Fallback (older Android versions without blur): `#FFFFFF` at `88%` opacity
- **Shadows**:
  - Soft Ambient Shadow: `#1F2937` at `4%` ambient / `6%` spot, elevation `8.dp`–`12.dp`
  - Active Orange Nav Glow: `#F97316` at `35%` spot color

