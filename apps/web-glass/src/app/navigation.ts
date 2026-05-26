import AdminPanelSettingsRounded from '@mui/icons-material/AdminPanelSettingsRounded'
import AssignmentTurnedInRounded from '@mui/icons-material/AssignmentTurnedInRounded'
import FactCheckRounded from '@mui/icons-material/FactCheckRounded'
import HomeRounded from '@mui/icons-material/HomeRounded'
import InsightsRounded from '@mui/icons-material/InsightsRounded'
import Inventory2Rounded from '@mui/icons-material/Inventory2Rounded'
import PlaylistAddCheckCircleRounded from '@mui/icons-material/PlaylistAddCheckCircleRounded'
import type SvgIcon from '@mui/material/SvgIcon'
import type { RoleName } from '../features/auth/model/auth'

type SvgIconComponent = typeof SvgIcon

export type NavigationItem = {
  label: string
  path: string
  description: string
  icon: SvgIconComponent
  allowedRoles?: RoleName[]
}

export const navigationItems: NavigationItem[] = [
  {
    label: 'Overview',
    path: '/',
    description: 'Foundation dashboard and platform status.',
    icon: HomeRounded,
  },
  {
    label: 'Admin',
    path: '/admin',
    description: 'Identity administration and protected operator management.',
    icon: AdminPanelSettingsRounded,
    allowedRoles: ['ADMIN'],
  },
  {
    label: 'Catalog',
    path: '/catalog',
    description: 'Units, equipment, and reason catalogs.',
    icon: Inventory2Rounded,
    allowedRoles: ['ADMIN'],
  },
  {
    label: 'Events',
    path: '/events',
    description: 'Event registration and evidence flows.',
    icon: PlaylistAddCheckCircleRounded,
    allowedRoles: ['ADMIN', 'OPERATOR'],
  },
  {
    label: 'Workflow',
    path: '/workflow',
    description: 'Review and approval lifecycle.',
    icon: AssignmentTurnedInRounded,
    allowedRoles: ['ADMIN', 'SUPERVISOR', 'MANAGER'],
  },
  {
    label: 'Reports',
    path: '/reports',
    description: 'Operational dashboards and exports.',
    icon: InsightsRounded,
    allowedRoles: ['ADMIN', 'MANAGER', 'AUDITOR'],
  },
  {
    label: 'Audit',
    path: '/audit',
    description: 'Traceability and evidence review.',
    icon: FactCheckRounded,
    allowedRoles: ['ADMIN', 'AUDITOR'],
  },
]

export function canAccessNavigationItem(item: NavigationItem, roles: RoleName[]) {
  if (!item.allowedRoles || item.allowedRoles.length === 0) {
    return true
  }

  return item.allowedRoles.some((role) => roles.includes(role))
}

export function getNavigationItemsForRoles(roles: RoleName[]) {
  return navigationItems.filter((item) => canAccessNavigationItem(item, roles))
}
