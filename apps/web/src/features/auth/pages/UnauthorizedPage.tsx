import { Button, Stack } from '@mui/material'
import { Link as RouterLink } from 'react-router-dom'
import { PageHeader } from '../../../shared/ui/PageHeader'

export function UnauthorizedPage() {
  return (
    <Stack spacing={3}>
      <PageHeader
        eyebrow="Authorization"
        title="This area is outside your current role scope"
        description="The authenticated shell is active, but this route is reserved for a different role set. Use the overview page or a visible navigation section instead."
      />
      <Button component={RouterLink} to="/" variant="contained" sx={{ width: 'fit-content' }}>
        Return to overview
      </Button>
    </Stack>
  )
}
