import TrendingUpRounded from '@mui/icons-material/TrendingUpRounded'
import { Box, Button, Card, CardContent, Chip, Stack, Typography } from '@mui/material'
import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { Link as RouterLink } from 'react-router-dom'
import { useAuth } from '../../auth/application/AuthProvider'
import { getNavigationItemsForRoles } from '../../../app/navigation'
import { PageHeader } from '../../../shared/ui/PageHeader'

const trend = [
  { name: 'Mon', events: 5, approvals: 2 },
  { name: 'Tue', events: 8, approvals: 4 },
  { name: 'Wed', events: 7, approvals: 3 },
  { name: 'Thu', events: 9, approvals: 5 },
  { name: 'Fri', events: 11, approvals: 6 },
]

export function DashboardPage() {
  const { currentUser } = useAuth()
  const accessibleModules = getNavigationItemsForRoles(currentUser?.roles ?? [])
  const quickActions = accessibleModules.filter((item) => item.path !== '/').slice(0, 4)
  const metrics = [
    {
      label: 'Roles',
      value: currentUser?.roles.join(' · ') ?? 'Authenticated',
      note: 'Current scope',
    },
    {
      label: 'Workspaces',
      value: `${accessibleModules.length}`,
      note: 'Available now',
    },
    {
      label: 'Session',
      value: 'Live',
      note: 'Connected',
    },
  ]

  return (
    <Stack spacing={3}>
      <PageHeader
        eyebrow="Glass overview"
        title={`Welcome back, ${currentUser?.displayName ?? 'operator'}`}
        description="A calmer shell with less visual noise and easier reading across the operational modules."
      />

      <Stack direction={{ xs: 'column', xl: 'row' }} spacing={2} sx={{ justifyContent: 'space-between', alignItems: { xl: 'flex-end' }, pb: 2.5, borderBottom: '1px solid', borderColor: 'divider' }}>
        <Stack spacing={0.65}>
          <Typography variant="overline" color="primary.main">
            Today
          </Typography>
          <Typography variant="h5">Ready for work</Typography>
          <Typography color="text.secondary">The main workspace stays matte and readable while actions remain one click away.</Typography>
        </Stack>
        <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
          <Chip label={`${accessibleModules.length} modules`} color="secondary" />
          <Chip label={`${currentUser?.roles.length ?? 0} roles`} />
          <Chip label="Backend live" />
        </Stack>
      </Stack>

      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: 'repeat(3, minmax(0, 1fr))' }, gap: 2.5 }}>
        {metrics.map((metric) => (
          <Card key={metric.label} sx={{ height: '100%', borderRadius: '26px' }}>
            <CardContent>
              <Stack spacing={1.5}>
                <Typography variant="overline" color="text.secondary">
                  {metric.label}
                </Typography>
                <Typography variant="h5">{metric.value}</Typography>
                <Typography color="text.secondary">{metric.note}</Typography>
              </Stack>
            </CardContent>
          </Card>
        ))}
      </Box>

      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', xl: 'minmax(0, 1.8fr) minmax(340px, 1fr)' }, gap: 2.5 }}>
        <Card sx={{ borderRadius: '30px' }}>
          <CardContent>
            <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} sx={{ mb: 2, justifyContent: 'space-between' }}>
              <Box>
                <Typography variant="h5">Weekly registration pulse</Typography>
                <Typography color="text.secondary">
                  Registration versus approvals this week.
                </Typography>
              </Box>
              <Chip icon={<TrendingUpRounded />} label="Recharts ready" color="secondary" />
            </Stack>
            <Box sx={{ height: 320 }}>
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={trend} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
                  <defs>
                    <linearGradient id="eventsGradient" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#4a7dff" stopOpacity={0.42} />
                      <stop offset="95%" stopColor="#4a7dff" stopOpacity={0.02} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid stroke="rgba(255, 255, 255, 0.06)" vertical={false} />
                  <XAxis dataKey="name" axisLine={false} tickLine={false} />
                  <YAxis axisLine={false} tickLine={false} />
                  <Tooltip />
                  <Area type="monotone" dataKey="events" stroke="#7a9cff" fill="url(#eventsGradient)" strokeWidth={3} />
                  <Area type="monotone" dataKey="approvals" stroke="#ff965f" fillOpacity={0} strokeWidth={2} />
                </AreaChart>
              </ResponsiveContainer>
            </Box>
          </CardContent>
        </Card>

        <Card sx={{ borderRadius: '30px' }}>
          <CardContent>
            <Stack spacing={2}>
              <Typography variant="h5">Jump back into work</Typography>
              <Typography color="text.secondary">
                Open a workspace.
              </Typography>
              <Stack spacing={1.25}>
                {quickActions.length > 0 ? (
                  quickActions.map((item, index) => (
                    <Button
                      key={item.path}
                      component={RouterLink}
                      to={item.path}
                      variant={index === 0 ? 'contained' : 'text'}
                      startIcon={<item.icon />}
                      sx={{ justifyContent: 'flex-start' }}
                    >
                      {item.label}
                    </Button>
                  ))
                ) : (
                  <Chip label="No additional workspaces are available for this session yet." sx={{ justifyContent: 'flex-start' }} />
                )}
              </Stack>
            </Stack>
          </CardContent>
        </Card>
      </Box>
    </Stack>
  )
}