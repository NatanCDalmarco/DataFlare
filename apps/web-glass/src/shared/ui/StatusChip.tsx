import CheckCircleRounded from '@mui/icons-material/CheckCircleRounded'
import EditRounded from '@mui/icons-material/EditRounded'
import ErrorOutlineRounded from '@mui/icons-material/ErrorOutlineRounded'
import HourglassTopRounded from '@mui/icons-material/HourglassTopRounded'
import InfoOutlined from '@mui/icons-material/InfoOutlined'
import PauseCircleOutlineRounded from '@mui/icons-material/PauseCircleOutlineRounded'
import PublishRounded from '@mui/icons-material/PublishRounded'
import ReplyRounded from '@mui/icons-material/ReplyRounded'
import TaskAltRounded from '@mui/icons-material/TaskAltRounded'
import Chip, { type ChipProps } from '@mui/material/Chip'
import { alpha } from '@mui/material/styles'
import type { ReactElement } from 'react'

type StatusChipProps = Omit<ChipProps, 'color' | 'icon' | 'label'> & {
  status: string | null | undefined
  label?: string
  prefix?: string
  showIcon?: boolean
}

type StatusConfig = {
  color: ChipProps['color']
  icon: ReactElement
}

const defaultStatusConfig: StatusConfig = {
  color: 'default',
  icon: <InfoOutlined />,
}

const statusConfigs: Record<string, StatusConfig> = {
  ACTIVE: {
    color: 'success',
    icon: <CheckCircleRounded />,
  },
  INACTIVE: {
    color: 'default',
    icon: <PauseCircleOutlineRounded />,
  },
  DRAFT: {
    color: 'warning',
    icon: <EditRounded />,
  },
  SUBMITTED: {
    color: 'info',
    icon: <PublishRounded />,
  },
  UNDER_REVIEW: {
    color: 'warning',
    icon: <HourglassTopRounded />,
  },
  SENT_BACK: {
    color: 'warning',
    icon: <ReplyRounded />,
  },
  APPROVED: {
    color: 'success',
    icon: <TaskAltRounded />,
  },
  REJECTED: {
    color: 'error',
    icon: <ErrorOutlineRounded />,
  },
}

function normalizeStatus(status: string | null | undefined) {
  return status?.trim().toUpperCase() ?? ''
}

export function formatStatusLabel(status: string | null | undefined) {
  if (!status) {
    return 'Not available'
  }

  return status
    .toLowerCase()
    .split('_')
    .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
    .join(' ')
}

export function getStatusChipColor(status: string | null | undefined) {
  return (statusConfigs[normalizeStatus(status)] ?? defaultStatusConfig).color
}

export function StatusChip({ status, label, prefix, showIcon = true, size = 'small', variant = 'filled', ...chipProps }: StatusChipProps) {
  const statusConfig = statusConfigs[normalizeStatus(status)] ?? defaultStatusConfig
  const chipLabel = label ?? (prefix ? `${prefix}: ${formatStatusLabel(status)}` : formatStatusLabel(status))

  return (
    <Chip
      {...chipProps}
      color={statusConfig.color}
      icon={showIcon ? statusConfig.icon : undefined}
      label={chipLabel}
      size={size}
      variant={variant}
      sx={[
        (theme) => {
          const paletteEntry = statusConfig.color === 'success'
            ? theme.palette.success
            : statusConfig.color === 'warning'
              ? theme.palette.warning
              : statusConfig.color === 'info'
                ? theme.palette.info
                : statusConfig.color === 'error'
                  ? theme.palette.error
                  : null
          const tone = paletteEntry?.main ?? theme.palette.text.primary
          const toneText = paletteEntry?.light ?? alpha(theme.palette.text.primary, 0.82)

          return {
            borderRadius: 999,
            border: `1px solid ${alpha(tone, 0.16)}`,
            backgroundColor: alpha(tone, 0.14),
            boxShadow: 'none',
            backdropFilter: 'none',
            color: toneText,
            fontWeight: 700,
            '& .MuiChip-icon': {
              color: toneText,
            },
          }
        },
        ...(Array.isArray(chipProps.sx) ? chipProps.sx : chipProps.sx ? [chipProps.sx] : []),
      ]}
    />
  )
}