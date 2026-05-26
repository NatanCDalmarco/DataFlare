import { alpha, createTheme, responsiveFontSizes } from '@mui/material/styles'

const paperSurfaceStyles = {
  backgroundImage: 'none',
  backgroundColor: alpha('#1a1e25', 0.98),
  border: '1px solid rgba(255,255,255,0.05)',
  boxShadow: '0 18px 36px rgba(6,8,14,0.18)',
}

const cardSurfaceStyles = {
  backgroundImage: 'linear-gradient(180deg, rgba(34,38,46,0.98), rgba(29,33,40,0.98))',
  backgroundColor: alpha('#1f242c', 0.98),
  border: '1px solid rgba(255,255,255,0.04)',
  boxShadow: '0 16px 30px rgba(6,8,14,0.14)',
}

const baseTheme = createTheme({
  palette: {
    mode: 'dark',
    primary: {
      main: '#7a9cff',
      light: '#a9beff',
      dark: '#5577da',
      contrastText: '#0f1320',
    },
    secondary: {
      main: '#384150',
      light: '#576275',
      dark: '#262d38',
      contrastText: '#eef2f8',
    },
    info: {
      main: '#6ca9ff',
      light: '#99c4ff',
      dark: '#4687d8',
    },
    success: {
      main: '#52b882',
      light: '#8fd1ac',
      dark: '#2b8d5d',
    },
    warning: {
      main: '#f2a24a',
      light: '#ffc780',
      dark: '#d07d1d',
    },
    error: {
      main: '#ff7a59',
      light: '#ffab92',
      dark: '#d95739',
    },
    background: {
      default: '#0a0d15',
      paper: alpha('#1a1e25', 0.98),
    },
    text: {
      primary: '#eef2f8',
      secondary: alpha('#eef2f8', 0.68),
    },
    divider: alpha('#ffffff', 0.08),
    action: {
      hover: alpha('#7a9cff', 0.1),
      selected: alpha('#7a9cff', 0.16),
      focus: alpha('#7a9cff', 0.24),
    },
  },
  shape: {
    borderRadius: 20,
  },
  typography: {
    fontFamily: '"Space Grotesk", sans-serif',
    h1: {
      fontWeight: 700,
      letterSpacing: '-0.055em',
      lineHeight: 0.96,
      fontSize: 'clamp(3rem, 6vw, 5rem)',
    },
    h2: {
      fontWeight: 700,
      letterSpacing: '-0.05em',
      lineHeight: 1,
      fontSize: 'clamp(2.25rem, 4.8vw, 3.6rem)',
    },
    h3: {
      fontWeight: 700,
      letterSpacing: '-0.04em',
      lineHeight: 1.04,
      fontSize: 'clamp(1.7rem, 2.7vw, 2.4rem)',
    },
    h4: {
      fontWeight: 700,
      letterSpacing: '-0.03em',
      lineHeight: 1.1,
      fontSize: 'clamp(1.35rem, 2vw, 1.8rem)',
    },
    h5: {
      fontWeight: 700,
      lineHeight: 1.12,
      fontSize: '1.08rem',
    },
    h6: {
      fontWeight: 700,
      letterSpacing: '-0.01em',
      lineHeight: 1.2,
      fontSize: '0.98rem',
    },
    subtitle1: {
      fontWeight: 700,
      lineHeight: 1.38,
    },
    subtitle2: {
      fontWeight: 700,
      lineHeight: 1.42,
      color: alpha('#f3eee7', 0.72),
    },
    body1: {
      lineHeight: 1.62,
      fontSize: '0.98rem',
    },
    body2: {
      lineHeight: 1.56,
      fontSize: '0.91rem',
    },
    overline: {
      fontWeight: 700,
      letterSpacing: '0.16em',
      fontSize: '0.72rem',
      textTransform: 'uppercase',
    },
    button: {
      textTransform: 'none',
      fontWeight: 700,
      letterSpacing: '-0.01em',
    },
  },
  components: {
    MuiCssBaseline: {
      styleOverrides: {
        ':root': {
          colorScheme: 'dark',
        },
        body: {
          background: 'transparent',
        },
        '::selection': {
          backgroundColor: alpha('#7a9cff', 0.24),
        },
        ':focus-visible': {
          outline: `3px solid ${alpha('#7a9cff', 0.26)}`,
          outlineOffset: '3px',
        },
      },
    },
    MuiPaper: {
      styleOverrides: {
        root: {
          ...paperSurfaceStyles,
        },
      },
    },
    MuiCard: {
      styleOverrides: {
        root: {
          ...cardSurfaceStyles,
          transition: 'border-color 180ms ease, background-color 180ms ease, box-shadow 180ms ease',
        },
      },
    },
    MuiDialog: {
      styleOverrides: {
        paper: {
          borderRadius: 28,
          boxShadow: '0 36px 96px rgba(6,8,14,0.42)',
        },
      },
    },
    MuiDrawer: {
      styleOverrides: {
        paper: {
          backgroundImage: 'linear-gradient(180deg, rgba(18,21,28,0.98), rgba(14,17,22,0.98))',
          backgroundColor: alpha('#131821', 0.98),
          backdropFilter: 'none',
        },
      },
    },
    MuiButton: {
      defaultProps: {
        disableElevation: true,
      },
      styleOverrides: {
        root: {
          borderRadius: 16,
          paddingInline: 16,
          minHeight: 40,
          boxShadow: 'none',
          transition: 'background-color 160ms ease, border-color 160ms ease, color 160ms ease',
          '&:hover': {
            transform: 'none',
            boxShadow: 'none',
          },
          '&:focus-visible': {
            boxShadow: `0 0 0 4px ${alpha('#7a9cff', 0.14)}`,
          },
        },
        contained: {
          color: '#0f1320',
          background: 'linear-gradient(135deg, #7a9cff, #a9beff)',
          boxShadow: '0 10px 24px rgba(122, 156, 255, 0.2)',
          '&:hover': {
            background: 'linear-gradient(135deg, #89a8ff, #bacbff)',
          },
        },
        outlined: {
          borderColor: alpha('#ffffff', 0.08),
          backgroundColor: alpha('#ffffff', 0.02),
          borderWidth: 1,
          '&:hover': {
            borderColor: alpha('#7a9cff', 0.22),
            backgroundColor: alpha('#ffffff', 0.04),
          },
        },
        text: {
          backgroundColor: 'transparent',
          '&:hover': {
            backgroundColor: alpha('#ffffff', 0.04),
          },
        },
      },
    },
    MuiChip: {
      styleOverrides: {
        root: {
          borderRadius: 999,
          fontWeight: 700,
          border: 'none',
          backgroundColor: alpha('#ffffff', 0.06),
          boxShadow: 'none',
          color: alpha('#eef2f8', 0.86),
          '&.MuiChip-outlined': {
            border: '1px solid rgba(255,255,255,0.06)',
            backgroundColor: alpha('#ffffff', 0.02),
          },
        },
        label: {
          paddingInline: 10,
        },
      },
    },
    MuiOutlinedInput: {
      styleOverrides: {
        root: {
          borderRadius: 16,
          backgroundColor: alpha('#0e131b', 0.48),
          transition: 'box-shadow 160ms ease, border-color 160ms ease, background-color 160ms ease',
          '& .MuiOutlinedInput-notchedOutline': {
            borderColor: alpha('#ffffff', 0.08),
          },
          '&:hover .MuiOutlinedInput-notchedOutline': {
            borderColor: alpha('#ffffff', 0.16),
          },
          '&.Mui-focused': {
            boxShadow: `0 0 0 4px ${alpha('#7a9cff', 0.12)}`,
          },
        },
      },
    },
    MuiFormHelperText: {
      styleOverrides: {
        root: {
          marginTop: 8,
        },
      },
    },
    MuiTabs: {
      styleOverrides: {
        indicator: {
          display: 'none',
        },
      },
    },
    MuiTab: {
      styleOverrides: {
        root: {
          minHeight: 40,
          minWidth: 'auto',
          paddingInline: 16,
          borderRadius: 14,
          border: '1px solid transparent',
          color: alpha('#eef2f8', 0.68),
          transition: 'background-color 160ms ease, border-color 160ms ease, color 160ms ease',
          '&:hover': {
            backgroundColor: alpha('#ffffff', 0.04),
          },
          '&.Mui-selected': {
            color: '#eef2f8',
            backgroundColor: alpha('#7a9cff', 0.14),
            borderColor: alpha('#7a9cff', 0.14),
          },
        },
      },
    },
    MuiTableContainer: {
      styleOverrides: {
        root: {
          borderRadius: 22,
          backgroundColor: alpha('#0e131b', 0.36),
          border: '1px solid rgba(255,255,255,0.04)',
        },
      },
    },
    MuiTableCell: {
      styleOverrides: {
        head: {
          color: alpha('#eef2f8', 0.54),
          fontWeight: 700,
          letterSpacing: '0.08em',
          textTransform: 'uppercase',
          fontSize: '0.7rem',
          borderBottom: `1px solid ${alpha('#ffffff', 0.06)}`,
        },
        body: {
          borderBottom: `1px solid ${alpha('#ffffff', 0.04)}`,
          verticalAlign: 'top',
        },
      },
    },
    MuiTableRow: {
      styleOverrides: {
        root: {
          transition: 'background-color 160ms ease',
          '&:hover': {
            backgroundColor: alpha('#ffffff', 0.02),
          },
          '&:last-child td, &:last-child th': {
            borderBottom: 0,
          },
        },
      },
    },
    MuiAlert: {
      styleOverrides: {
        root: {
          borderRadius: 18,
          border: '1px solid rgba(255,255,255,0.05)',
          backgroundColor: alpha('#171b22', 0.98),
        },
      },
    },
    MuiSkeleton: {
      styleOverrides: {
        root: {
          backgroundColor: alpha('#ffffff', 0.08),
        },
      },
    },
  },
})

export const appTheme = responsiveFontSizes(baseTheme)