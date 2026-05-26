import { Box, Card, CardContent, Chip, Stack, Typography } from '@mui/material'
import { PageHeader } from './PageHeader'

type ModulePlaceholderProps = {
  eyebrow: string
  title: string
  description: string
  checkpoints: string[]
}

export function ModulePlaceholder({ eyebrow, title, description, checkpoints }: ModulePlaceholderProps) {
  return (
    <Stack spacing={3}>
      <PageHeader eyebrow={eyebrow} title={title} description={description} />
      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: 'repeat(2, minmax(0, 1fr))' }, gap: 2.5 }}>
        {checkpoints.map((checkpoint) => (
          <Card key={checkpoint}>
            <CardContent>
              <Stack spacing={1.5}>
                <Chip label="Planned surface" size="small" color="primary" sx={{ width: 'fit-content' }} />
                <Typography variant="h6">{checkpoint}</Typography>
                <Typography color="text.secondary">
                  This route exists to stabilize layout, navigation, and future module ownership before business workflows are implemented.
                </Typography>
              </Stack>
            </CardContent>
          </Card>
        ))}
      </Box>
    </Stack>
  )
}