import { Stack, Typography } from '@mui/material'

type PageHeaderProps = {
  eyebrow: string
  title: string
  description: string
}

export function PageHeader({ eyebrow, title, description }: PageHeaderProps) {
  return (
    <Stack spacing={1.5} sx={{ mb: { xs: 2.75, md: 3.5 }, maxWidth: 860 }}>
      <Typography variant="overline" color="primary.main" sx={{ letterSpacing: '0.18em' }}>
        {eyebrow}
      </Typography>
      <Typography variant="h3" sx={{ maxWidth: 780 }}>
        {title}
      </Typography>
      <Typography variant="body1" color="text.secondary" sx={{ maxWidth: 760 }}>
        {description}
      </Typography>
    </Stack>
  )
}