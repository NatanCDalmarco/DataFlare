import { Stack, Typography } from '@mui/material'

type PageHeaderProps = {
  eyebrow: string
  title: string
  description: string
}

export function PageHeader({ eyebrow, title, description }: PageHeaderProps) {
  return (
    <Stack spacing={1.15} sx={{ mb: { xs: 2.5, md: 3 }, maxWidth: 900 }}>
      <Typography variant="overline" color="primary.main" sx={{ letterSpacing: '0.18em' }}>
        {eyebrow}
      </Typography>
      <Typography variant="h3" sx={{ maxWidth: 820 }}>
        {title}
      </Typography>
      <Typography variant="body1" color="text.secondary" sx={{ maxWidth: 720 }}>
        {description}
      </Typography>
    </Stack>
  )
}