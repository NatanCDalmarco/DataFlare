import type { ReactNode } from 'react'
import { Box, Card, CardContent, CircularProgress, Stack, Typography } from '@mui/material'

type AppStateScreenProps = {
  title: string
  description: string
  loading?: boolean
  actions?: ReactNode
}

export function AppStateScreen({ title, description, loading = false, actions }: AppStateScreenProps) {
  return (
    <Box
      sx={{
        minHeight: '100vh',
        display: 'grid',
        placeItems: 'center',
        px: 2,
        background:
          'radial-gradient(circle at top, rgba(15,118,110,0.14), transparent 34%), linear-gradient(180deg, rgba(247,243,236,0.84), rgba(255,255,255,1))',
      }}
    >
      <Card sx={{ width: '100%', maxWidth: 560 }}>
        <CardContent sx={{ p: { xs: 3, md: 4 } }}>
          <Stack spacing={2.5} sx={{ alignItems: 'flex-start' }}>
            {loading ? <CircularProgress size={28} /> : null}
            <Box>
              <Typography variant="h4">{title}</Typography>
              <Typography color="text.secondary" sx={{ mt: 1 }}>
                {description}
              </Typography>
            </Box>
            {actions}
          </Stack>
        </CardContent>
      </Card>
    </Box>
  )
}
