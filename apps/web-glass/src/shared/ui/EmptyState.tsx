import InboxRounded from '@mui/icons-material/InboxRounded'
import type { ReactNode } from 'react'
import { Box, Stack, Typography } from '@mui/material'
import { alpha, useTheme } from '@mui/material/styles'

type EmptyStateProps = {
  title: string
  description: string
  action?: ReactNode
  icon?: ReactNode
  compact?: boolean
  align?: 'left' | 'center'
}

export function EmptyState({ title, description, action, icon, compact = false, align = 'center' }: EmptyStateProps) {
  const centered = align === 'center'
  const theme = useTheme()
  const isDark = theme.palette.mode === 'dark'

  const surfaceBackground = isDark
    ? `linear-gradient(180deg, ${alpha(theme.palette.background.paper, 0.98)}, ${alpha('#11161f', 0.96)})`
    : `linear-gradient(180deg, ${alpha('#ffffff', 0.96)}, ${alpha('#f6f8f7', 0.92)})`

  const surfaceBorder = isDark
    ? `1px solid ${alpha(theme.palette.primary.light, 0.2)}`
    : `1px solid ${alpha(theme.palette.primary.dark, 0.12)}`

  const surfaceShadow = isDark
    ? '0 18px 34px rgba(6, 10, 18, 0.24)'
    : '0 16px 36px rgba(20, 34, 29, 0.08)'

  const iconBackground = isDark
    ? `linear-gradient(180deg, ${alpha(theme.palette.primary.main, 0.2)}, ${alpha(theme.palette.background.paper, 0.9)})`
    : `linear-gradient(180deg, ${alpha(theme.palette.primary.light, 0.28)}, ${alpha('#ffffff', 0.9)})`

  return (
    <Stack
      spacing={compact ? 1.25 : 1.75}
      sx={{
        alignItems: centered ? 'center' : 'flex-start',
        justifyContent: 'center',
        textAlign: centered ? 'center' : 'left',
        borderRadius: 5,
        px: compact ? 2 : 3,
        py: compact ? 2.5 : 3.5,
        background: surfaceBackground,
        border: surfaceBorder,
        boxShadow: surfaceShadow,
        backdropFilter: 'blur(10px)',
      }}
    >
      <Box
        sx={{
          display: 'grid',
          placeItems: 'center',
          width: compact ? 42 : 52,
          height: compact ? 42 : 52,
          borderRadius: compact ? 3.5 : 4,
          color: 'primary.main',
          background: iconBackground,
          border: `1px solid ${alpha(theme.palette.primary.main, isDark ? 0.26 : 0.14)}`,
          boxShadow: isDark ? '0 10px 18px rgba(7, 12, 20, 0.22)' : '0 8px 16px rgba(15, 118, 110, 0.08)',
        }}
      >
        {icon ?? <InboxRounded fontSize={compact ? 'small' : 'medium'} />}
      </Box>
      <Stack spacing={0.5} sx={{ maxWidth: compact ? 480 : 560 }}>
        <Typography variant={compact ? 'h6' : 'h5'}>{title}</Typography>
        <Typography color="text.secondary">{description}</Typography>
      </Stack>
      {action}
    </Stack>
  )
}