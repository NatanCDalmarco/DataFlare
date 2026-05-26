-- Local-only demo dataset for stakeholder walkthroughs and manual testing.

INSERT INTO identity.user_account (id, email, display_name, password_hash, status, created_at, updated_at)
VALUES
    ('51111111-1111-4111-8111-111111111111', 'operator@dataflare.local', 'Operations Desk', '$2a$10$zemI5aBlnUaM9Bf.g7VMjOO0VDlt2r8B9Muh8wLoYlgZqXNzTk2He', 'ACTIVE', TIMESTAMPTZ '2026-05-01 08:00:00Z', TIMESTAMPTZ '2026-05-01 08:00:00Z'),
    ('52222222-2222-4222-8222-222222222222', 'supervisor@dataflare.local', 'Workflow Supervisor', '$2a$10$bxO4xXIZDMmwTXLUdTbTVeJlHJkqEhM6dapbzb.F0WcWj77dPi52.', 'ACTIVE', TIMESTAMPTZ '2026-05-01 08:05:00Z', TIMESTAMPTZ '2026-05-01 08:05:00Z'),
    ('53333333-3333-4333-8333-333333333333', 'manager@dataflare.local', 'Operations Manager', '$2a$10$NuE37YO2pZzyNiX3Nziy0ufJYgfNAbdm39IB1o4BToze6c9ALFK2O', 'ACTIVE', TIMESTAMPTZ '2026-05-01 08:10:00Z', TIMESTAMPTZ '2026-05-01 08:10:00Z'),
    ('54444444-4444-4444-8444-444444444444', 'auditor@dataflare.local', 'Audit Analyst', '$2a$10$w/cRVf9MoAB6NiV4DsOqhOC3Ist/wIJFArMXYcDT7zHgE9sQ7Fc7G', 'ACTIVE', TIMESTAMPTZ '2026-05-01 08:15:00Z', TIMESTAMPTZ '2026-05-01 08:15:00Z')
ON CONFLICT (id) DO UPDATE
SET
    email = EXCLUDED.email,
    display_name = EXCLUDED.display_name,
    password_hash = EXCLUDED.password_hash,
    status = EXCLUDED.status,
    updated_at = EXCLUDED.updated_at;

INSERT INTO identity.user_role (user_id, role_name, granted_at)
VALUES
    ('51111111-1111-4111-8111-111111111111', 'OPERATOR', TIMESTAMPTZ '2026-05-01 08:00:00Z'),
    ('52222222-2222-4222-8222-222222222222', 'SUPERVISOR', TIMESTAMPTZ '2026-05-01 08:05:00Z'),
    ('53333333-3333-4333-8333-333333333333', 'MANAGER', TIMESTAMPTZ '2026-05-01 08:10:00Z'),
    ('54444444-4444-4444-8444-444444444444', 'AUDITOR', TIMESTAMPTZ '2026-05-01 08:15:00Z')
ON CONFLICT (user_id, role_name) DO NOTHING;

INSERT INTO catalog.operational_unit (id, code, name, status, created_at, updated_at)
VALUES
    ('61111111-1111-4111-8111-111111111111', 'UNIT-ALPHA', 'North Sea Alpha', 'ACTIVE', TIMESTAMPTZ '2026-05-01 09:00:00Z', TIMESTAMPTZ '2026-05-01 09:00:00Z'),
    ('62222222-2222-4222-8222-222222222222', 'UNIT-BRAVO', 'Campos Bravo', 'ACTIVE', TIMESTAMPTZ '2026-05-01 09:05:00Z', TIMESTAMPTZ '2026-05-01 09:05:00Z'),
    ('63333333-3333-4333-8333-333333333333', 'UNIT-LEGACY', 'Legacy Demo Unit', 'INACTIVE', TIMESTAMPTZ '2026-05-01 09:10:00Z', TIMESTAMPTZ '2026-05-01 09:10:00Z')
ON CONFLICT (id) DO UPDATE
SET
    code = EXCLUDED.code,
    name = EXCLUDED.name,
    status = EXCLUDED.status,
    updated_at = EXCLUDED.updated_at;

INSERT INTO catalog.equipment (id, unit_id, code, name, status, created_at, updated_at)
VALUES
    ('71111111-1111-4111-8111-111111111111', '61111111-1111-4111-8111-111111111111', 'EQ-ALPHA-FS1', 'Alpha Flare Stack 1', 'ACTIVE', TIMESTAMPTZ '2026-05-01 09:20:00Z', TIMESTAMPTZ '2026-05-01 09:20:00Z'),
    ('72222222-2222-4222-8222-222222222222', '61111111-1111-4111-8111-111111111111', 'EQ-ALPHA-CMP1', 'Alpha Compressor 1', 'ACTIVE', TIMESTAMPTZ '2026-05-01 09:25:00Z', TIMESTAMPTZ '2026-05-01 09:25:00Z'),
    ('73333333-3333-4333-8333-333333333333', '62222222-2222-4222-8222-222222222222', 'EQ-BRAVO-SEP1', 'Bravo Separator 1', 'ACTIVE', TIMESTAMPTZ '2026-05-01 09:30:00Z', TIMESTAMPTZ '2026-05-01 09:30:00Z'),
    ('74444444-4444-4444-8444-444444444444', '63333333-3333-4333-8333-333333333333', 'EQ-LEGACY-BNR1', 'Legacy Burner 1', 'INACTIVE', TIMESTAMPTZ '2026-05-01 09:35:00Z', TIMESTAMPTZ '2026-05-01 09:35:00Z')
ON CONFLICT (id) DO UPDATE
SET
    unit_id = EXCLUDED.unit_id,
    code = EXCLUDED.code,
    name = EXCLUDED.name,
    status = EXCLUDED.status,
    updated_at = EXCLUDED.updated_at;

INSERT INTO catalog.reason_catalog (id, code, name, description, status, created_at, updated_at)
VALUES
    ('81111111-1111-4111-8111-111111111111', 'MAINT', 'Scheduled Maintenance', 'Planned maintenance activity with controlled flaring.', 'ACTIVE', TIMESTAMPTZ '2026-05-01 09:40:00Z', TIMESTAMPTZ '2026-05-01 09:40:00Z'),
    ('82222222-2222-4222-8222-222222222222', 'SAFETY', 'Safety Shutdown', 'Safety-driven shutdown or protective venting.', 'ACTIVE', TIMESTAMPTZ '2026-05-01 09:45:00Z', TIMESTAMPTZ '2026-05-01 09:45:00Z'),
    ('83333333-3333-4333-8333-333333333333', 'UPSET', 'Process Upset', 'Operational upset or instability in the process train.', 'ACTIVE', TIMESTAMPTZ '2026-05-01 09:50:00Z', TIMESTAMPTZ '2026-05-01 09:50:00Z'),
    ('84444444-4444-4444-8444-444444444444', 'STARTUP', 'Startup Stabilization', 'Commissioning or startup stabilization window.', 'ACTIVE', TIMESTAMPTZ '2026-05-01 09:55:00Z', TIMESTAMPTZ '2026-05-01 09:55:00Z'),
    ('85555555-5555-4555-8555-555555555555', 'LEGACY', 'Legacy Test Reason', 'Inactive catalog entry kept for admin filtering demos.', 'INACTIVE', TIMESTAMPTZ '2026-05-01 10:00:00Z', TIMESTAMPTZ '2026-05-01 10:00:00Z')
ON CONFLICT (id) DO UPDATE
SET
    code = EXCLUDED.code,
    name = EXCLUDED.name,
    description = EXCLUDED.description,
    status = EXCLUDED.status,
    updated_at = EXCLUDED.updated_at;

INSERT INTO event.flaring_event (
    id,
    unit_id,
    equipment_id,
    reason_id,
    occurred_at,
    burned_volume,
    description,
    status,
    created_by_user_id,
    updated_by_user_id,
    submitted_by_user_id,
    submitted_at,
    created_at,
    updated_at
)
VALUES
    ('91111111-1111-4111-8111-111111111111', '61111111-1111-4111-8111-111111111111', '71111111-1111-4111-8111-111111111111', '81111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-10 07:45:00Z', 18.750, 'Draft event prepared for the morning maintenance window.', 'DRAFT', '51111111-1111-4111-8111-111111111111', '51111111-1111-4111-8111-111111111111', NULL, NULL, TIMESTAMPTZ '2026-05-10 07:50:00Z', TIMESTAMPTZ '2026-05-10 08:15:00Z'),
    ('92222222-2222-4222-8222-222222222222', '61111111-1111-4111-8111-111111111111', '72222222-2222-4222-8222-222222222222', '83333333-3333-4333-8333-333333333333', TIMESTAMPTZ '2026-05-11 10:05:00Z', 32.400, 'Submitted event awaiting supervisor review after compressor instability.', 'SUBMITTED', '51111111-1111-4111-8111-111111111111', '51111111-1111-4111-8111-111111111111', '51111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-11 10:45:00Z', TIMESTAMPTZ '2026-05-11 10:10:00Z', TIMESTAMPTZ '2026-05-11 10:45:00Z'),
    ('93333333-3333-4333-8333-333333333333', '62222222-2222-4222-8222-222222222222', '73333333-3333-4333-8333-333333333333', '82222222-2222-4222-8222-222222222222', TIMESTAMPTZ '2026-05-12 05:30:00Z', 14.250, 'Safety-triggered venting currently under review.', 'UNDER_REVIEW', '51111111-1111-4111-8111-111111111111', '52222222-2222-4222-8222-222222222222', '51111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-12 06:00:00Z', TIMESTAMPTZ '2026-05-12 05:35:00Z', TIMESTAMPTZ '2026-05-12 06:40:00Z'),
    ('94444444-4444-4444-8444-444444444444', '61111111-1111-4111-8111-111111111111', '71111111-1111-4111-8111-111111111111', '81111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-13 11:15:00Z', 41.900, 'Maintenance event sent back for more evidence before approval.', 'SENT_BACK', '51111111-1111-4111-8111-111111111111', '52222222-2222-4222-8222-222222222222', '51111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-13 11:45:00Z', TIMESTAMPTZ '2026-05-13 11:20:00Z', TIMESTAMPTZ '2026-05-13 12:40:00Z'),
    ('95555555-5555-4555-8555-555555555555', '62222222-2222-4222-8222-222222222222', '73333333-3333-4333-8333-333333333333', '84444444-4444-4444-8444-444444444444', TIMESTAMPTZ '2026-05-14 03:10:00Z', 11.600, 'Startup stabilization event fully approved by management.', 'APPROVED', '51111111-1111-4111-8111-111111111111', '53333333-3333-4333-8333-333333333333', '51111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-14 03:40:00Z', TIMESTAMPTZ '2026-05-14 03:15:00Z', TIMESTAMPTZ '2026-05-14 05:00:00Z'),
    ('96666666-6666-4666-8666-666666666666', '61111111-1111-4111-8111-111111111111', '72222222-2222-4222-8222-222222222222', '83333333-3333-4333-8333-333333333333', TIMESTAMPTZ '2026-05-15 16:20:00Z', 27.300, 'Process upset entry rejected because supporting context was insufficient.', 'REJECTED', '51111111-1111-4111-8111-111111111111', '53333333-3333-4333-8333-333333333333', '51111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-15 16:50:00Z', TIMESTAMPTZ '2026-05-15 16:25:00Z', TIMESTAMPTZ '2026-05-15 18:00:00Z')
ON CONFLICT (id) DO UPDATE
SET
    unit_id = EXCLUDED.unit_id,
    equipment_id = EXCLUDED.equipment_id,
    reason_id = EXCLUDED.reason_id,
    occurred_at = EXCLUDED.occurred_at,
    burned_volume = EXCLUDED.burned_volume,
    description = EXCLUDED.description,
    status = EXCLUDED.status,
    created_by_user_id = EXCLUDED.created_by_user_id,
    updated_by_user_id = EXCLUDED.updated_by_user_id,
    submitted_by_user_id = EXCLUDED.submitted_by_user_id,
    submitted_at = EXCLUDED.submitted_at,
    created_at = EXCLUDED.created_at,
    updated_at = EXCLUDED.updated_at;

INSERT INTO event.event_attachment (
    id,
    event_id,
    file_name,
    normalized_file_name,
    file_extension,
    content_type,
    size_bytes,
    version_number,
    object_key,
    uploaded_by_user_id,
    created_at
)
VALUES
    ('b1111111-1111-4111-8111-111111111111', '91111111-1111-4111-8111-111111111111', 'maintenance-report.pdf', 'maintenance-report.pdf', 'pdf', 'application/pdf', 284312, 1, 'events/91111111-1111-4111-8111-111111111111/attachments/b1111111-1111-4111-8111-111111111111/v1/maintenance-report.pdf', '51111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-10 08:20:00Z'),
    ('b2222222-2222-4222-8222-222222222222', '91111111-1111-4111-8111-111111111111', 'maintenance-report.pdf', 'maintenance-report.pdf', 'pdf', 'application/pdf', 295004, 2, 'events/91111111-1111-4111-8111-111111111111/attachments/b2222222-2222-4222-8222-222222222222/v2/maintenance-report.pdf', '51111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-10 08:32:00Z'),
    ('b3333333-3333-4333-8333-333333333333', '94444444-4444-4444-8444-444444444444', 'corrective-photo.jpg', 'corrective-photo.jpg', 'jpg', 'image/jpeg', 182944, 1, 'events/94444444-4444-4444-8444-444444444444/attachments/b3333333-3333-4333-8333-333333333333/v1/corrective-photo.jpg', '51111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-13 12:55:00Z'),
    ('b4444444-4444-4444-8444-444444444444', '95555555-5555-4555-8555-555555555555', 'startup-checklist.xlsx', 'startup-checklist.xlsx', 'xlsx', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', 63412, 1, 'events/95555555-5555-4555-8555-555555555555/attachments/b4444444-4444-4444-8444-444444444444/v1/startup-checklist.xlsx', '51111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-14 03:25:00Z')
ON CONFLICT (id) DO UPDATE
SET
    event_id = EXCLUDED.event_id,
    file_name = EXCLUDED.file_name,
    normalized_file_name = EXCLUDED.normalized_file_name,
    file_extension = EXCLUDED.file_extension,
    content_type = EXCLUDED.content_type,
    size_bytes = EXCLUDED.size_bytes,
    version_number = EXCLUDED.version_number,
    object_key = EXCLUDED.object_key,
    uploaded_by_user_id = EXCLUDED.uploaded_by_user_id,
    created_at = EXCLUDED.created_at;

INSERT INTO workflow.workflow_instance (id, event_id, status, submission_count, last_action_at, created_at, updated_at)
VALUES
    ('a2222222-2222-4222-8222-222222222222', '92222222-2222-4222-8222-222222222222', 'SUBMITTED', 1, TIMESTAMPTZ '2026-05-11 10:45:00Z', TIMESTAMPTZ '2026-05-11 10:45:00Z', TIMESTAMPTZ '2026-05-11 10:45:00Z'),
    ('a3333333-3333-4333-8333-333333333333', '93333333-3333-4333-8333-333333333333', 'UNDER_REVIEW', 1, TIMESTAMPTZ '2026-05-12 06:40:00Z', TIMESTAMPTZ '2026-05-12 06:00:00Z', TIMESTAMPTZ '2026-05-12 06:40:00Z'),
    ('a4444444-4444-4444-8444-444444444444', '94444444-4444-4444-8444-444444444444', 'SENT_BACK', 1, TIMESTAMPTZ '2026-05-13 12:40:00Z', TIMESTAMPTZ '2026-05-13 11:45:00Z', TIMESTAMPTZ '2026-05-13 12:40:00Z'),
    ('a5555555-5555-4555-8555-555555555555', '95555555-5555-4555-8555-555555555555', 'APPROVED', 1, TIMESTAMPTZ '2026-05-14 05:00:00Z', TIMESTAMPTZ '2026-05-14 03:40:00Z', TIMESTAMPTZ '2026-05-14 05:00:00Z'),
    ('a6666666-6666-4666-8666-666666666666', '96666666-6666-4666-8666-666666666666', 'REJECTED', 1, TIMESTAMPTZ '2026-05-15 18:00:00Z', TIMESTAMPTZ '2026-05-15 16:50:00Z', TIMESTAMPTZ '2026-05-15 18:00:00Z')
ON CONFLICT (id) DO UPDATE
SET
    event_id = EXCLUDED.event_id,
    status = EXCLUDED.status,
    submission_count = EXCLUDED.submission_count,
    last_action_at = EXCLUDED.last_action_at,
    created_at = EXCLUDED.created_at,
    updated_at = EXCLUDED.updated_at;

INSERT INTO workflow.workflow_decision_history (
    id,
    workflow_instance_id,
    event_id,
    action_type,
    from_status,
    to_status,
    actor_user_id,
    actor_display_name,
    actor_email,
    justification,
    created_at
)
VALUES
    ('d2000000-0000-4000-8000-000000000001', 'a2222222-2222-4222-8222-222222222222', '92222222-2222-4222-8222-222222222222', 'SUBMITTED', NULL, 'SUBMITTED', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'Workflow synchronized after event submission.', TIMESTAMPTZ '2026-05-11 10:45:00Z'),
    ('d3000000-0000-4000-8000-000000000001', 'a3333333-3333-4333-8333-333333333333', '93333333-3333-4333-8333-333333333333', 'SUBMITTED', NULL, 'SUBMITTED', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'Workflow synchronized after event submission.', TIMESTAMPTZ '2026-05-12 06:00:00Z'),
    ('d3000000-0000-4000-8000-000000000002', 'a3333333-3333-4333-8333-333333333333', '93333333-3333-4333-8333-333333333333', 'REVIEW_STARTED', 'SUBMITTED', 'UNDER_REVIEW', '52222222-2222-4222-8222-222222222222', 'Workflow Supervisor', 'supervisor@dataflare.local', 'Initial review started to validate the safety shutdown context.', TIMESTAMPTZ '2026-05-12 06:40:00Z'),
    ('d4000000-0000-4000-8000-000000000001', 'a4444444-4444-4444-8444-444444444444', '94444444-4444-4444-8444-444444444444', 'SUBMITTED', NULL, 'SUBMITTED', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'Workflow synchronized after event submission.', TIMESTAMPTZ '2026-05-13 11:45:00Z'),
    ('d4000000-0000-4000-8000-000000000002', 'a4444444-4444-4444-8444-444444444444', '94444444-4444-4444-8444-444444444444', 'REVIEW_STARTED', 'SUBMITTED', 'UNDER_REVIEW', '52222222-2222-4222-8222-222222222222', 'Workflow Supervisor', 'supervisor@dataflare.local', 'Review started after maintenance evidence package was received.', TIMESTAMPTZ '2026-05-13 12:10:00Z'),
    ('d4000000-0000-4000-8000-000000000003', 'a4444444-4444-4444-8444-444444444444', '94444444-4444-4444-8444-444444444444', 'SENT_BACK', 'UNDER_REVIEW', 'SENT_BACK', '52222222-2222-4222-8222-222222222222', 'Workflow Supervisor', 'supervisor@dataflare.local', 'Please attach a clearer root-cause explanation and the latest maintenance note.', TIMESTAMPTZ '2026-05-13 12:40:00Z'),
    ('d5000000-0000-4000-8000-000000000001', 'a5555555-5555-4555-8555-555555555555', '95555555-5555-4555-8555-555555555555', 'SUBMITTED', NULL, 'SUBMITTED', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'Workflow synchronized after event submission.', TIMESTAMPTZ '2026-05-14 03:40:00Z'),
    ('d5000000-0000-4000-8000-000000000002', 'a5555555-5555-4555-8555-555555555555', '95555555-5555-4555-8555-555555555555', 'REVIEW_STARTED', 'SUBMITTED', 'UNDER_REVIEW', '52222222-2222-4222-8222-222222222222', 'Workflow Supervisor', 'supervisor@dataflare.local', 'Supervisor review started before escalation to management.', TIMESTAMPTZ '2026-05-14 04:10:00Z'),
    ('d5000000-0000-4000-8000-000000000003', 'a5555555-5555-4555-8555-555555555555', '95555555-5555-4555-8555-555555555555', 'APPROVED', 'UNDER_REVIEW', 'APPROVED', '53333333-3333-4333-8333-333333333333', 'Operations Manager', 'manager@dataflare.local', 'Approved after cross-checking startup stabilization records.', TIMESTAMPTZ '2026-05-14 05:00:00Z'),
    ('d6000000-0000-4000-8000-000000000001', 'a6666666-6666-4666-8666-666666666666', '96666666-6666-4666-8666-666666666666', 'SUBMITTED', NULL, 'SUBMITTED', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'Workflow synchronized after event submission.', TIMESTAMPTZ '2026-05-15 16:50:00Z'),
    ('d6000000-0000-4000-8000-000000000002', 'a6666666-6666-4666-8666-666666666666', '96666666-6666-4666-8666-666666666666', 'REVIEW_STARTED', 'SUBMITTED', 'UNDER_REVIEW', '52222222-2222-4222-8222-222222222222', 'Workflow Supervisor', 'supervisor@dataflare.local', 'Review started to inspect the upset narrative and attachments.', TIMESTAMPTZ '2026-05-15 17:20:00Z'),
    ('d6000000-0000-4000-8000-000000000003', 'a6666666-6666-4666-8666-666666666666', '96666666-6666-4666-8666-666666666666', 'REJECTED', 'UNDER_REVIEW', 'REJECTED', '53333333-3333-4333-8333-333333333333', 'Operations Manager', 'manager@dataflare.local', 'Rejected because the operational context and evidence were incomplete.', TIMESTAMPTZ '2026-05-15 18:00:00Z')
ON CONFLICT (id) DO UPDATE
SET
    workflow_instance_id = EXCLUDED.workflow_instance_id,
    event_id = EXCLUDED.event_id,
    action_type = EXCLUDED.action_type,
    from_status = EXCLUDED.from_status,
    to_status = EXCLUDED.to_status,
    actor_user_id = EXCLUDED.actor_user_id,
    actor_display_name = EXCLUDED.actor_display_name,
    actor_email = EXCLUDED.actor_email,
    justification = EXCLUDED.justification,
    created_at = EXCLUDED.created_at;

INSERT INTO reporting.event_report (
    event_id,
    unit_id,
    unit_code,
    unit_name,
    equipment_id,
    equipment_code,
    equipment_name,
    reason_id,
    reason_code,
    reason_name,
    occurred_at,
    burned_volume,
    description,
    event_status,
    workflow_id,
    workflow_status,
    submission_count,
    attachment_count,
    submitted_at,
    last_workflow_action_at,
    created_at,
    updated_at
)
VALUES
    ('91111111-1111-4111-8111-111111111111', '61111111-1111-4111-8111-111111111111', 'UNIT-ALPHA', 'North Sea Alpha', '71111111-1111-4111-8111-111111111111', 'EQ-ALPHA-FS1', 'Alpha Flare Stack 1', '81111111-1111-4111-8111-111111111111', 'MAINT', 'Scheduled Maintenance', TIMESTAMPTZ '2026-05-10 07:45:00Z', 18.750, 'Draft event prepared for the morning maintenance window.', 'DRAFT', NULL, NULL, 0, 2, NULL, NULL, TIMESTAMPTZ '2026-05-10 07:50:00Z', TIMESTAMPTZ '2026-05-10 08:32:00Z'),
    ('92222222-2222-4222-8222-222222222222', '61111111-1111-4111-8111-111111111111', 'UNIT-ALPHA', 'North Sea Alpha', '72222222-2222-4222-8222-222222222222', 'EQ-ALPHA-CMP1', 'Alpha Compressor 1', '83333333-3333-4333-8333-333333333333', 'UPSET', 'Process Upset', TIMESTAMPTZ '2026-05-11 10:05:00Z', 32.400, 'Submitted event awaiting supervisor review after compressor instability.', 'SUBMITTED', 'a2222222-2222-4222-8222-222222222222', 'SUBMITTED', 1, 0, TIMESTAMPTZ '2026-05-11 10:45:00Z', TIMESTAMPTZ '2026-05-11 10:45:00Z', TIMESTAMPTZ '2026-05-11 10:10:00Z', TIMESTAMPTZ '2026-05-11 10:45:00Z'),
    ('93333333-3333-4333-8333-333333333333', '62222222-2222-4222-8222-222222222222', 'UNIT-BRAVO', 'Campos Bravo', '73333333-3333-4333-8333-333333333333', 'EQ-BRAVO-SEP1', 'Bravo Separator 1', '82222222-2222-4222-8222-222222222222', 'SAFETY', 'Safety Shutdown', TIMESTAMPTZ '2026-05-12 05:30:00Z', 14.250, 'Safety-triggered venting currently under review.', 'UNDER_REVIEW', 'a3333333-3333-4333-8333-333333333333', 'UNDER_REVIEW', 1, 0, TIMESTAMPTZ '2026-05-12 06:00:00Z', TIMESTAMPTZ '2026-05-12 06:40:00Z', TIMESTAMPTZ '2026-05-12 05:35:00Z', TIMESTAMPTZ '2026-05-12 06:40:00Z'),
    ('94444444-4444-4444-8444-444444444444', '61111111-1111-4111-8111-111111111111', 'UNIT-ALPHA', 'North Sea Alpha', '71111111-1111-4111-8111-111111111111', 'EQ-ALPHA-FS1', 'Alpha Flare Stack 1', '81111111-1111-4111-8111-111111111111', 'MAINT', 'Scheduled Maintenance', TIMESTAMPTZ '2026-05-13 11:15:00Z', 41.900, 'Maintenance event sent back for more evidence before approval.', 'SENT_BACK', 'a4444444-4444-4444-8444-444444444444', 'SENT_BACK', 1, 1, TIMESTAMPTZ '2026-05-13 11:45:00Z', TIMESTAMPTZ '2026-05-13 12:40:00Z', TIMESTAMPTZ '2026-05-13 11:20:00Z', TIMESTAMPTZ '2026-05-13 12:55:00Z'),
    ('95555555-5555-4555-8555-555555555555', '62222222-2222-4222-8222-222222222222', 'UNIT-BRAVO', 'Campos Bravo', '73333333-3333-4333-8333-333333333333', 'EQ-BRAVO-SEP1', 'Bravo Separator 1', '84444444-4444-4444-8444-444444444444', 'STARTUP', 'Startup Stabilization', TIMESTAMPTZ '2026-05-14 03:10:00Z', 11.600, 'Startup stabilization event fully approved by management.', 'APPROVED', 'a5555555-5555-4555-8555-555555555555', 'APPROVED', 1, 1, TIMESTAMPTZ '2026-05-14 03:40:00Z', TIMESTAMPTZ '2026-05-14 05:00:00Z', TIMESTAMPTZ '2026-05-14 03:15:00Z', TIMESTAMPTZ '2026-05-14 05:00:00Z'),
    ('96666666-6666-4666-8666-666666666666', '61111111-1111-4111-8111-111111111111', 'UNIT-ALPHA', 'North Sea Alpha', '72222222-2222-4222-8222-222222222222', 'EQ-ALPHA-CMP1', 'Alpha Compressor 1', '83333333-3333-4333-8333-333333333333', 'UPSET', 'Process Upset', TIMESTAMPTZ '2026-05-15 16:20:00Z', 27.300, 'Process upset entry rejected because supporting context was insufficient.', 'REJECTED', 'a6666666-6666-4666-8666-666666666666', 'REJECTED', 1, 0, TIMESTAMPTZ '2026-05-15 16:50:00Z', TIMESTAMPTZ '2026-05-15 18:00:00Z', TIMESTAMPTZ '2026-05-15 16:25:00Z', TIMESTAMPTZ '2026-05-15 18:00:00Z')
ON CONFLICT (event_id) DO UPDATE
SET
    unit_id = EXCLUDED.unit_id,
    unit_code = EXCLUDED.unit_code,
    unit_name = EXCLUDED.unit_name,
    equipment_id = EXCLUDED.equipment_id,
    equipment_code = EXCLUDED.equipment_code,
    equipment_name = EXCLUDED.equipment_name,
    reason_id = EXCLUDED.reason_id,
    reason_code = EXCLUDED.reason_code,
    reason_name = EXCLUDED.reason_name,
    occurred_at = EXCLUDED.occurred_at,
    burned_volume = EXCLUDED.burned_volume,
    description = EXCLUDED.description,
    event_status = EXCLUDED.event_status,
    workflow_id = EXCLUDED.workflow_id,
    workflow_status = EXCLUDED.workflow_status,
    submission_count = EXCLUDED.submission_count,
    attachment_count = EXCLUDED.attachment_count,
    submitted_at = EXCLUDED.submitted_at,
    last_workflow_action_at = EXCLUDED.last_workflow_action_at,
    created_at = EXCLUDED.created_at,
    updated_at = EXCLUDED.updated_at;

INSERT INTO audit.audit_record (
    id,
    source_module,
    action_type,
    aggregate_type,
    aggregate_id,
    actor_user_id,
    actor_display_name,
    actor_email,
    correlation_id,
    payload_json,
    occurred_at,
    recorded_at
)
VALUES
    ('c1000000-0000-4000-8000-000000000001', 'EVENT', 'EVENT_CREATED', 'EVENT', '91111111-1111-4111-8111-111111111111', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-event-created-draft', jsonb_build_object('eventId', '91111111-1111-4111-8111-111111111111'::uuid)::text, TIMESTAMPTZ '2026-05-10 07:50:00Z', TIMESTAMPTZ '2026-05-10 07:50:00Z'),
    ('c1000000-0000-4000-8000-000000000002', 'EVENT', 'EVENT_UPDATED', 'EVENT', '91111111-1111-4111-8111-111111111111', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-event-updated-draft', jsonb_build_object('eventId', '91111111-1111-4111-8111-111111111111'::uuid)::text, TIMESTAMPTZ '2026-05-10 08:15:00Z', TIMESTAMPTZ '2026-05-10 08:15:00Z'),
    ('c1000000-0000-4000-8000-000000000003', 'EVENT', 'ATTACHMENT_REGISTERED', 'ATTACHMENT', 'b1111111-1111-4111-8111-111111111111', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-attachment-draft-v1', jsonb_build_object('eventId', '91111111-1111-4111-8111-111111111111'::uuid, 'attachmentId', 'b1111111-1111-4111-8111-111111111111'::uuid)::text, TIMESTAMPTZ '2026-05-10 08:20:00Z', TIMESTAMPTZ '2026-05-10 08:20:00Z'),
    ('c1000000-0000-4000-8000-000000000004', 'EVENT', 'ATTACHMENT_REGISTERED', 'ATTACHMENT', 'b2222222-2222-4222-8222-222222222222', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-attachment-draft-v2', jsonb_build_object('eventId', '91111111-1111-4111-8111-111111111111'::uuid, 'attachmentId', 'b2222222-2222-4222-8222-222222222222'::uuid)::text, TIMESTAMPTZ '2026-05-10 08:32:00Z', TIMESTAMPTZ '2026-05-10 08:32:00Z'),
    ('c2000000-0000-4000-8000-000000000001', 'EVENT', 'EVENT_CREATED', 'EVENT', '92222222-2222-4222-8222-222222222222', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-event-created-submitted', jsonb_build_object('eventId', '92222222-2222-4222-8222-222222222222'::uuid)::text, TIMESTAMPTZ '2026-05-11 10:10:00Z', TIMESTAMPTZ '2026-05-11 10:10:00Z'),
    ('c2000000-0000-4000-8000-000000000002', 'EVENT', 'EVENT_SUBMITTED', 'EVENT', '92222222-2222-4222-8222-222222222222', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-event-submitted-submitted', jsonb_build_object('eventId', '92222222-2222-4222-8222-222222222222'::uuid)::text, TIMESTAMPTZ '2026-05-11 10:45:00Z', TIMESTAMPTZ '2026-05-11 10:45:00Z'),
    ('c3000000-0000-4000-8000-000000000001', 'EVENT', 'EVENT_CREATED', 'EVENT', '93333333-3333-4333-8333-333333333333', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-event-created-under-review', jsonb_build_object('eventId', '93333333-3333-4333-8333-333333333333'::uuid)::text, TIMESTAMPTZ '2026-05-12 05:35:00Z', TIMESTAMPTZ '2026-05-12 05:35:00Z'),
    ('c3000000-0000-4000-8000-000000000002', 'EVENT', 'EVENT_SUBMITTED', 'EVENT', '93333333-3333-4333-8333-333333333333', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-event-submitted-under-review', jsonb_build_object('eventId', '93333333-3333-4333-8333-333333333333'::uuid)::text, TIMESTAMPTZ '2026-05-12 06:00:00Z', TIMESTAMPTZ '2026-05-12 06:00:00Z'),
    ('c3000000-0000-4000-8000-000000000003', 'WORKFLOW', 'WORKFLOW_REVIEW_STARTED', 'WORKFLOW', 'a3333333-3333-4333-8333-333333333333', '52222222-2222-4222-8222-222222222222', 'Workflow Supervisor', 'supervisor@dataflare.local', 'seed-demo-review-started-under-review', jsonb_build_object('workflowId', 'a3333333-3333-4333-8333-333333333333'::uuid, 'eventId', '93333333-3333-4333-8333-333333333333'::uuid)::text, TIMESTAMPTZ '2026-05-12 06:40:00Z', TIMESTAMPTZ '2026-05-12 06:40:00Z'),
    ('c4000000-0000-4000-8000-000000000001', 'EVENT', 'EVENT_CREATED', 'EVENT', '94444444-4444-4444-8444-444444444444', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-event-created-sent-back', jsonb_build_object('eventId', '94444444-4444-4444-8444-444444444444'::uuid)::text, TIMESTAMPTZ '2026-05-13 11:20:00Z', TIMESTAMPTZ '2026-05-13 11:20:00Z'),
    ('c4000000-0000-4000-8000-000000000002', 'EVENT', 'EVENT_SUBMITTED', 'EVENT', '94444444-4444-4444-8444-444444444444', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-event-submitted-sent-back', jsonb_build_object('eventId', '94444444-4444-4444-8444-444444444444'::uuid)::text, TIMESTAMPTZ '2026-05-13 11:45:00Z', TIMESTAMPTZ '2026-05-13 11:45:00Z'),
    ('c4000000-0000-4000-8000-000000000003', 'WORKFLOW', 'WORKFLOW_REVIEW_STARTED', 'WORKFLOW', 'a4444444-4444-4444-8444-444444444444', '52222222-2222-4222-8222-222222222222', 'Workflow Supervisor', 'supervisor@dataflare.local', 'seed-demo-review-started-sent-back', jsonb_build_object('workflowId', 'a4444444-4444-4444-8444-444444444444'::uuid, 'eventId', '94444444-4444-4444-8444-444444444444'::uuid)::text, TIMESTAMPTZ '2026-05-13 12:10:00Z', TIMESTAMPTZ '2026-05-13 12:10:00Z'),
    ('c4000000-0000-4000-8000-000000000004', 'WORKFLOW', 'WORKFLOW_SENT_BACK', 'WORKFLOW', 'a4444444-4444-4444-8444-444444444444', '52222222-2222-4222-8222-222222222222', 'Workflow Supervisor', 'supervisor@dataflare.local', 'seed-demo-workflow-sent-back', jsonb_build_object('workflowId', 'a4444444-4444-4444-8444-444444444444'::uuid, 'eventId', '94444444-4444-4444-8444-444444444444'::uuid)::text, TIMESTAMPTZ '2026-05-13 12:40:00Z', TIMESTAMPTZ '2026-05-13 12:40:00Z'),
    ('c4000000-0000-4000-8000-000000000005', 'EVENT', 'ATTACHMENT_REGISTERED', 'ATTACHMENT', 'b3333333-3333-4333-8333-333333333333', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-attachment-sent-back', jsonb_build_object('eventId', '94444444-4444-4444-8444-444444444444'::uuid, 'attachmentId', 'b3333333-3333-4333-8333-333333333333'::uuid)::text, TIMESTAMPTZ '2026-05-13 12:55:00Z', TIMESTAMPTZ '2026-05-13 12:55:00Z'),
    ('c5000000-0000-4000-8000-000000000001', 'EVENT', 'EVENT_CREATED', 'EVENT', '95555555-5555-4555-8555-555555555555', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-event-created-approved', jsonb_build_object('eventId', '95555555-5555-4555-8555-555555555555'::uuid)::text, TIMESTAMPTZ '2026-05-14 03:15:00Z', TIMESTAMPTZ '2026-05-14 03:15:00Z'),
    ('c5000000-0000-4000-8000-000000000002', 'EVENT', 'ATTACHMENT_REGISTERED', 'ATTACHMENT', 'b4444444-4444-4444-8444-444444444444', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-attachment-approved', jsonb_build_object('eventId', '95555555-5555-4555-8555-555555555555'::uuid, 'attachmentId', 'b4444444-4444-4444-8444-444444444444'::uuid)::text, TIMESTAMPTZ '2026-05-14 03:25:00Z', TIMESTAMPTZ '2026-05-14 03:25:00Z'),
    ('c5000000-0000-4000-8000-000000000003', 'EVENT', 'EVENT_SUBMITTED', 'EVENT', '95555555-5555-4555-8555-555555555555', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-event-submitted-approved', jsonb_build_object('eventId', '95555555-5555-4555-8555-555555555555'::uuid)::text, TIMESTAMPTZ '2026-05-14 03:40:00Z', TIMESTAMPTZ '2026-05-14 03:40:00Z'),
    ('c5000000-0000-4000-8000-000000000004', 'WORKFLOW', 'WORKFLOW_REVIEW_STARTED', 'WORKFLOW', 'a5555555-5555-4555-8555-555555555555', '52222222-2222-4222-8222-222222222222', 'Workflow Supervisor', 'supervisor@dataflare.local', 'seed-demo-review-started-approved', jsonb_build_object('workflowId', 'a5555555-5555-4555-8555-555555555555'::uuid, 'eventId', '95555555-5555-4555-8555-555555555555'::uuid)::text, TIMESTAMPTZ '2026-05-14 04:10:00Z', TIMESTAMPTZ '2026-05-14 04:10:00Z'),
    ('c5000000-0000-4000-8000-000000000005', 'WORKFLOW', 'WORKFLOW_APPROVED', 'WORKFLOW', 'a5555555-5555-4555-8555-555555555555', '53333333-3333-4333-8333-333333333333', 'Operations Manager', 'manager@dataflare.local', 'seed-demo-workflow-approved', jsonb_build_object('workflowId', 'a5555555-5555-4555-8555-555555555555'::uuid, 'eventId', '95555555-5555-4555-8555-555555555555'::uuid)::text, TIMESTAMPTZ '2026-05-14 05:00:00Z', TIMESTAMPTZ '2026-05-14 05:00:00Z'),
    ('c6000000-0000-4000-8000-000000000001', 'EVENT', 'EVENT_CREATED', 'EVENT', '96666666-6666-4666-8666-666666666666', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-event-created-rejected', jsonb_build_object('eventId', '96666666-6666-4666-8666-666666666666'::uuid)::text, TIMESTAMPTZ '2026-05-15 16:25:00Z', TIMESTAMPTZ '2026-05-15 16:25:00Z'),
    ('c6000000-0000-4000-8000-000000000002', 'EVENT', 'EVENT_SUBMITTED', 'EVENT', '96666666-6666-4666-8666-666666666666', '51111111-1111-4111-8111-111111111111', 'Operations Desk', 'operator@dataflare.local', 'seed-demo-event-submitted-rejected', jsonb_build_object('eventId', '96666666-6666-4666-8666-666666666666'::uuid)::text, TIMESTAMPTZ '2026-05-15 16:50:00Z', TIMESTAMPTZ '2026-05-15 16:50:00Z'),
    ('c6000000-0000-4000-8000-000000000003', 'WORKFLOW', 'WORKFLOW_REVIEW_STARTED', 'WORKFLOW', 'a6666666-6666-4666-8666-666666666666', '52222222-2222-4222-8222-222222222222', 'Workflow Supervisor', 'supervisor@dataflare.local', 'seed-demo-review-started-rejected', jsonb_build_object('workflowId', 'a6666666-6666-4666-8666-666666666666'::uuid, 'eventId', '96666666-6666-4666-8666-666666666666'::uuid)::text, TIMESTAMPTZ '2026-05-15 17:20:00Z', TIMESTAMPTZ '2026-05-15 17:20:00Z'),
    ('c6000000-0000-4000-8000-000000000004', 'WORKFLOW', 'WORKFLOW_REJECTED', 'WORKFLOW', 'a6666666-6666-4666-8666-666666666666', '53333333-3333-4333-8333-333333333333', 'Operations Manager', 'manager@dataflare.local', 'seed-demo-workflow-rejected', jsonb_build_object('workflowId', 'a6666666-6666-4666-8666-666666666666'::uuid, 'eventId', '96666666-6666-4666-8666-666666666666'::uuid)::text, TIMESTAMPTZ '2026-05-15 18:00:00Z', TIMESTAMPTZ '2026-05-15 18:00:00Z')
ON CONFLICT (id) DO UPDATE
SET
    source_module = EXCLUDED.source_module,
    action_type = EXCLUDED.action_type,
    aggregate_type = EXCLUDED.aggregate_type,
    aggregate_id = EXCLUDED.aggregate_id,
    actor_user_id = EXCLUDED.actor_user_id,
    actor_display_name = EXCLUDED.actor_display_name,
    actor_email = EXCLUDED.actor_email,
    correlation_id = EXCLUDED.correlation_id,
    payload_json = EXCLUDED.payload_json,
    occurred_at = EXCLUDED.occurred_at,
    recorded_at = EXCLUDED.recorded_at;