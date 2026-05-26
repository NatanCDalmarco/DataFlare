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
        description="Admin users can manage units, equipment, and flaring reasons through one shared catalog workspace. Each surface uses the backend catalog APIs directly and keeps filtering, pagination, and editing behavior consistent."
      />

      <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
        <Chip icon={<Inventory2Rounded />} label="Units" />
        <Chip icon={<PrecisionManufacturingRounded />} label="Equipment" />
        <Chip icon={<RuleFolderRounded />} label="Reasons" />
      </Stack>

      <Box>
        <Tabs value={tab} onChange={(_, nextValue) => setTab(nextValue)} variant="scrollable" allowScrollButtonsMobile>
          <Tab value="units" label="Operational units" />
          <Tab value="equipment" label="Equipment" />
          <Tab value="reasons" label="Reasons" />
        </Tabs>
      </Box>

      {tab === 'units' ? <UnitsCatalogSection /> : null}
      {tab === 'equipment' ? <EquipmentCatalogSection /> : null}
      {tab === 'reasons' ? <ReasonsCatalogSection /> : null}
    </Stack>
  )
}