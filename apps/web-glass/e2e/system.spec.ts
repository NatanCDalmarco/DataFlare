import path from 'node:path'
import { expect, test, type Browser, type Download, type Locator, type Page } from '@playwright/test'

test.describe.configure({ mode: 'serial' })

const runId = Date.now().toString().slice(-8)
const adminCredentials = {
  email: 'admin@dataflare.local',
  password: 'DataflareAdmin123!',
}
const supervisorCredentials = {
  email: 'supervisor@dataflare.local',
  password: 'Supervisor123!',
}
const managerCredentials = {
  email: 'manager@dataflare.local',
  password: 'Manager123!',
}
const auditorCredentials = {
  email: 'auditor@dataflare.local',
  password: 'Auditor123!',
}

const tempOperator = {
  email: `e2e-operator-${runId}@dataflare.local`,
  password: `E2EOperator!${runId}`,
  displayName: `E2E Operator ${runId}`,
  updatedDisplayName: `E2E Operator ${runId} Updated`,
}

const catalog = {
  unitCode: `E2EU${runId}`,
  unitName: `E2E Unit ${runId}`,
  equipmentCode: `E2EE${runId}`,
  equipmentName: `E2E Equipment ${runId}`,
  reasonCode: `E2ER${runId}`,
  reasonName: `E2E Reason ${runId}`,
  reasonDescription: `Reason created by E2E ${runId}`,
}

const workflow = {
  approvedDescription: `E2E approved flow ${runId}`,
  reworkDescription: `E2E rework flow ${runId}`,
  resubmittedDescription: `E2E rework flow ${runId} resubmitted`,
  approvedEventId: '',
  reworkEventId: '',
}

const attachmentPath = path.resolve(process.cwd(), 'e2e', 'fixtures', 'event-evidence.csv')

async function createLoggedInPage(browser: Browser, credentials: { email: string; password: string }) {
  const context = await browser.newContext({ acceptDownloads: true })
  const page = await context.newPage()

  await page.goto('/auth/login')
  await expect(page.getByRole('heading', { name: 'Sign in' })).toBeVisible()
  await page.getByLabel('Email').fill(credentials.email)
  await page.getByLabel('Password').fill(credentials.password)
  await page.getByRole('button', { name: 'Sign in' }).click()
  await expect(page).toHaveURL(/\/($|\?)/)
  await expect(page.getByText(/Welcome back/i)).toBeVisible()

  return { context, page }
}

function escapeRegex(value: string) {
  return value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
}

async function selectMuiOption(page: Page, scope: Page | Locator, label: string, optionText: string) {
  await scope.getByRole('combobox', { name: new RegExp(`^${escapeRegex(label)}(?:\\s|$)`) }).first().click()
  await page.getByRole('option', { name: optionText, exact: true }).click()
}

async function goTo(page: Page, path: string, heading: string) {
  await page.goto(path)
  await expect(page.getByRole('heading', { name: heading })).toBeVisible()
}

async function createEventDraft(page: Page, description: string, occurredAt: string, burnedVolume: string) {
  await goTo(page, '/events', 'Flaring event workspace')
  await page.getByRole('button', { name: 'New draft' }).click()
  await expect(page).toHaveURL(/\/events\/new$/)
  await selectMuiOption(page, page, 'Operational unit', `${catalog.unitCode} · ${catalog.unitName}`)
  await selectMuiOption(page, page, 'Equipment', `${catalog.equipmentCode} · ${catalog.equipmentName}`)
  await selectMuiOption(page, page, 'Flaring reason', `${catalog.reasonCode} · ${catalog.reasonName}`)
  await page.getByLabel('Occurred at').fill(occurredAt)
  await page.getByLabel('Burned volume').fill(burnedVolume)
  await page.getByLabel('Operational description').fill(description)
  await page.getByRole('button', { name: 'Create draft' }).click()
  await expect(page).toHaveURL(/\/events\/[0-9a-f\-]+$/)

  const eventId = page.url().split('/').pop() ?? ''
  expect(eventId).not.toBe('')

  await expect(page.getByRole('heading', { name: 'Evidence attachments' })).toBeVisible()
  await page.getByTestId('attachment-input').setInputFiles(attachmentPath)
  await expect(page.getByText('event-evidence.csv')).toBeVisible()
  await page.getByRole('button', { name: 'Submit event' }).click()
  await expect(page.getByText('This event is currently read-only in the registration workspace.')).toBeVisible()

  return eventId
}

async function searchAndOpenWorkflowItem(page: Page, searchText: string) {
  await page.getByLabel('Search queue').fill(searchText)
  const item = page.getByText(searchText).first()
  await expect(item).toBeVisible()
  await item.click()
}

async function completeWorkflowAction(page: Page, actionName: 'Start review' | 'Send back' | 'Approve event' | 'Reject event', justification: string) {
  await page.getByRole('button', { name: actionName }).click()
  const dialog = page.getByRole('dialog')
  await expect(dialog).toBeVisible()
  await dialog.getByLabel('Justification').fill(justification)
  await dialog.getByRole('button', { name: actionName }).click()
  await expect(dialog).toBeHidden()
}

async function searchEventAndOpen(page: Page, description: string, statusText: string) {
  await page.getByLabel('Search events').fill(description)
  await selectMuiOption(page, page, 'Status', statusText)
  const row = page.locator('tbody tr').filter({ hasText: description }).first()
  await expect(row).toBeVisible()
  await row.click()
}

async function expectDownload(downloadPromise: Promise<Download>, fileExtension: '.csv' | '.pdf') {
  const download = await downloadPromise
  const suggestedFile = download.suggestedFilename()
  expect(suggestedFile.endsWith(fileExtension)).toBeTruthy()
  await download.path()
}

test('admin can manage users and catalog data', async ({ browser }) => {
  const { context, page } = await createLoggedInPage(browser, adminCredentials)

  await goTo(page, '/admin', 'Identity administration workspace')
  await page.getByRole('button', { name: 'Create user' }).click()
  const userDialog = page.getByRole('dialog')
  await userDialog.getByLabel('Email').fill(tempOperator.email)
  await userDialog.getByLabel('Display name').fill(tempOperator.displayName)
  await userDialog.getByLabel('Temporary password').fill(tempOperator.password)
  await userDialog.getByRole('button', { name: 'Create user' }).click()
  await expect(userDialog).toBeHidden()
  await page.getByLabel('Search users').fill(tempOperator.email)
  await expect(page.getByText(tempOperator.email)).toBeVisible()
  await page.getByRole('button', { name: `Edit ${tempOperator.displayName}` }).click()
  const editUserDialog = page.getByRole('dialog')
  await editUserDialog.getByLabel('Display name').fill(tempOperator.updatedDisplayName)
  await editUserDialog.getByRole('button', { name: 'Save changes' }).click()
  await expect(editUserDialog).toBeHidden()
  await expect(page.getByText(tempOperator.updatedDisplayName)).toBeVisible()

  await goTo(page, '/catalog', 'Reference data console')

  await page.getByRole('button', { name: 'Create unit' }).click()
  const unitDialog = page.getByRole('dialog')
  await unitDialog.getByLabel('Code').fill(catalog.unitCode)
  await unitDialog.getByLabel('Name').fill(catalog.unitName)
  await unitDialog.getByRole('button', { name: 'Create unit' }).click()
  await expect(unitDialog).toBeHidden()
  await page.getByLabel('Search units').fill(catalog.unitCode)
  await expect(page.getByText(catalog.unitCode)).toBeVisible()

  await page.getByRole('tab', { name: 'Equipment' }).click()
  await page.getByRole('button', { name: 'Create equipment' }).click()
  const equipmentDialog = page.getByRole('dialog')
  await selectMuiOption(page, equipmentDialog, 'Operational unit', `${catalog.unitCode} · ${catalog.unitName}`)
  await equipmentDialog.getByLabel('Code').fill(catalog.equipmentCode)
  await equipmentDialog.getByLabel('Name').fill(catalog.equipmentName)
  await equipmentDialog.getByRole('button', { name: 'Create equipment' }).click()
  await expect(equipmentDialog).toBeHidden()
  await page.getByLabel('Search equipment').fill(catalog.equipmentCode)
  await expect(page.getByText(catalog.equipmentCode)).toBeVisible()

  await page.getByRole('tab', { name: 'Reasons' }).click()
  await page.getByRole('button', { name: 'Create reason' }).click()
  const reasonDialog = page.getByRole('dialog')
  await reasonDialog.getByLabel('Code').fill(catalog.reasonCode)
  await reasonDialog.getByLabel('Name').fill(catalog.reasonName)
  await reasonDialog.getByLabel('Description').fill(catalog.reasonDescription)
  await reasonDialog.getByRole('button', { name: 'Create reason' }).click()
  await expect(reasonDialog).toBeHidden()
  await page.getByLabel('Search reasons').fill(catalog.reasonCode)
  await expect(page.getByText(catalog.reasonCode)).toBeVisible()

  const { context: operatorContext, page: operatorPage } = await createLoggedInPage(browser, {
    email: tempOperator.email,
    password: tempOperator.password,
  })
  await goTo(operatorPage, '/events', 'Flaring event workspace')
  await operatorContext.close()

  await context.close()
})

test('operator can create, attach evidence to, and submit events', async ({ browser }) => {
  const { context, page } = await createLoggedInPage(browser, {
    email: tempOperator.email,
    password: tempOperator.password,
  })

  workflow.approvedEventId = await createEventDraft(page, workflow.approvedDescription, '2026-05-26T10:15', '111.111')
  workflow.reworkEventId = await createEventDraft(page, workflow.reworkDescription, '2026-05-26T10:45', '222.222')

  await context.close()
})

test('supervisor can start review and send back an event', async ({ browser }) => {
  const { context, page } = await createLoggedInPage(browser, supervisorCredentials)

  await goTo(page, '/workflow', 'Review inbox')
  await searchAndOpenWorkflowItem(page, workflow.approvedDescription)
  await completeWorkflowAction(page, 'Start review', `Review started for ${workflow.approvedDescription}`)
  await expect(page.getByText('Under Review').first()).toBeVisible()

  await searchAndOpenWorkflowItem(page, workflow.reworkDescription)
  await completeWorkflowAction(page, 'Start review', `Review started for ${workflow.reworkDescription}`)
  await completeWorkflowAction(page, 'Send back', `Needs rework for ${workflow.reworkDescription}`)
  await expect(page.getByText('No workflow items matched')).toBeVisible()

  await context.close()
})

test('operator can revise a sent-back event, upload a new evidence version, and resubmit', async ({ browser }) => {
  const { context, page } = await createLoggedInPage(browser, {
    email: tempOperator.email,
    password: tempOperator.password,
  })

  await goTo(page, '/events', 'Flaring event workspace')
  await searchEventAndOpen(page, workflow.reworkDescription, 'Sent Back')
  await page.getByLabel('Operational description').fill(workflow.resubmittedDescription)
  await page.getByRole('button', { name: 'Save changes' }).click()
  await expect(page.getByText('Ready to submit')).toBeVisible()
  await expect(page.locator('tbody tr').filter({ hasText: workflow.resubmittedDescription }).first()).toBeVisible()
  await page.getByTestId('attachment-input').setInputFiles(attachmentPath)
  await expect(page.getByText('v2')).toBeVisible()
  await page.getByRole('button', { name: 'Submit event' }).click()
  await expect(page.getByText('This event is currently read-only in the registration workspace.')).toBeVisible()

  await context.close()
})

test('supervisor can review the resubmitted event', async ({ browser }) => {
  const { context, page } = await createLoggedInPage(browser, supervisorCredentials)

  await goTo(page, '/workflow', 'Review inbox')
  await searchAndOpenWorkflowItem(page, workflow.resubmittedDescription)
  await completeWorkflowAction(page, 'Start review', `Second review started for ${workflow.resubmittedDescription}`)
  await expect(page.getByText('Under Review').first()).toBeVisible()

  await context.close()
})

test('manager can approve and reject events, then export reports', async ({ browser }) => {
  const { context, page } = await createLoggedInPage(browser, managerCredentials)

  await goTo(page, '/workflow', 'Review inbox')
  await searchAndOpenWorkflowItem(page, workflow.approvedDescription)
  await completeWorkflowAction(page, 'Approve event', `Approved by manager for ${workflow.approvedDescription}`)

  await searchAndOpenWorkflowItem(page, workflow.resubmittedDescription)
  await completeWorkflowAction(page, 'Reject event', `Rejected by manager for ${workflow.resubmittedDescription}`)

  await goTo(page, '/reports', 'Reporting and exports')
  await selectMuiOption(page, page, 'Operational unit', `${catalog.unitCode} · ${catalog.unitName}`)
  await expect(page.getByText(catalog.unitCode).first()).toBeVisible()
  await selectMuiOption(page, page, 'Lifecycle', 'Approved')
  await expect(page.getByText(workflow.approvedDescription)).toBeVisible()

  const csvDownload = page.waitForEvent('download')
  await page.getByRole('button', { name: 'Export CSV' }).click()
  await expectDownload(csvDownload, '.csv')

  const pdfDownload = page.waitForEvent('download')
  await page.getByRole('button', { name: 'Export PDF' }).click()
  await expectDownload(pdfDownload, '.pdf')

  await context.close()
})

test('auditor can filter and inspect the audit trail for the approved event', async ({ browser }) => {
  const { context, page } = await createLoggedInPage(browser, auditorCredentials)

  await goTo(page, '/audit', 'Traceability workspace')
  await selectMuiOption(page, page, 'Aggregate type', 'Event')
  await page.getByLabel('Aggregate id').fill(workflow.approvedEventId)
  await selectMuiOption(page, page, 'Action', 'Event Submitted')
  await expect(page.getByText('Audit detail')).toBeVisible()
  await expect(page.getByText(workflow.approvedEventId).first()).toBeVisible()

  await context.close()
})