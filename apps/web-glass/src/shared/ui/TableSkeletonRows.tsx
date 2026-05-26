import { Skeleton, TableCell, TableRow } from '@mui/material'

type TableSkeletonRowsProps = {
  columnCount: number
  rowCount?: number
}

export function TableSkeletonRows({ columnCount, rowCount = 4 }: TableSkeletonRowsProps) {
  return Array.from({ length: rowCount }).map((_, rowIndex) => (
    <TableRow key={`table-skeleton-${rowIndex}`} sx={{ '& td': { borderBottomColor: 'rgba(255,255,255,0.24)' } }}>
      {Array.from({ length: columnCount }).map((__, columnIndex) => (
        <TableCell key={`table-skeleton-${rowIndex}-${columnIndex}`}>
          {columnIndex === 0 ? (
            <>
              <Skeleton variant="text" width="72%" sx={{ fontSize: '1rem' }} />
              <Skeleton variant="text" width="46%" sx={{ fontSize: '0.92rem' }} />
            </>
          ) : (
            <Skeleton
              variant="text"
              width={columnIndex === columnCount - 1 ? '44%' : '58%'}
              sx={{ fontSize: '0.96rem' }}
            />
          )}
        </TableCell>
      ))}
    </TableRow>
  ))
}