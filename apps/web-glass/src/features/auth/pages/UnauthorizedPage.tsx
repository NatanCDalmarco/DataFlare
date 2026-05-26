import { Button, Stack } from '@mui/material'
import { Link as RouterLink } from 'react-router-dom'
import { PageHeader } from '../../../shared/ui/PageHeader'

export function UnauthorizedPage() {
  return (
    <Stack spacing={3} className="content-panel" sx={{ borderRadius: '32px', p: { xs: 2.5, md: 3 } }}>
      <PageHeader
        eyebrow="Authorization"
        title="This surface is outside your current role scope"
        description="This route is not available for your role."
      />
      <Button component={RouterLink} to="/" variant="contained" sx={{ width: 'fit-content' }}>
        Return to overview
      </Button>
    </Stack>
  )
}
