import { Button, Dialog, DialogActions, DialogContent, DialogTitle, Typography } from '@mui/material'

type UnsavedChangesDialogProps = {
  open: boolean
  isSaving: boolean
  onClose: () => void
  onDiscard: () => void
  onSave: () => void
}

export function UnsavedChangesDialog({ open, isSaving, onClose, onDiscard, onSave }: UnsavedChangesDialogProps) {
  return (
    <Dialog open={open} onClose={isSaving ? undefined : onClose} fullWidth maxWidth="xs">
      <DialogTitle>You have unsaved changes</DialogTitle>
      <DialogContent>
        <Typography color="text.secondary">
          Save your latest edits before leaving this record, or discard them and continue to the next event workspace.
        </Typography>
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} disabled={isSaving}>
          Continue editing
        </Button>
        <Button onClick={onDiscard} disabled={isSaving} color="warning">
          Discard changes
        </Button>
        <Button onClick={onSave} disabled={isSaving} variant="contained">
          {isSaving ? 'Saving…' : 'Save and continue'}
        </Button>
      </DialogActions>
    </Dialog>
  )
}