import { alpha, createTheme, responsiveFontSizes } from '@mui/material/styles'

const baseTheme = createTheme({
  palette: {
    mode: 'light',
    primary: {
      main: '#0f766e',
      light: '#67c7ba',
      dark: '#0b4e48',
    },
    secondary: {
      main: '#d97706',
      light: '#f4c27f',
      dark: '#8b4b02',
    },
    info: {
      main: '#2563eb',
      light: '#93c5fd',
      dark: '#1d4ed8',
    },
    success: {
      main: '#1f8a5b',
      light: '#7fd3ab',
      dark: '#166342',
    },
    warning: {
      main: '#b86a09',
      light: '#f0bf74',
      dark: '#8a4b05',
    },
    error: {
      main: '#c24646',
      light: '#f2a5a5',
      dark: '#8b2e2e',
    },
    background: {
      default: '#f4f0e7',
      paper: alpha('#ffffff', 0.9),
    },
    text: {
      primary: '#17221d',
      secondary: '#395149',
    },
    divider: alpha('#173730', 0.12),
    action: {
      hover: alpha('#0f766e', 0.08),
      selected: alpha('#0f766e', 0.12),
      focus: alpha('#0f766e', 0.18),
    },
  },
  shape: {
    borderRadius: 20,
  },
  typography: {
    fontFamily: '"Space Grotesk", sans-serif',
    h1: {
      fontFamily: '"Source Serif 4", serif',
      fontWeight: 600,
      letterSpacing: '-0.03em',
      lineHeight: 1,
      fontSize: 'clamp(2.9rem, 5vw, 4.3rem)',
    },
    h2: {
      fontFamily: '"Source Serif 4", serif',
      fontWeight: 600,
      letterSpacing: '-0.03em',
      lineHeight: 1.04,
      fontSize: 'clamp(2.2rem, 4vw, 3.4rem)',
    },
    h3: {
      fontFamily: '"Source Serif 4", serif',
      fontWeight: 600,
      letterSpacing: '-0.025em',
      lineHeight: 1.08,
      fontSize: 'clamp(1.8rem, 3vw, 2.6rem)',
    },
    h4: {
      fontWeight: 700,
      letterSpacing: '-0.02em',
      lineHeight: 1.12,
      fontSize: 'clamp(1.45rem, 2.1vw, 1.9rem)',
    },
    h5: {
      fontWeight: 700,
      lineHeight: 1.16,
      fontSize: '1.2rem',
    },
    h6: {
      fontWeight: 700,
      lineHeight: 1.2,
      fontSize: '1rem',
    },
    subtitle1: {
      fontWeight: 700,
      lineHeight: 1.35,
    },
    subtitle2: {
      fontWeight: 700,
      lineHeight: 1.4,
      color: '#27423a',
    },
    body1: {
      lineHeight: 1.65,
      fontSize: '1rem',
    },
    body2: {
      lineHeight: 1.55,
      fontSize: '0.94rem',
    },
    overline: {
      fontWeight: 700,
      letterSpacing: '0.16em',
      fontSize: '0.74rem',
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
          colorScheme: 'light',
        },
        body: {
          background:
            'radial-gradient(circle at top left, rgba(217,119,6,0.16), transparent 24%), radial-gradient(circle at top right, rgba(15,118,110,0.14), transparent 32%), linear-gradient(180deg, #faf6ef 0%, #f4f0e7 44%, #edf2ed 100%)',
        },
        '::selection': {
          backgroundColor: alpha('#0f766e', 0.22),
        },
        ':focus-visible': {
          outline: `3px solid ${alpha('#0f766e', 0.24)}`,
          outlineOffset: '3px',
        },
      },
    },
    MuiAppBar: {
      styleOverrides: {
        root: {
          backgroundImage: 'none',
          backgroundColor: alpha('#173730', 0.92),
          backdropFilter: 'blur(14px)',
          boxShadow: '0 10px 30px rgba(16, 40, 35, 0.18)',
        },
      },
    },
    MuiCard: {
      styleOverrides: {
        root: {
          backgroundImage: 'linear-gradient(180deg, rgba(255,255,255,0.95), rgba(246,248,247,0.88))',
          border: `1px solid ${alpha('#173730', 0.08)}`,
          boxShadow: '0 24px 60px rgba(27, 42, 37, 0.08)',
          transition: 'transform 180ms ease, box-shadow 180ms ease, border-color 180ms ease',
        },
      },
    },
    MuiPaper: {
      styleOverrides: {
        root: {
          backgroundImage: 'none',
        },
      },
    },
    MuiDialog: {
      styleOverrides: {
        paper: {
          borderRadius: 24,
          border: `1px solid ${alpha('#173730', 0.08)}`,
          boxShadow: '0 28px 70px rgba(18, 35, 30, 0.18)',
        },
      },
    },
    MuiButton: {
      defaultProps: {
        disableElevation: true,
      },
      styleOverrides: {
        root: {
          borderRadius: 999,
          paddingInline: 18,
          minHeight: 44,
          transition: 'transform 160ms ease, background-color 160ms ease, border-color 160ms ease, box-shadow 160ms ease',
          '&:hover': {
            transform: 'translateY(-1px)',
          },
          '&:focus-visible': {
            boxShadow: `0 0 0 4px ${alpha('#0f766e', 0.16)}`,
          },
        },
        contained: {
          boxShadow: '0 10px 24px rgba(15, 118, 110, 0.16)',
        },
        outlined: {
          borderWidth: 1.5,
        },
      },
    },
    MuiChip: {
      styleOverrides: {
        root: {
          borderRadius: 999,
          fontWeight: 700,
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
          backgroundColor: alpha('#ffffff', 0.52),
          transition: 'box-shadow 160ms ease, border-color 160ms ease, background-color 160ms ease',
          '&.Mui-focused': {
            boxShadow: `0 0 0 4px ${alpha('#0f766e', 0.12)}`,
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
    MuiTableCell: {
      styleOverrides: {
        head: {
          color: '#395149',
          fontWeight: 700,
          letterSpacing: '0.05em',
          textTransform: 'uppercase',
          fontSize: '0.74rem',
          borderBottom: `1px solid ${alpha('#173730', 0.14)}`,
        },
        body: {
          borderBottom: `1px solid ${alpha('#173730', 0.08)}`,
          verticalAlign: 'top',
        },
      },
    },
    MuiTableRow: {
      styleOverrides: {
        root: {
          transition: 'background-color 160ms ease',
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
        },
      },
    },
  },
})

export const appTheme = responsiveFontSizes(baseTheme)