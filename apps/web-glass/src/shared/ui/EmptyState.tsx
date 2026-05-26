import InboxRounded from '@mui/icons-material/InboxRounded'
import type { ReactNode } from 'react'
import { Box, Stack, Typography } from '@mui/material'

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
        background: 'linear-gradient(180deg, rgba(255,255,255,0.9), rgba(249,251,255,0.82))',
        border: '1px solid rgba(189, 201, 225, 0.54)',
        boxShadow: '0 12px 28px rgba(27, 46, 79, 0.06)',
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
          background: 'linear-gradient(180deg, rgba(236,245,255,0.96), rgba(255,255,255,0.82))',
          boxShadow: '0 8px 18px rgba(27, 46, 79, 0.05)',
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