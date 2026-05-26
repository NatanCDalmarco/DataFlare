import { Box, Skeleton, Stack } from '@mui/material'

type ListSkeletonProps = {
  rows?: number
}

export function ListSkeleton({ rows = 4 }: ListSkeletonProps) {
  return (
    <Stack>
      {Array.from({ length: rows }).map((_, index) => (
        <Box
          key={`list-skeleton-${index}`}
          sx={{
            px: 2.5,
            py: 2.1,
            borderBottom: '1px solid rgba(255,255,255,0.24)',
          }}
        >
          <Stack spacing={1.1}>
            <Stack direction="row" spacing={1} sx={{ justifyContent: 'space-between', alignItems: 'center' }}>
              <Skeleton variant="text" width="44%" sx={{ fontSize: '1.05rem' }} />
              <Skeleton variant="rounded" width={108} height={28} />
            </Stack>
            <Skeleton variant="text" width="82%" sx={{ fontSize: '0.95rem' }} />
            <Skeleton variant="text" width="58%" sx={{ fontSize: '0.9rem' }} />
          </Stack>
        </Box>
      ))}
    </Stack>
  )
}