import { zodResolver } from '@hookform/resolvers/zod'
import { Alert, Box, Button, Card, CardContent, Chip, Stack, TextField, Typography } from '@mui/material'
import { useForm } from 'react-hook-form'
import { useLocation, useNavigate } from 'react-router-dom'
import { z } from 'zod'
import { useAuth } from '../application/AuthProvider'
import { apiBaseUrl } from '../../../shared/api/httpClient'
import { PageHeader } from '../../../shared/ui/PageHeader'

const loginSchema = z.object({
  email: z.string().email('Enter a valid email address.'),
  password: z.string().min(8, 'Password must contain at least 8 characters.'),
})

type LoginFormValues = z.infer<typeof loginSchema>

export function LoginPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const { login, isLoggingIn, loginErrorMessage, clearLoginError } = useAuth()
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginFormValues>({
    resolver: zodResolver(loginSchema),
    defaultValues: {
      email: 'admin@dataflare.local',
      password: 'DataflareAdmin123!',
    },
  })

  const onSubmit = async (values: LoginFormValues) => {
    clearLoginError()
    await login(values)

    const destination = (location.state as { from?: { pathname?: string } } | null)?.from?.pathname ?? '/'
    navigate(destination, { replace: true })
  }

  return (
    <Box
      sx={{
        minHeight: '100vh',
        display: 'grid',
        placeItems: 'center',
        px: 2,
        py: 6,
        background:
          'radial-gradient(circle at top left, rgba(15,118,110,0.18), transparent 28%), radial-gradient(circle at bottom right, rgba(217,119,6,0.18), transparent 24%), linear-gradient(180deg, #f7f3ec 0%, #fffdf9 100%)',
      }}
    >
      <Box sx={{ width: '100%', maxWidth: 1120, display: 'grid', gap: 3, gridTemplateColumns: { xs: '1fr', xl: 'minmax(0, 1.1fr) minmax(420px, 520px)' } }}>
        <Box>
          <PageHeader
            eyebrow="Step 14"
            title="Authenticated shell access"
            description="The frontend now signs into the live backend, persists the session locally, restores current-user state on reload, and routes operators into a protected shell."
          />
          <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
            {['JWT login', 'Refresh rotation', 'Protected routes', 'Role-aware navigation'].map((item) => (
              <Chip key={item} label={item} color="secondary" />
            ))}
          </Stack>
          <Card sx={{ mt: 3, maxWidth: 640 }}>
            <CardContent>
              <Stack spacing={1.5}>
                <Typography variant="overline" color="primary.main">
                  Local backend target
                </Typography>
                <Typography variant="h5">{apiBaseUrl}</Typography>
                <Typography color="text.secondary">
                  Use the seeded admin account or any phase-1 user created through the backend identity module. The app will re-use refresh tokens when access tokens expire.
                </Typography>
              </Stack>
            </CardContent>
          </Card>
        </Box>

        <Card>
          <CardContent sx={{ p: { xs: 3, md: 4 } }}>
            <Stack component="form" spacing={2.5} onSubmit={handleSubmit(onSubmit)}>
              <Typography variant="h4">Sign in to DataFlare</Typography>
              <Typography color="text.secondary">
                The shell only exposes sections relevant to the authenticated role set returned by the backend.
              </Typography>
              {loginErrorMessage ? <Alert severity="error">{loginErrorMessage}</Alert> : null}
              <TextField
                label="Email"
                type="email"
                autoComplete="username"
                {...register('email')}
                error={Boolean(errors.email)}
                helperText={errors.email?.message ?? 'Use the seeded local admin email after the backend is running.'}
              />
              <TextField
                label="Password"
                type="password"
                autoComplete="current-password"
                {...register('password')}
                error={Boolean(errors.password)}
                helperText={errors.password?.message ?? 'The local seed uses DataflareAdmin123! unless you changed it.'}
              />
              <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} sx={{ alignItems: { sm: 'center' } }}>
                <Button type="submit" variant="contained" disabled={isSubmitting || isLoggingIn}>
                  {isLoggingIn ? 'Signing in...' : 'Sign in'}
                </Button>
                <Typography color="text.secondary">Validation is handled with React Hook Form and Zod before the API request is sent.</Typography>
              </Stack>
            </Stack>
          </CardContent>
        </Card>
      </Box>
    </Box>
  )
}