import { useMemo, useState } from 'react'
import {
  AppBar,
  Box,
  Button,
  Chip,
  Divider,
  Drawer,
  IconButton,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Stack,
  Toolbar,
  Typography,
} from '@mui/material'
import { alpha } from '@mui/material/styles'
import MenuRounded from '@mui/icons-material/MenuRounded'
import SatelliteAltRounded from '@mui/icons-material/SatelliteAltRounded'
import WaterRounded from '@mui/icons-material/WaterRounded'
import { NavLink, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../../features/auth/application/AuthProvider'
import { getNavigationItemsForRoles, navigationItems } from '../navigation'

const drawerWidth = 288

export function AppShell() {
  const location = useLocation()
  const [mobileOpen, setMobileOpen] = useState(false)
  const { currentUser, logout } = useAuth()

  const visibleNavigationItems = useMemo(
    () => getNavigationItemsForRoles(currentUser?.roles ?? []),
    [currentUser?.roles],
  )

  const activeItem = useMemo(
    () =>
      visibleNavigationItems.find((item) =>
        item.path === '/'
          ? location.pathname === '/'
          : location.pathname === item.path || location.pathname.startsWith(`${item.path}/`),
      ) ?? navigationItems[0],
    [location.pathname, visibleNavigationItems],
  )

  const drawerContent = (
    <Box sx={{ display: 'flex', height: '100%', flexDirection: 'column' }}>
      <Box sx={{ px: 3, py: 3.5 }}>
        <Stack direction="row" spacing={1.5} sx={{ alignItems: 'center' }}>
          <Box
            sx={{
              display: 'grid',
              height: 44,
              width: 44,
              placeItems: 'center',
              borderRadius: '16px',
              background: 'linear-gradient(135deg, #0f766e, #d97706)',
              color: 'common.white',
            }}
          >
            <SatelliteAltRounded />
          </Box>
          <Box>
            <Typography variant="h6" sx={{ lineHeight: 1 }}>
              DataFlare
            </Typography>
            <Typography variant="body2" color="text.secondary">
              Calm control room for operational teams
            </Typography>
          </Box>
        </Stack>
      </Box>

      <Box sx={{ px: 3, pb: 3 }}>
        <Box
          sx={{
            borderRadius: 5,
            p: 2,
            color: '#f7f3ec',
            background: 'linear-gradient(160deg, rgba(16,55,48,0.94), rgba(8,103,96,0.94) 58%, rgba(217,119,6,0.8))',
            boxShadow: '0 18px 36px rgba(16, 40, 35, 0.2)',
          }}
        >
          <Typography variant="overline" sx={{ opacity: 0.72 }}>
            Workspace focus
          </Typography>
          <Typography variant="h6" sx={{ mt: 0.5 }}>
            Role-aware navigation
          </Typography>
          <Typography variant="body2" sx={{ mt: 1, opacity: 0.8 }}>
            Move through registration, review, reporting, and audit surfaces with one consistent shell that adapts to the signed-in role.
          </Typography>
        </Box>
      </Box>

      <List sx={{ px: 2, py: 0 }}>
        {visibleNavigationItems.map((item) => {
          const selected = location.pathname === item.path || (item.path === '/' && location.pathname === '/')

          return (
            <ListItemButton
              key={item.path}
              component={NavLink}
              to={item.path}
              onClick={() => setMobileOpen(false)}
              selected={selected}
              sx={{
                mb: 0.5,
                borderRadius: 4,
                alignItems: 'flex-start',
                py: 1.4,
                transition: 'background-color 160ms ease, transform 160ms ease',
                '&.Mui-selected': {
                  backgroundColor: alpha('#0f766e', 0.1),
                  boxShadow: 'inset 0 0 0 1px rgba(15, 118, 110, 0.08)',
                },
                '&.Mui-selected:hover': {
                  backgroundColor: alpha('#0f766e', 0.14),
                },
                '&:hover': {
                  transform: 'translateX(2px)',
                },
              }}
            >
              <ListItemIcon sx={{ minWidth: 40, color: selected ? 'primary.main' : 'text.secondary', mt: 0.2 }}>
                <item.icon />
              </ListItemIcon>
              <ListItemText
                primary={<Typography sx={{ fontWeight: 700 }}>{item.label}</Typography>}
                secondary={<Typography variant="body2" sx={{ mt: 0.25 }}>{item.description}</Typography>}
              />
            </ListItemButton>
          )
        })}
      </List>

      <Box sx={{ mt: 'auto', px: 3, py: 3 }}>
        <Divider sx={{ mb: 2 }} />
        <Stack spacing={1.5}>
          <Typography variant="body2" color="text.secondary">
            Signed in as
          </Typography>
          <Typography variant="h6">{currentUser?.displayName}</Typography>
          <Typography variant="body2" color="text.secondary">
            {currentUser?.email}
          </Typography>
          <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
            {currentUser?.roles.map((role) => (
              <Chip key={role} icon={<WaterRounded />} label={role} size="small" />
            ))}
          </Stack>
          <Button variant="outlined" onClick={logout}>
            Sign out
          </Button>
        </Stack>
      </Box>
    </Box>
  )

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh' }}>
      <Box
        component="a"
        href="#main-content"
        sx={{
          position: 'fixed',
          left: 16,
          top: -56,
          zIndex: 1600,
          px: 1.5,
          py: 1,
          borderRadius: 999,
          backgroundColor: 'primary.main',
          color: 'common.white',
          boxShadow: '0 10px 30px rgba(15, 118, 110, 0.24)',
          transition: 'top 140ms ease',
          '&:focus': {
            top: 16,
          },
        }}
      >
        Skip to main content
      </Box>
      <AppBar position="fixed" elevation={0} sx={{ ml: { lg: `${drawerWidth}px` }, width: { lg: `calc(100% - ${drawerWidth}px)` } }}>
        <Toolbar sx={{ gap: 2 }}>
          <IconButton aria-label="Open navigation menu" color="inherit" edge="start" onClick={() => setMobileOpen(true)} sx={{ display: { lg: 'none' } }}>
            <MenuRounded />
          </IconButton>
          <Box sx={{ flexGrow: 1 }}>
            <Typography variant="overline" sx={{ color: 'rgba(255,255,255,0.7)' }}>
              Active surface
            </Typography>
            <Typography variant="h6">{activeItem.label}</Typography>
            <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.72)' }}>
              {activeItem.description}
            </Typography>
          </Box>
          <Chip label={currentUser?.displayName ?? 'Authenticated user'} color="secondary" />
        </Toolbar>
      </AppBar>

      <Box component="nav" sx={{ width: { lg: drawerWidth }, flexShrink: { lg: 0 } }}>
        <Drawer
          variant="temporary"
          open={mobileOpen}
          onClose={() => setMobileOpen(false)}
          ModalProps={{ keepMounted: true }}
          sx={{
            display: { xs: 'block', lg: 'none' },
            '& .MuiDrawer-paper': { width: drawerWidth, borderRight: 'none' },
          }}
        >
          {drawerContent}
        </Drawer>
        <Drawer
          variant="permanent"
          open
          sx={{
            display: { xs: 'none', lg: 'block' },
            '& .MuiDrawer-paper': {
              width: drawerWidth,
              borderRight: '1px solid rgba(17, 38, 34, 0.08)',
              backgroundColor: 'rgba(255,255,255,0.5)',
              backdropFilter: 'blur(18px)',
            },
          }}
        >
          {drawerContent}
        </Drawer>
      </Box>

      <Box component="main" id="main-content" sx={{ flexGrow: 1, minWidth: 0, pt: 11.5, px: { xs: 2, md: 4 }, pb: 4 }}>
        <Outlet />
      </Box>
    </Box>
  )
}