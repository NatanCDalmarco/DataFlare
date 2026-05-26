import Inventory2Rounded from '@mui/icons-material/Inventory2Rounded'
import PrecisionManufacturingRounded from '@mui/icons-material/PrecisionManufacturingRounded'
import RuleFolderRounded from '@mui/icons-material/RuleFolderRounded'
import { Box, Chip, Stack, Tab, Tabs } from '@mui/material'
import { useState } from 'react'
import { PageHeader } from '../../../shared/ui/PageHeader'
import { EquipmentCatalogSection } from '../components/EquipmentCatalogSection'
import { ReasonsCatalogSection } from '../components/ReasonsCatalogSection'
import { UnitsCatalogSection } from '../components/UnitsCatalogSection'

export function CatalogPage() {
  const [tab, setTab] = useState<'units' | 'equipment' | 'reasons'>('units')

  return (
    <Stack spacing={3}>
      <PageHeader
        eyebrow="Catalog"
        title="Reference data console"
        description="Units, equipment, and reasons in one place."
      />

      <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
        <Chip icon={<Inventory2Rounded />} label="Units" variant="outlined" />
        <Chip icon={<PrecisionManufacturingRounded />} label="Equipment" variant="outlined" />
        <Chip icon={<RuleFolderRounded />} label="Reasons" variant="outlined" />
      </Stack>

      <Box className="content-panel" sx={{ width: 'fit-content', maxWidth: '100%', borderRadius: '20px', p: 0.5 }}>
        <Tabs
          value={tab}
          onChange={(_, nextValue) => setTab(nextValue)}
          variant="scrollable"
          allowScrollButtonsMobile
          sx={{
            minHeight: 0,
            '& .MuiTabs-flexContainer': {
              gap: 0.75,
            },
            '& .MuiTabs-scrollButtons': {
              color: 'text.secondary',
            },
          }}
        >
          <Tab value="units" label="Operational units" sx={{ px: { xs: 1.25, sm: 1.75 } }} />
          <Tab value="equipment" label="Equipment" sx={{ px: { xs: 1.25, sm: 1.75 } }} />
          <Tab value="reasons" label="Reasons" sx={{ px: { xs: 1.25, sm: 1.75 } }} />
        </Tabs>
      </Box>

      {tab === 'units' ? <UnitsCatalogSection /> : null}
      {tab === 'equipment' ? <EquipmentCatalogSection /> : null}
      {tab === 'reasons' ? <ReasonsCatalogSection /> : null}
    </Stack>
  )
}