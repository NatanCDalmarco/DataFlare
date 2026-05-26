import { zodResolver } from '@hookform/resolvers/zod'
import AutoAwesomeRounded from '@mui/icons-material/AutoAwesomeRounded'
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
        px: 2,
        py: { xs: 4, md: 6 },
        display: 'grid',
        placeItems: 'center',
      }}
    >
      <Box sx={{ width: '100%', maxWidth: 1280, display: 'grid', gap: 3, gridTemplateColumns: { xs: '1fr', xl: 'minmax(0, 1.2fr) minmax(420px, 520px)' } }}>
        <Box sx={{ p: { xs: 1, md: 2 } }}>
          <Stack spacing={3}>
            <Box className="glass-chip" sx={{ alignSelf: 'flex-start' }}>
              <AutoAwesomeRounded fontSize="small" />
              <Typography variant="body2" sx={{ fontWeight: 700 }}>
                Alternate frontend
              </Typography>
            </Box>

            <PageHeader
              eyebrow="DataFlare Glass"
              title="Sign in"
              description="Same backend, cleaner shell, calmer visual hierarchy."
            />

            <Box
              sx={{
                display: 'grid',
                gap: 2,
                gridTemplateColumns: { xs: '1fr', md: 'repeat(2, minmax(0, 1fr))' },
              }}
            >
              {[
                { label: 'Live API', note: apiBaseUrl },
                { label: 'Credentials', note: 'Use the same local account as the baseline app.' },
              ].map((item) => (
                <Box key={item.label} className="content-panel" sx={{ borderRadius: '28px', p: 2.25 }}>
                  <Stack spacing={1.1}>
                    <Typography variant="overline" color="primary.main">
                      {item.label}
                    </Typography>
                    <Typography variant="subtitle1">{item.note}</Typography>
                  </Stack>
                </Box>
              ))}
            </Box>
          </Stack>
        </Box>

        <Card className="content-panel" sx={{ borderRadius: '36px' }}>
          <CardContent sx={{ p: { xs: 3, md: 4 } }}>
            <Stack component="form" spacing={2.5} onSubmit={handleSubmit(onSubmit)}>
              <Typography variant="h4">DataFlare Glass</Typography>
              <Typography color="text.secondary">
                Use the same account as the baseline frontend.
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
                <Chip label="Admin seed available locally" />
              </Stack>
            </Stack>
          </CardContent>
        </Card>
      </Box>
    </Box>
  )
}