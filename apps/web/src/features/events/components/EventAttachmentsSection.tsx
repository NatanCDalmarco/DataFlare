import AttachFileRounded from '@mui/icons-material/AttachFileRounded'
import CloudUploadRounded from '@mui/icons-material/CloudUploadRounded'
import DescriptionRounded from '@mui/icons-material/DescriptionRounded'
import {
  Alert,
  Button,
  CardContent,
  Chip,
  LinearProgress,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Typography,
} from '@mui/material'
import type { EventAttachment } from '../api/eventsApi'
import { EmptyState } from '../../../shared/ui/EmptyState'
import { TableSkeletonRows } from '../../../shared/ui/TableSkeletonRows'
import { allowedAttachmentExtensions, formatDateTime, formatFileSize } from '../eventsWorkspace'

type EventAttachmentsSectionProps = {
  attachments: EventAttachment[] | undefined
  isLoading: boolean
  errorMessage: string | null
  canMutateSelectedEvent: boolean
  attachmentFeedback: string | null
  uploadPending: boolean
  uploadProgress: number | null
  onAttachmentChange: (event: React.ChangeEvent<HTMLInputElement>) => void
}

export function EventAttachmentsSection({
  attachments,
  isLoading,
  errorMessage,
  canMutateSelectedEvent,
  attachmentFeedback,
  uploadPending,
  uploadProgress,
  onAttachmentChange,
}: EventAttachmentsSectionProps) {
  return (
    <CardContent>
      <Stack spacing={2.5}>
        <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} sx={{ justifyContent: 'space-between', alignItems: { md: 'flex-start' } }}>
          <Stack spacing={1}>
            <Typography variant="h5">Evidence attachments</Typography>
            <Typography color="text.secondary">
              Allowed file types: {allowedAttachmentExtensions.join(', ')}. Maximum file size: 20 MB. Uploads are versioned instead of overwritten.
            </Typography>
          </Stack>

          <Button
            component="label"
            variant="outlined"
            startIcon={<CloudUploadRounded />}
            disabled={!canMutateSelectedEvent || uploadPending}
          >
            Upload attachment
            <input hidden data-testid="attachment-input" type="file" onChange={onAttachmentChange} />
          </Button>
        </Stack>

        {uploadPending ? (
          <Stack spacing={1}>
            <Typography variant="body2" color="text.secondary">
              {uploadProgress ? `Uploading evidence… ${uploadProgress}%` : 'Uploading evidence…'}
            </Typography>
            <LinearProgress variant={uploadProgress !== null ? 'determinate' : 'indeterminate'} value={uploadProgress ?? 0} />
          </Stack>
        ) : null}

        {attachmentFeedback ? <Alert severity="warning">{attachmentFeedback}</Alert> : null}
        {errorMessage ? <Alert severity="error">{errorMessage}</Alert> : null}
        {!canMutateSelectedEvent ? (
          <Alert severity="info">Attachments can only be added while the event stays in Draft or Sent Back.</Alert>
        ) : null}

        {isLoading ? (
          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>File</TableCell>
                  <TableCell>Type</TableCell>
                  <TableCell>Version</TableCell>
                  <TableCell>Uploaded</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                <TableSkeletonRows columnCount={4} rowCount={3} />
              </TableBody>
            </Table>
          </TableContainer>
        ) : attachments && attachments.length > 0 ? (
          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>File</TableCell>
                  <TableCell>Type</TableCell>
                  <TableCell>Version</TableCell>
                  <TableCell>Uploaded</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {attachments.map((attachment) => (
                  <TableRow key={attachment.id} hover>
                    <TableCell>
                      <Stack direction="row" spacing={1} sx={{ alignItems: 'center' }}>
                        <DescriptionRounded fontSize="small" color="action" />
                        <Stack spacing={0.25}>
                          <Typography sx={{ fontWeight: 700 }}>{attachment.fileName}</Typography>
                          <Typography variant="body2" color="text.secondary">
                            {formatFileSize(attachment.sizeBytes)}
                          </Typography>
                        </Stack>
                      </Stack>
                    </TableCell>
                    <TableCell>{attachment.fileExtension.toUpperCase()}</TableCell>
                    <TableCell>
                      <Chip size="small" icon={<AttachFileRounded />} label={`v${attachment.versionNumber}`} />
                    </TableCell>
                    <TableCell>{formatDateTime(attachment.createdAt)}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        ) : (
          <EmptyState
            compact
            title="No evidence registered yet"
            description="Upload supporting evidence while the event is still editable so reviewers receive a complete workflow package."
            align="left"
          />
        )}
      </Stack>
    </CardContent>
  )
}