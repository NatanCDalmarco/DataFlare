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
        borderRadius: 4,
        px: compact ? 2 : 3,
        py: compact ? 2.5 : 3.5,
        backgroundColor: 'rgba(255,255,255,0.52)',
        border: '1px dashed rgba(23, 55, 48, 0.14)',
      }}
    >
      <Box
        sx={{
          display: 'grid',
          placeItems: 'center',
          width: compact ? 42 : 52,
          height: compact ? 42 : 52,
          borderRadius: compact ? 3 : 3.5,
          color: 'primary.main',
          backgroundColor: 'rgba(15, 118, 110, 0.08)',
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