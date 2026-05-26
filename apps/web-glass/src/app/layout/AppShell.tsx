import BlurOnRounded from '@mui/icons-material/BlurOnRounded'
import ChevronLeftRounded from '@mui/icons-material/ChevronLeftRounded'
import ChevronRightRounded from '@mui/icons-material/ChevronRightRounded'
import LogoutRounded from '@mui/icons-material/LogoutRounded'
import MenuRounded from '@mui/icons-material/MenuRounded'
import { Box, Button, Divider, Drawer, IconButton, Stack, Tooltip, Typography, useMediaQuery, useTheme } from '@mui/material'
import { useEffect, useMemo, useState } from 'react'
import { NavLink, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../../features/auth/application/AuthProvider'
import { getNavigationItemsForRoles, navigationItems } from '../navigation'

const SIDEBAR_COLLAPSED_KEY = 'dataflare.web-glass.sidebar-collapsed'

function isPathSelected(currentPath: string, itemPath: string) {
  return itemPath === '/' ? currentPath === '/' : currentPath === itemPath || currentPath.startsWith(`${itemPath}/`)
}

function getStoredSidebarCollapsed() {
  if (typeof window === 'undefined') {
    return false
  }

  return window.localStorage.getItem(SIDEBAR_COLLAPSED_KEY) === '1'
}

function getUserInitials(displayName?: string) {
  if (!displayName) {
    return 'U'
  }

  return displayName
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part.charAt(0).toUpperCase())
    .join('')
}

export function AppShell() {
  const theme = useTheme()
  const isDesktop = useMediaQuery(theme.breakpoints.up('lg'))
  const location = useLocation()
  const [mobileOpen, setMobileOpen] = useState(false)
  const [desktopCollapsed, setDesktopCollapsed] = useState(getStoredSidebarCollapsed)
  const { currentUser, logout } = useAuth()

  const visibleNavigationItems = useMemo(
    () => getNavigationItemsForRoles(currentUser?.roles ?? []),
    [currentUser?.roles],
  )

  const activeItem = useMemo(
    () => visibleNavigationItems.find((item) => isPathSelected(location.pathname, item.path)) ?? navigationItems[0],
    [location.pathname, visibleNavigationItems],
  )

  useEffect(() => {
    if (typeof window === 'undefined') {
      return
    }

    window.localStorage.setItem(SIDEBAR_COLLAPSED_KEY, desktopCollapsed ? '1' : '0')
  }, [desktopCollapsed])

  const compactNavigation = isDesktop && desktopCollapsed

  const handleShellToggle = () => {
    if (isDesktop) {
      setDesktopCollapsed((current) => !current)
      return
    }

    setMobileOpen(true)
  }

  const navigationSurface = (
    <Box
      sx={{
        height: '100%',
        borderRadius: { xs: '26px', lg: '30px' },
        px: { xs: 1.1, lg: compactNavigation ? 0.6 : 0.9 },
        py: { xs: 1.2, lg: 1.45 },
        background: { xs: 'linear-gradient(180deg, rgba(18,21,28,0.98), rgba(14,17,22,0.98))', lg: 'transparent' },
        border: { xs: '1px solid rgba(255,255,255,0.05)', lg: 'none' },
        boxShadow: { xs: '0 24px 48px rgba(6,8,14,0.28)', lg: 'none' },
      }}
    >
      <Stack spacing={compactNavigation ? 1.5 : 2} sx={{ height: '100%' }}>
        <Stack direction="row" spacing={compactNavigation ? 0 : 1.1} sx={{ alignItems: 'center', justifyContent: compactNavigation ? 'center' : 'flex-start', pt: 0.25 }}>
          <Box
            sx={{
              width: compactNavigation ? 36 : 38,
              height: compactNavigation ? 36 : 38,
              display: 'grid',
              placeItems: 'center',
              borderRadius: '12px',
              color: 'primary.light',
              background: 'rgba(122, 156, 255, 0.12)',
            }}
          >
            <BlurOnRounded fontSize="small" />
          </Box>
          {compactNavigation ? null : (
            <Box sx={{ minWidth: 0 }}>
              <Typography variant="subtitle1">DataFlare Glass</Typography>
              <Typography variant="caption" color="text.secondary">
                Matte workspace shell
              </Typography>
            </Box>
          )}
        </Stack>

        <Stack component="nav" spacing={compactNavigation ? 0.75 : 0.35} sx={{ flex: 1, minHeight: 0 }}>
          {visibleNavigationItems.map((item) => {
            const selected = isPathSelected(location.pathname, item.path)

            const button = (
              <Button
                key={item.path}
                component={NavLink}
                to={item.path}
                onClick={() => setMobileOpen(false)}
                variant="text"
                disableRipple
                aria-label={item.label}
                sx={{
                  width: '100%',
                  minWidth: 0,
                  justifyContent: compactNavigation ? 'center' : 'flex-start',
                  gap: compactNavigation ? 0 : 1.1,
                  minHeight: compactNavigation ? 42 : 40,
                  px: compactNavigation ? 0 : 1.1,
                  py: 0.7,
                  borderRadius: compactNavigation ? '14px' : '15px',
                  color: selected ? 'text.primary' : 'text.secondary',
                  backgroundColor: selected ? 'rgba(255,255,255,0.08)' : 'transparent',
                  border: 'none',
                  boxShadow: 'none',
                  position: 'relative',
                  overflow: 'hidden',
                  '&::before': compactNavigation
                    ? {
                        content: '""',
                        position: 'absolute',
                        left: '50%',
                        bottom: 5,
                        transform: 'translateX(-50%)',
                        width: 16,
                        height: 3,
                        borderRadius: 999,
                        background: 'linear-gradient(90deg, rgba(122,156,255,1), rgba(169,190,255,1))',
                        opacity: selected ? 1 : 0,
                        transition: 'opacity 160ms ease',
                      }
                    : {
                        content: '""',
                        position: 'absolute',
                        left: 4,
                        top: '24%',
                        bottom: '24%',
                        width: 3,
                        borderRadius: 999,
                        background: 'linear-gradient(180deg, rgba(122,156,255,1), rgba(169,190,255,1))',
                        opacity: selected ? 1 : 0,
                        transition: 'opacity 160ms ease',
                      },
                  '&:hover': {
                    transform: 'none',
                    boxShadow: 'none',
                    backgroundColor: selected ? 'rgba(255,255,255,0.1)' : 'rgba(255,255,255,0.045)',
                  },
                }}
              >
                <Box sx={{ display: 'grid', placeItems: 'center', color: selected ? 'primary.light' : 'rgba(255,255,255,0.42)' }}>
                  <item.icon fontSize="small" />
                </Box>
                {compactNavigation ? null : <Typography sx={{ fontWeight: selected ? 700 : 600, fontSize: '0.95rem' }}>{item.label}</Typography>}
              </Button>
            )

            return compactNavigation ? (
              <Tooltip key={item.path} title={item.label} placement="right">
                {button}
              </Tooltip>
            ) : button
          })}
        </Stack>

        <Divider sx={{ borderColor: 'rgba(255,255,255,0.06)', mx: compactNavigation ? 0.25 : 0.4 }} />

        {compactNavigation ? (
          <Stack spacing={1} sx={{ alignItems: 'center', pt: 0.25 }}>
            <Box
              sx={{
                width: 38,
                height: 38,
                display: 'grid',
                placeItems: 'center',
                borderRadius: '14px',
                border: 'none',
                backgroundColor: 'rgba(255,255,255,0.06)',
                color: 'text.primary',
                fontWeight: 700,
              }}
            >
              {getUserInitials(currentUser?.displayName)}
            </Box>
            <Tooltip title="Sign out" placement="right">
              <IconButton aria-label="Sign out" onClick={logout} sx={{ width: 38, height: 38, color: 'text.secondary', backgroundColor: 'rgba(255,255,255,0.04)' }}>
                <LogoutRounded fontSize="small" />
              </IconButton>
            </Tooltip>
          </Stack>
        ) : (
          <Stack spacing={0.45} sx={{ pt: 0.1 }}>
            <Typography variant="subtitle2" sx={{ color: 'text.primary' }}>
              {currentUser?.displayName ?? 'Authenticated user'}
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ wordBreak: 'break-word' }}>
              {currentUser?.email}
            </Typography>
            <Typography variant="caption" sx={{ color: 'rgba(243, 238, 231, 0.5)', letterSpacing: '0.08em', textTransform: 'uppercase' }}>
              {currentUser?.roles.join(' · ') ?? 'Active session'}
            </Typography>
            <Button
              variant="text"
              startIcon={<LogoutRounded fontSize="small" />}
              onClick={logout}
              disableRipple
              sx={{
                alignSelf: 'flex-start',
                mt: 0.35,
                px: 0,
                minHeight: 34,
                borderRadius: 0,
                color: 'text.secondary',
                boxShadow: 'none',
                '& .MuiButton-startIcon': {
                  marginRight: 0.7,
                  color: 'rgba(243, 238, 231, 0.5)',
                },
                '&:hover': {
                  transform: 'none',
                  boxShadow: 'none',
                  backgroundColor: 'transparent',
                  color: 'text.primary',
                },
              }}
            >
              Sign out
            </Button>
          </Stack>
        )}
      </Stack>
    </Box>
  )

  return (
    <Box sx={{ minHeight: '100vh', position: 'relative' }}>
      <Box
        component="a"
        href="#main-content"
        sx={{
          position: 'fixed',
          left: 16,
          top: -56,
          zIndex: 2000,
          px: 1.25,
          py: 0.9,
          borderRadius: 999,
          background: 'linear-gradient(135deg, rgba(242,138,46,0.98), rgba(255,182,108,0.98))',
          color: '#101214',
          boxShadow: '0 18px 36px rgba(242, 138, 46, 0.22)',
          transition: 'top 140ms ease',
          '&:focus': {
            top: 16,
          },
        }}
      >
        Skip to main content
      </Box>

      <Box
        sx={{
          position: 'fixed',
          inset: '2% auto auto 52%',
          width: { xs: 220, md: 280, xl: 340 },
          height: { xs: 220, md: 280, xl: 340 },
          borderRadius: '50%',
          pointerEvents: 'none',
          background: 'radial-gradient(circle at 50% 50%, rgba(255,196,133,0.22), rgba(242,138,46,0.14), rgba(242,138,46,0))',
          filter: 'blur(26px)',
          zIndex: -1,
        }}
      />

      <Box sx={{ px: { xs: 1, sm: 1.25, md: 1.5 }, py: { xs: 1, sm: 1.25, md: 1.5 } }}>
        <Drawer
          variant="temporary"
          open={mobileOpen}
          onClose={() => setMobileOpen(false)}
          ModalProps={{ keepMounted: true }}
          sx={{ '& .MuiDrawer-paper': { width: 280, p: 1.25, border: 'none' } }}
        >
          {navigationSurface}
        </Drawer>

        <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', lg: compactNavigation ? '88px minmax(0, 1fr)' : '220px minmax(0, 1fr)' }, gap: { xs: 1.25, md: 2.25 }, alignItems: 'start' }}>
          <Box sx={{ display: { xs: 'none', lg: 'block' }, position: 'sticky', top: 12, height: 'calc(100vh - 24px)' }}>
            {navigationSurface}
          </Box>

          <Box className="app-page-surface" sx={{ minWidth: 0, minHeight: { lg: 'calc(100vh - 24px)' }, borderRadius: { xs: '28px', md: '32px' }, display: 'flex', flexDirection: 'column' }}>
            <Stack direction="row" spacing={1.25} sx={{ alignItems: 'center', justifyContent: 'space-between', minWidth: 0, px: { xs: 1.25, sm: 1.5, md: 2 }, py: { xs: 1.1, md: 1.35 }, borderBottom: '1px solid rgba(255,255,255,0.05)' }}>
              <Stack direction="row" spacing={1} sx={{ alignItems: 'center', minWidth: 0, flex: 1 }}>
                <IconButton
                  aria-label={isDesktop ? (desktopCollapsed ? 'Expand sidebar' : 'Collapse sidebar') : 'Open navigation menu'}
                  onClick={handleShellToggle}
                  sx={{
                    width: 38,
                    height: 38,
                    borderRadius: '12px',
                    flexShrink: 0,
                    color: 'text.primary',
                    backgroundColor: 'rgba(255,255,255,0.04)',
                    '&:hover': {
                      backgroundColor: 'rgba(255,255,255,0.07)',
                    },
                  }}
                >
                  {isDesktop ? (desktopCollapsed ? <ChevronRightRounded /> : <ChevronLeftRounded />) : <MenuRounded />}
                </IconButton>

                <Stack spacing={0.15} sx={{ minWidth: 0 }}>
                  <Typography variant="caption" sx={{ color: 'text.secondary', letterSpacing: '0.14em', textTransform: 'uppercase' }}>
                    Workspace
                  </Typography>
                  <Typography variant="body1" sx={{ fontWeight: 700, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                    {activeItem.label}
                  </Typography>
                </Stack>
              </Stack>

              <Stack direction="row" spacing={1} sx={{ alignItems: 'center', display: { xs: 'none', sm: 'flex' }, flexShrink: 0 }}>
                <Box
                  sx={{
                    width: 34,
                    height: 34,
                    display: 'grid',
                    placeItems: 'center',
                    borderRadius: '12px',
                    backgroundColor: 'rgba(255,255,255,0.06)',
                    color: 'text.primary',
                    fontWeight: 700,
                    fontSize: '0.82rem',
                  }}
                >
                  {getUserInitials(currentUser?.displayName)}
                </Box>
                <Stack spacing={0.1} sx={{ minWidth: 0 }}>
                  <Typography variant="body2" sx={{ fontWeight: 700, color: 'text.primary', whiteSpace: 'nowrap' }}>
                    {currentUser?.displayName ?? 'Authenticated user'}
                  </Typography>
                  <Typography variant="caption" sx={{ color: 'text.secondary', letterSpacing: '0.08em', textTransform: 'uppercase' }}>
                    {currentUser?.roles[0] ?? 'Active session'}
                  </Typography>
                </Stack>
              </Stack>
            </Stack>

            <Box component="main" id="main-content" sx={{ minWidth: 0, flex: 1, p: { xs: 1.25, sm: 1.5, md: 2.25, xl: 2.5 }, pb: { xs: 3, md: 4 } }}>
              <Outlet />
            </Box>
          </Box>
        </Box>
      </Box>
    </Box>
  )
}