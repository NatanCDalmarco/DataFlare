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
      label: 'Role scope',
      value: currentUser?.roles.join(' · ') ?? 'Authenticated',
      note: 'The shell adapts visible workspaces and actions to the current session.',
    },
    {
      label: 'Available workspaces',
      value: `${accessibleModules.length}`,
      note: 'Quick actions below open the modules you can act on right now.',
    },
    {
      label: 'Session state',
      value: 'Ready for work',
      note: `${currentUser?.displayName ?? 'Operator'} is signed in and connected to the live backend flow.`,
    },
  ]

  return (
    <Stack spacing={3}>
      <PageHeader
        eyebrow="Authenticated shell"
        title={`Welcome back, ${currentUser?.displayName ?? 'operator'}`}
        description="Use this workspace to move quickly into the parts of DataFlare that matter for your role. The goal is a calmer, more directed home surface instead of a generic status page."
      />

      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: 'repeat(3, minmax(0, 1fr))' }, gap: 2.5 }}>
        {metrics.map((metric) => (
          <Card key={metric.label} sx={{ height: '100%' }}>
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
        <Card>
          <CardContent>
            <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} sx={{ mb: 2, justifyContent: 'space-between' }}>
              <Box>
                <Typography variant="h5">Weekly registration pulse</Typography>
                <Typography color="text.secondary">
                  This visual stays lightweight, but it already gives the shell a more operational feel and reserves a space for live reporting summaries later.
                </Typography>
              </Box>
              <Chip icon={<TrendingUpRounded />} label="Recharts ready" color="secondary" />
            </Stack>
            <Box sx={{ height: 320 }}>
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={trend} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
                  <defs>
                    <linearGradient id="eventsGradient" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#0f766e" stopOpacity={0.45} />
                      <stop offset="95%" stopColor="#0f766e" stopOpacity={0.02} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid stroke="rgba(23, 34, 29, 0.08)" vertical={false} />
                  <XAxis dataKey="name" axisLine={false} tickLine={false} />
                  <YAxis axisLine={false} tickLine={false} />
                  <Tooltip />
                  <Area type="monotone" dataKey="events" stroke="#0f766e" fill="url(#eventsGradient)" strokeWidth={3} />
                  <Area type="monotone" dataKey="approvals" stroke="#d97706" fillOpacity={0} strokeWidth={2} />
                </AreaChart>
              </ResponsiveContainer>
            </Box>
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Stack spacing={2}>
              <Typography variant="h5">Jump back into work</Typography>
              <Typography color="text.secondary">
                Open the workspaces that fit your role without hunting through the sidebar. This area should eventually become the fastest way back into daily work.
              </Typography>
              <Stack spacing={1.25}>
                {quickActions.length > 0 ? (
                  quickActions.map((item, index) => (
                    <Button
                      key={item.path}
                      component={RouterLink}
                      to={item.path}
                      variant={index === 0 ? 'contained' : 'outlined'}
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