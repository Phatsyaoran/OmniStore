export const THEME_PRESETS = {
  minimal: {
    id: 'minimal',
    label: 'Tối giản',
    description: 'Tinh gọn, thoáng mắt, làm nổi bật sản phẩm',
    previewColors: ['#fafaf9', '#18181b', '#b45309'],
    defaults: {
      themePreset: 'minimal',
      primaryColor: '#18181b',
      accentColor: '#b45309',
      backgroundColor: '#fafaf9',
      surfaceColor: '#ffffff',
      textColor: '#18181b',
      fontFamily: 'Be Vietnam Pro',
      borderRadius: 12,
      layoutStyle: 'grid'
    }
  },
  'tech-dark': {
    id: 'tech-dark',
    label: 'Tối màu công nghệ',
    description: 'Nền tối sâu, điểm nhấn neon sắc nét',
    previewColors: ['#090d16', '#38bdf8', '#818cf8'],
    defaults: {
      themePreset: 'tech-dark',
      primaryColor: '#38bdf8',
      accentColor: '#818cf8',
      backgroundColor: '#090d16',
      surfaceColor: '#111827',
      textColor: '#f8fafc',
      fontFamily: 'Space Grotesk',
      borderRadius: 10,
      layoutStyle: 'grid'
    }
  },
  streetwear: {
    id: 'streetwear',
    label: 'Cá tính đường phố',
    description: 'Tương phản mạnh, viền đậm, năng động',
    previewColors: ['#f4f4f0', '#111111', '#ff3b30'],
    defaults: {
      themePreset: 'streetwear',
      primaryColor: '#111111',
      accentColor: '#ff3b30',
      backgroundColor: '#f4f4f0',
      surfaceColor: '#ffffff',
      textColor: '#111111',
      fontFamily: 'Space Grotesk',
      borderRadius: 4,
      layoutStyle: 'grid'
    }
  },
  pastel: {
    id: 'pastel',
    label: 'Nhẹ nhàng pastel',
    description: 'Ấm áp, bo tròn mềm mại, thân thiện',
    previewColors: ['#fbf8f3', '#5c7457', '#d9826c'],
    defaults: {
      themePreset: 'pastel',
      primaryColor: '#5c7457',
      accentColor: '#d9826c',
      backgroundColor: '#fbf8f3',
      surfaceColor: '#ffffff',
      textColor: '#2e2925',
      fontFamily: 'Quicksand',
      borderRadius: 20,
      layoutStyle: 'editorial'
    }
  }
}

export const FONT_OPTIONS = [
  'Be Vietnam Pro',
  'Space Grotesk',
  'Quicksand',
  'Inter',
  'Playfair Display'
]

export const COLOR_SWATCHES = [
  '#18181b',
  '#2563eb',
  '#38bdf8',
  '#7c3aed',
  '#e11d48',
  '#ff3b30',
  '#d97706',
  '#5c7457',
  '#0f766e',
  '#db2777'
]

function hexToRgb(hex) {
  if (!hex || typeof hex !== 'string') return { r: 24, g: 24, b: 27 }
  const clean = hex.replace('#', '')
  const full = clean.length === 3
    ? clean.split('').map((c) => c + c).join('')
    : clean
  const num = parseInt(full, 16)
  if (Number.isNaN(num)) return { r: 24, g: 24, b: 27 }
  return {
    r: (num >> 16) & 255,
    g: (num >> 8) & 255,
    b: num & 255
  }
}

export function getContrastText(hex) {
  const { r, g, b } = hexToRgb(hex)
  const luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255
  return luminance > 0.62 ? '#111827' : '#ffffff'
}

export function buildThemeStyle(themeConfig) {
  const presetKey = themeConfig?.themePreset || 'minimal'
  const fallback = THEME_PRESETS[presetKey]?.defaults || THEME_PRESETS.minimal.defaults
  const t = { ...fallback, ...(themeConfig || {}) }
  const isDark = presetKey === 'tech-dark'
  const primaryRgb = hexToRgb(t.primaryColor)
  const accentRgb = hexToRgb(t.accentColor)
  const radius = Number.isFinite(Number(t.borderRadius)) ? Number(t.borderRadius) : 12

  return {
    '--brand-primary': t.primaryColor,
    '--brand-primary-contrast': getContrastText(t.primaryColor),
    '--brand-primary-soft': `rgba(${primaryRgb.r}, ${primaryRgb.g}, ${primaryRgb.b}, ${isDark ? 0.18 : 0.1})`,
    '--brand-accent': t.accentColor,
    '--brand-accent-contrast': getContrastText(t.accentColor),
    '--brand-accent-soft': `rgba(${accentRgb.r}, ${accentRgb.g}, ${accentRgb.b}, ${isDark ? 0.2 : 0.12})`,
    '--brand-bg': t.backgroundColor,
    '--brand-surface': t.surfaceColor,
    '--brand-surface-alt': isDark ? '#1e293b' : '#f4f4f5',
    '--brand-text': t.textColor,
    '--brand-muted': isDark ? '#94a3b8' : '#64748b',
    '--brand-border': isDark
      ? 'rgba(148, 163, 184, 0.18)'
      : presetKey === 'streetwear'
        ? '#111111'
        : 'rgba(15, 23, 42, 0.1)',
    '--brand-radius': `${radius}px`,
    '--brand-radius-sm': `${Math.max(4, Math.round(radius * 0.65))}px`,
    '--brand-radius-pill': presetKey === 'streetwear' ? `${Math.min(6, radius)}px` : '999px',
    '--brand-font': `'${t.fontFamily || 'Be Vietnam Pro'}', system-ui, -apple-system, sans-serif`
  }
}
