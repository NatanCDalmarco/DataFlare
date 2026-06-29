-- PostgreSQL demo dataset for stakeholder walkthroughs and manual testing.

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

-- Expanded PostgreSQL dataset used for Render demos and richer manual validation.

INSERT INTO identity.user_account (id, email, display_name, password_hash, status, created_at, updated_at)
VALUES
    ('57777777-7777-4777-8777-777777777777', 'operator.night@dataflare.local', 'Night Shift Operator', '$2a$10$zemI5aBlnUaM9Bf.g7VMjOO0VDlt2r8B9Muh8wLoYlgZqXNzTk2He', 'ACTIVE', TIMESTAMPTZ '2026-05-02 07:00:00Z', TIMESTAMPTZ '2026-05-02 07:00:00Z'),
    ('58888888-8888-4888-8888-888888888888', 'operator.offshore@dataflare.local', 'Offshore Operator', '$2a$10$zemI5aBlnUaM9Bf.g7VMjOO0VDlt2r8B9Muh8wLoYlgZqXNzTk2He', 'ACTIVE', TIMESTAMPTZ '2026-05-02 07:10:00Z', TIMESTAMPTZ '2026-05-02 07:10:00Z'),
    ('59999999-9999-4999-8999-999999999999', 'supervisor.regional@dataflare.local', 'Regional Supervisor', '$2a$10$bxO4xXIZDMmwTXLUdTbTVeJlHJkqEhM6dapbzb.F0WcWj77dPi52.', 'ACTIVE', TIMESTAMPTZ '2026-05-02 07:20:00Z', TIMESTAMPTZ '2026-05-02 07:20:00Z'),
    ('5aaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', 'supervisor.onshore@dataflare.local', 'Onshore Supervisor', '$2a$10$bxO4xXIZDMmwTXLUdTbTVeJlHJkqEhM6dapbzb.F0WcWj77dPi52.', 'ACTIVE', TIMESTAMPTZ '2026-05-02 07:30:00Z', TIMESTAMPTZ '2026-05-02 07:30:00Z'),
    ('5bbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb', 'manager.compliance@dataflare.local', 'Compliance Manager', '$2a$10$NuE37YO2pZzyNiX3Nziy0ufJYgfNAbdm39IB1o4BToze6c9ALFK2O', 'ACTIVE', TIMESTAMPTZ '2026-05-02 07:40:00Z', TIMESTAMPTZ '2026-05-02 07:40:00Z'),
    ('5ccccccc-cccc-4ccc-8ccc-cccccccccccc', 'auditor.external@dataflare.local', 'External Auditor', '$2a$10$w/cRVf9MoAB6NiV4DsOqhOC3Ist/wIJFArMXYcDT7zHgE9sQ7Fc7G', 'ACTIVE', TIMESTAMPTZ '2026-05-02 07:50:00Z', TIMESTAMPTZ '2026-05-02 07:50:00Z'),
    ('5ddddddd-dddd-4ddd-8ddd-dddddddddddd', 'auditor.shift@dataflare.local', 'Shift Auditor', '$2a$10$w/cRVf9MoAB6NiV4DsOqhOC3Ist/wIJFArMXYcDT7zHgE9sQ7Fc7G', 'ACTIVE', TIMESTAMPTZ '2026-05-02 08:00:00Z', TIMESTAMPTZ '2026-05-02 08:00:00Z'),
    ('5eeeeeee-eeee-4eee-8eee-eeeeeeeeeeee', 'inactive.operator@dataflare.local', 'Inactive Field Operator', '$2a$10$zemI5aBlnUaM9Bf.g7VMjOO0VDlt2r8B9Muh8wLoYlgZqXNzTk2He', 'INACTIVE', TIMESTAMPTZ '2026-05-02 08:10:00Z', TIMESTAMPTZ '2026-05-02 08:10:00Z')
ON CONFLICT (id) DO UPDATE
SET
    email = EXCLUDED.email,
    display_name = EXCLUDED.display_name,
    password_hash = EXCLUDED.password_hash,
    status = EXCLUDED.status,
    updated_at = EXCLUDED.updated_at;

INSERT INTO identity.user_role (user_id, role_name, granted_at)
VALUES
    ('57777777-7777-4777-8777-777777777777', 'OPERATOR', TIMESTAMPTZ '2026-05-02 07:00:00Z'),
    ('58888888-8888-4888-8888-888888888888', 'OPERATOR', TIMESTAMPTZ '2026-05-02 07:10:00Z'),
    ('59999999-9999-4999-8999-999999999999', 'SUPERVISOR', TIMESTAMPTZ '2026-05-02 07:20:00Z'),
    ('5aaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', 'SUPERVISOR', TIMESTAMPTZ '2026-05-02 07:30:00Z'),
    ('5bbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb', 'MANAGER', TIMESTAMPTZ '2026-05-02 07:40:00Z'),
    ('5ccccccc-cccc-4ccc-8ccc-cccccccccccc', 'AUDITOR', TIMESTAMPTZ '2026-05-02 07:50:00Z'),
    ('5ddddddd-dddd-4ddd-8ddd-dddddddddddd', 'AUDITOR', TIMESTAMPTZ '2026-05-02 08:00:00Z'),
    ('5eeeeeee-eeee-4eee-8eee-eeeeeeeeeeee', 'OPERATOR', TIMESTAMPTZ '2026-05-02 08:10:00Z')
ON CONFLICT (user_id, role_name) DO NOTHING;

INSERT INTO catalog.operational_unit (id, code, name, status, created_at, updated_at)
VALUES
    ('64444444-4444-4444-8444-444444444444', 'UNIT-CHARLIE', 'Santos Charlie', 'ACTIVE', TIMESTAMPTZ '2026-05-02 09:00:00Z', TIMESTAMPTZ '2026-05-02 09:00:00Z'),
    ('65555555-5555-4555-8555-555555555555', 'UNIT-DELTA', 'Pre-Salt Delta FPSO', 'ACTIVE', TIMESTAMPTZ '2026-05-02 09:05:00Z', TIMESTAMPTZ '2026-05-02 09:05:00Z'),
    ('66666666-6666-4666-8666-666666666666', 'UNIT-ECHO', 'West Africa Echo', 'ACTIVE', TIMESTAMPTZ '2026-05-02 09:10:00Z', TIMESTAMPTZ '2026-05-02 09:10:00Z'),
    ('67777777-7777-4777-8777-777777777777', 'UNIT-FOXTROT', 'Training Foxtrot', 'INACTIVE', TIMESTAMPTZ '2026-05-02 09:15:00Z', TIMESTAMPTZ '2026-05-02 09:15:00Z')
ON CONFLICT (id) DO UPDATE
SET
    code = EXCLUDED.code,
    name = EXCLUDED.name,
    status = EXCLUDED.status,
    updated_at = EXCLUDED.updated_at;

INSERT INTO catalog.equipment (id, unit_id, code, name, status, created_at, updated_at)
VALUES
    ('75555555-5555-4555-8555-555555555555', '64444444-4444-4444-8444-444444444444', 'EQ-CHARLIE-FLARE1', 'Charlie Flare Header 1', 'ACTIVE', TIMESTAMPTZ '2026-05-02 09:20:00Z', TIMESTAMPTZ '2026-05-02 09:20:00Z'),
    ('76666666-6666-4666-8666-666666666666', '64444444-4444-4444-8444-444444444444', 'EQ-CHARLIE-VRC1', 'Charlie Vapor Recovery Compressor', 'ACTIVE', TIMESTAMPTZ '2026-05-02 09:25:00Z', TIMESTAMPTZ '2026-05-02 09:25:00Z'),
    ('77777777-7777-4777-8777-777777777777', '65555555-5555-4555-8555-555555555555', 'EQ-DELTA-FLARE1', 'Delta Flare Stack 1', 'ACTIVE', TIMESTAMPTZ '2026-05-02 09:30:00Z', TIMESTAMPTZ '2026-05-02 09:30:00Z'),
    ('78888888-8888-4888-8888-888888888888', '65555555-5555-4555-8555-555555555555', 'EQ-DELTA-REC2', 'Delta Recovery Train 2', 'ACTIVE', TIMESTAMPTZ '2026-05-02 09:35:00Z', TIMESTAMPTZ '2026-05-02 09:35:00Z'),
    ('79999999-9999-4999-8999-999999999999', '66666666-6666-4666-8666-666666666666', 'EQ-ECHO-KOD1', 'Echo Knockout Drum 1', 'ACTIVE', TIMESTAMPTZ '2026-05-02 09:40:00Z', TIMESTAMPTZ '2026-05-02 09:40:00Z'),
    ('7aaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', '66666666-6666-4666-8666-666666666666', 'EQ-ECHO-FLARE2', 'Echo Flare Tip 2', 'ACTIVE', TIMESTAMPTZ '2026-05-02 09:45:00Z', TIMESTAMPTZ '2026-05-02 09:45:00Z'),
    ('7bbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb', '66666666-6666-4666-8666-666666666666', 'EQ-ECHO-COMP2', 'Echo Gas Compressor 2', 'ACTIVE', TIMESTAMPTZ '2026-05-02 09:50:00Z', TIMESTAMPTZ '2026-05-02 09:50:00Z'),
    ('7ccccccc-cccc-4ccc-8ccc-cccccccccccc', '67777777-7777-4777-8777-777777777777', 'EQ-FOXTROT-TEST1', 'Foxtrot Test Burner', 'INACTIVE', TIMESTAMPTZ '2026-05-02 09:55:00Z', TIMESTAMPTZ '2026-05-02 09:55:00Z')
ON CONFLICT (id) DO UPDATE
SET
    unit_id = EXCLUDED.unit_id,
    code = EXCLUDED.code,
    name = EXCLUDED.name,
    status = EXCLUDED.status,
    updated_at = EXCLUDED.updated_at;

INSERT INTO catalog.reason_catalog (id, code, name, description, status, created_at, updated_at)
VALUES
    ('86666666-6666-4666-8666-666666666666', 'POWER', 'Power Recovery Constraint', 'Power recovery or electrical load balancing condition with temporary flaring.', 'ACTIVE', TIMESTAMPTZ '2026-05-02 10:00:00Z', TIMESTAMPTZ '2026-05-02 10:00:00Z'),
    ('87777777-7777-4777-8777-777777777777', 'WEATHER', 'Severe Weather Standby', 'Adverse weather response requiring temporary venting or controlled flaring.', 'ACTIVE', TIMESTAMPTZ '2026-05-02 10:05:00Z', TIMESTAMPTZ '2026-05-02 10:05:00Z'),
    ('88888888-8888-4888-8888-888888888888', 'INTEGRITY', 'Integrity Inspection', 'Inspection, passivation, or integrity verification activity affecting flare routing.', 'ACTIVE', TIMESTAMPTZ '2026-05-02 10:10:00Z', TIMESTAMPTZ '2026-05-02 10:10:00Z'),
    ('89999999-9999-4999-8999-999999999999', 'EMERG', 'Emergency Depressurization', 'Emergency depressurization event triggered to protect personnel or assets.', 'ACTIVE', TIMESTAMPTZ '2026-05-02 10:15:00Z', TIMESTAMPTZ '2026-05-02 10:15:00Z'),
    ('8aaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', 'CALIB', 'Meter Calibration Drift', 'Meter recalibration or sensor validation causing temporary non-routine flaring.', 'ACTIVE', TIMESTAMPTZ '2026-05-02 10:20:00Z', TIMESTAMPTZ '2026-05-02 10:20:00Z'),
    ('8bbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb', 'TRAIN', 'Training Simulation', 'Inactive reason kept for user and catalog filtering demonstrations.', 'INACTIVE', TIMESTAMPTZ '2026-05-02 10:25:00Z', TIMESTAMPTZ '2026-05-02 10:25:00Z')
ON CONFLICT (id) DO UPDATE
SET
    code = EXCLUDED.code,
    name = EXCLUDED.name,
    description = EXCLUDED.description,
    status = EXCLUDED.status,
    updated_at = EXCLUDED.updated_at;

DROP TABLE IF EXISTS demo_seed_extra_events;
CREATE TEMP TABLE demo_seed_extra_events (
    seed_key INTEGER PRIMARY KEY,
    event_id UUID NOT NULL,
    workflow_id UUID,
    unit_id UUID NOT NULL,
    equipment_id UUID NOT NULL,
    reason_id UUID NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    burned_volume NUMERIC(12, 3) NOT NULL,
    description TEXT NOT NULL,
    event_status TEXT NOT NULL,
    created_by_user_id UUID NOT NULL,
    updated_by_user_id UUID NOT NULL,
    submitted_by_user_id UUID,
    review_actor_user_id UUID,
    final_actor_user_id UUID,
    created_at TIMESTAMPTZ NOT NULL,
    submitted_at TIMESTAMPTZ,
    review_started_at TIMESTAMPTZ,
    last_workflow_action_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ NOT NULL,
    submission_count INTEGER NOT NULL,
    submission_note TEXT,
    review_note TEXT,
    final_note TEXT
);

INSERT INTO demo_seed_extra_events (
    seed_key,
    event_id,
    workflow_id,
    unit_id,
    equipment_id,
    reason_id,
    occurred_at,
    burned_volume,
    description,
    event_status,
    created_by_user_id,
    updated_by_user_id,
    submitted_by_user_id,
    review_actor_user_id,
    final_actor_user_id,
    created_at,
    submitted_at,
    review_started_at,
    last_workflow_action_at,
    updated_at,
    submission_count,
    submission_note,
    review_note,
    final_note
)
VALUES
    (7001, '97111111-1111-4711-8711-111111111111', NULL, '64444444-4444-4444-8444-444444444444', '75555555-5555-4555-8555-555555555555', '86666666-6666-4666-8666-666666666666', TIMESTAMPTZ '2026-05-16 04:20:00Z', 9.800, 'Night-shift draft opened during power recovery stabilization.', 'DRAFT', '57777777-7777-4777-8777-777777777777', '57777777-7777-4777-8777-777777777777', NULL, NULL, NULL, TIMESTAMPTZ '2026-05-16 04:25:00Z', NULL, NULL, NULL, TIMESTAMPTZ '2026-05-16 04:40:00Z', 0, NULL, NULL, NULL),
    (7002, '97222222-2222-4722-8722-222222222222', NULL, '64444444-4444-4444-8444-444444444444', '76666666-6666-4666-8666-666666666666', '87777777-7777-4777-8777-777777777777', TIMESTAMPTZ '2026-05-16 14:10:00Z', 21.400, 'Weather standby draft captured before offshore handover.', 'DRAFT', '58888888-8888-4888-8888-888888888888', '58888888-8888-4888-8888-888888888888', NULL, NULL, NULL, TIMESTAMPTZ '2026-05-16 14:12:00Z', NULL, NULL, NULL, TIMESTAMPTZ '2026-05-16 14:22:00Z', 0, NULL, NULL, NULL),
    (7003, '97333333-3333-4733-8733-333333333333', NULL, '65555555-5555-4555-8555-555555555555', '77777777-7777-4777-8777-777777777777', '88888888-8888-4888-8888-888888888888', TIMESTAMPTZ '2026-05-17 09:00:00Z', 13.200, 'Integrity inspection draft recorded before maintenance evidence was uploaded.', 'DRAFT', '51111111-1111-4111-8111-111111111111', '51111111-1111-4111-8111-111111111111', NULL, NULL, NULL, TIMESTAMPTZ '2026-05-17 09:05:00Z', NULL, NULL, NULL, TIMESTAMPTZ '2026-05-17 09:30:00Z', 0, NULL, NULL, NULL),
    (7004, '97444444-4444-4744-8744-444444444444', 'a7111111-1111-4711-8711-111111111111', '65555555-5555-4555-8555-555555555555', '78888888-8888-4888-8888-888888888888', '89999999-9999-4999-8999-999999999999', TIMESTAMPTZ '2026-05-17 23:40:00Z', 47.100, 'Emergency depressurization package submitted after the process train stabilized.', 'SUBMITTED', '57777777-7777-4777-8777-777777777777', '57777777-7777-4777-8777-777777777777', '57777777-7777-4777-8777-777777777777', NULL, NULL, TIMESTAMPTZ '2026-05-17 23:45:00Z', TIMESTAMPTZ '2026-05-18 00:20:00Z', NULL, TIMESTAMPTZ '2026-05-18 00:20:00Z', TIMESTAMPTZ '2026-05-18 00:20:00Z', 1, 'Submitted after emergency depressurization was stabilized onboard.', NULL, NULL),
    (7005, '97555555-5555-4755-8755-555555555555', 'a7222222-2222-4722-8722-222222222222', '66666666-6666-4666-8666-666666666666', '79999999-9999-4999-8999-999999999999', '8aaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', TIMESTAMPTZ '2026-05-18 06:10:00Z', 6.800, 'Meter calibration drift case submitted after instrumentation verification.', 'SUBMITTED', '58888888-8888-4888-8888-888888888888', '58888888-8888-4888-8888-888888888888', '58888888-8888-4888-8888-888888888888', NULL, NULL, TIMESTAMPTZ '2026-05-18 06:14:00Z', TIMESTAMPTZ '2026-05-18 06:42:00Z', NULL, TIMESTAMPTZ '2026-05-18 06:42:00Z', TIMESTAMPTZ '2026-05-18 06:42:00Z', 1, 'Submitted after instrumentation and calibration logs were consolidated.', NULL, NULL),
    (7006, '97666666-6666-4766-8766-666666666666', 'a7333333-3333-4733-8733-333333333333', '61111111-1111-4111-8111-111111111111', '71111111-1111-4111-8111-111111111111', '86666666-6666-4666-8666-666666666666', TIMESTAMPTZ '2026-05-18 19:00:00Z', 15.500, 'Power recovery event submitted with updated flare balance information.', 'SUBMITTED', '51111111-1111-4111-8111-111111111111', '51111111-1111-4111-8111-111111111111', '51111111-1111-4111-8111-111111111111', NULL, NULL, TIMESTAMPTZ '2026-05-18 19:05:00Z', TIMESTAMPTZ '2026-05-18 19:38:00Z', NULL, TIMESTAMPTZ '2026-05-18 19:38:00Z', TIMESTAMPTZ '2026-05-18 19:38:00Z', 1, 'Submitted once the flare balance sheet was reconciled with operations.', NULL, NULL),
    (7007, '97777777-7777-4777-8777-777777777777', 'a7444444-4444-4744-8744-444444444444', '66666666-6666-4666-8666-666666666666', '7aaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', '82222222-2222-4222-8222-222222222222', TIMESTAMPTZ '2026-05-19 02:05:00Z', 28.300, 'Safety shutdown case is under regional review pending timeline confirmation.', 'UNDER_REVIEW', '57777777-7777-4777-8777-777777777777', '59999999-9999-4999-8999-999999999999', '57777777-7777-4777-8777-777777777777', '59999999-9999-4999-8999-999999999999', NULL, TIMESTAMPTZ '2026-05-19 02:08:00Z', TIMESTAMPTZ '2026-05-19 02:30:00Z', TIMESTAMPTZ '2026-05-19 03:10:00Z', TIMESTAMPTZ '2026-05-19 03:10:00Z', TIMESTAMPTZ '2026-05-19 03:10:00Z', 1, 'Submitted after safety flare header pressure relief sequence.', 'Regional review started to cross-check shutdown chronology.', NULL),
    (7008, '97888888-8888-4788-8788-888888888888', 'a7555555-5555-4755-8755-555555555555', '62222222-2222-4222-8222-222222222222', '73333333-3333-4333-8333-333333333333', '88888888-8888-4888-8888-888888888888', TIMESTAMPTZ '2026-05-19 11:00:00Z', 18.900, 'Integrity inspection case is under supervisor review with Bravo operations.', 'UNDER_REVIEW', '58888888-8888-4888-8888-888888888888', '52222222-2222-4222-8222-222222222222', '58888888-8888-4888-8888-888888888888', '52222222-2222-4222-8222-222222222222', NULL, TIMESTAMPTZ '2026-05-19 11:05:00Z', TIMESTAMPTZ '2026-05-19 11:25:00Z', TIMESTAMPTZ '2026-05-19 12:00:00Z', TIMESTAMPTZ '2026-05-19 12:00:00Z', TIMESTAMPTZ '2026-05-19 12:00:00Z', 1, 'Submitted after the integrity inspection pack was issued.', 'Supervisor review started to verify the inspection hold points.', NULL),
    (7009, '97999999-9999-4799-8799-999999999999', 'a7666666-6666-4766-8766-666666666666', '65555555-5555-4555-8555-555555555555', '77777777-7777-4777-8777-777777777777', '83333333-3333-4333-8333-333333333333', TIMESTAMPTZ '2026-05-19 17:35:00Z', 35.700, 'Process upset package is being reviewed by the onshore workflow desk.', 'UNDER_REVIEW', '51111111-1111-4111-8111-111111111111', '5aaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', '51111111-1111-4111-8111-111111111111', '5aaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', NULL, TIMESTAMPTZ '2026-05-19 17:40:00Z', TIMESTAMPTZ '2026-05-19 18:12:00Z', TIMESTAMPTZ '2026-05-19 18:55:00Z', TIMESTAMPTZ '2026-05-19 18:55:00Z', TIMESTAMPTZ '2026-05-19 18:55:00Z', 1, 'Submitted after flare routing and upset context were consolidated.', 'Onshore review started to validate process upset context and emissions impact.', NULL),
    (7010, '97aaaaaa-aaaa-47aa-87aa-aaaaaaaaaaaa', 'a7777777-7777-4777-8777-777777777777', '64444444-4444-4444-8444-444444444444', '75555555-5555-4555-8555-555555555555', '81111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-20 07:45:00Z', 24.600, 'Maintenance case was sent back after review requested clearer evidence.', 'SENT_BACK', '57777777-7777-4777-8777-777777777777', '59999999-9999-4999-8999-999999999999', '57777777-7777-4777-8777-777777777777', '59999999-9999-4999-8999-999999999999', '59999999-9999-4999-8999-999999999999', TIMESTAMPTZ '2026-05-20 07:50:00Z', TIMESTAMPTZ '2026-05-20 08:15:00Z', TIMESTAMPTZ '2026-05-20 09:00:00Z', TIMESTAMPTZ '2026-05-20 09:40:00Z', TIMESTAMPTZ '2026-05-20 09:40:00Z', 1, 'Submitted with the first maintenance evidence bundle.', 'Regional review started before requesting a more explicit maintenance timeline.', 'Add the latest maintenance worksheet and clarify the ignition timeline.'),
    (7011, '97bbbbbb-bbbb-47bb-87bb-bbbbbbbbbbbb', 'a7888888-8888-4788-8788-888888888888', '66666666-6666-4666-8666-666666666666', '7bbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb', '87777777-7777-4777-8777-777777777777', TIMESTAMPTZ '2026-05-20 16:05:00Z', 31.200, 'Weather response package was sent back for a fuller offshore justification.', 'SENT_BACK', '58888888-8888-4888-8888-888888888888', '5aaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', '58888888-8888-4888-8888-888888888888', '5aaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', '5aaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', TIMESTAMPTZ '2026-05-20 16:10:00Z', TIMESTAMPTZ '2026-05-20 16:48:00Z', TIMESTAMPTZ '2026-05-20 17:20:00Z', TIMESTAMPTZ '2026-05-20 17:50:00Z', TIMESTAMPTZ '2026-05-20 17:50:00Z', 1, 'Submitted after offshore weather standby procedures were activated.', 'Onshore review started to verify weather conditions and control responses.', 'Clarify the weather trigger thresholds and attach the latest standby log.'),
    (7012, '97cccccc-cccc-47cc-87cc-cccccccccccc', 'a7999999-9999-4799-8799-999999999999', '61111111-1111-4111-8111-111111111111', '72222222-2222-4222-8222-222222222222', '86666666-6666-4666-8666-666666666666', TIMESTAMPTZ '2026-05-21 05:05:00Z', 12.400, 'Power recovery event was approved after supervisor and manager validation.', 'APPROVED', '51111111-1111-4111-8111-111111111111', '53333333-3333-4333-8333-333333333333', '51111111-1111-4111-8111-111111111111', '52222222-2222-4222-8222-222222222222', '53333333-3333-4333-8333-333333333333', TIMESTAMPTZ '2026-05-21 05:10:00Z', TIMESTAMPTZ '2026-05-21 05:35:00Z', TIMESTAMPTZ '2026-05-21 06:05:00Z', TIMESTAMPTZ '2026-05-21 06:40:00Z', TIMESTAMPTZ '2026-05-21 06:40:00Z', 1, 'Submitted after power constraint telemetry was confirmed.', 'Supervisor review started to confirm flare load balancing assumptions.', 'Approved after checking telemetry, operator notes, and power restoration sequence.'),
    (7013, '97dddddd-dddd-47dd-87dd-dddddddddddd', 'a7aaaaaa-aaaa-47aa-87aa-aaaaaaaaaaaa', '65555555-5555-4555-8555-555555555555', '78888888-8888-4888-8888-888888888888', '84444444-4444-4444-8444-444444444444', TIMESTAMPTZ '2026-05-21 12:40:00Z', 17.900, 'Startup stabilization package was approved after cross-functional review.', 'APPROVED', '57777777-7777-4777-8777-777777777777', '5bbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb', '57777777-7777-4777-8777-777777777777', '59999999-9999-4999-8999-999999999999', '5bbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb', TIMESTAMPTZ '2026-05-21 12:45:00Z', TIMESTAMPTZ '2026-05-21 13:10:00Z', TIMESTAMPTZ '2026-05-21 13:42:00Z', TIMESTAMPTZ '2026-05-21 14:20:00Z', TIMESTAMPTZ '2026-05-21 14:20:00Z', 1, 'Submitted with startup stabilization summary and operator narrative.', 'Regional review started to verify startup stabilization and flare usage context.', 'Approved after compliance review of startup readiness evidence and operations notes.'),
    (7014, '97eeeeee-eeee-47ee-87ee-eeeeeeeeeeee', 'a7bbbbbb-bbbb-47bb-87bb-bbbbbbbbbbbb', '64444444-4444-4444-8444-444444444444', '76666666-6666-4666-8666-666666666666', '83333333-3333-4333-8333-333333333333', TIMESTAMPTZ '2026-05-21 20:30:00Z', 38.600, 'Process upset package was rejected after final review found missing context.', 'REJECTED', '58888888-8888-4888-8888-888888888888', '5bbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb', '58888888-8888-4888-8888-888888888888', '5aaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', '5bbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb', TIMESTAMPTZ '2026-05-21 20:34:00Z', TIMESTAMPTZ '2026-05-21 21:05:00Z', TIMESTAMPTZ '2026-05-21 21:34:00Z', TIMESTAMPTZ '2026-05-21 22:10:00Z', TIMESTAMPTZ '2026-05-21 22:10:00Z', 1, 'Submitted after process upset evidence was consolidated offshore.', 'Onshore review started to verify upset chronology and mitigations.', 'Rejected because the causal narrative and supporting evidence remained incomplete.');

DROP TABLE IF EXISTS demo_seed_extra_attachments;
CREATE TEMP TABLE demo_seed_extra_attachments (
    attachment_id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    file_name TEXT NOT NULL,
    file_extension TEXT NOT NULL,
    content_type TEXT NOT NULL,
    size_bytes BIGINT NOT NULL,
    version_number INTEGER NOT NULL,
    uploaded_by_user_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

INSERT INTO demo_seed_extra_attachments (attachment_id, event_id, file_name, file_extension, content_type, size_bytes, version_number, uploaded_by_user_id, created_at)
VALUES
    ('b5111111-1111-4111-8111-111111111111', '97111111-1111-4711-8711-111111111111', 'power-recovery-checklist.xlsx', 'xlsx', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', 85432, 1, '57777777-7777-4777-8777-777777777777', TIMESTAMPTZ '2026-05-16 04:36:00Z'),
    ('b5222222-2222-4222-8222-222222222222', '97444444-4444-4744-8744-444444444444', 'emergency-depressurization-log.pdf', 'pdf', 'application/pdf', 214008, 1, '57777777-7777-4777-8777-777777777777', TIMESTAMPTZ '2026-05-18 00:05:00Z'),
    ('b5333333-3333-4333-8333-333333333333', '97666666-6666-4766-8766-666666666666', 'flare-balance-sheet.csv', 'csv', 'text/csv', 12784, 1, '51111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-18 19:18:00Z'),
    ('b5444444-4444-4444-8444-444444444444', '97777777-7777-4777-8777-777777777777', 'shutdown-chronology.pdf', 'pdf', 'application/pdf', 194226, 1, '57777777-7777-4777-8777-777777777777', TIMESTAMPTZ '2026-05-19 02:22:00Z'),
    ('b5555555-5555-4555-8555-555555555555', '97aaaaaa-aaaa-47aa-87aa-aaaaaaaaaaaa', 'maintenance-evidence-photo.jpg', 'jpg', 'image/jpeg', 182210, 1, '57777777-7777-4777-8777-777777777777', TIMESTAMPTZ '2026-05-20 08:05:00Z'),
    ('b5666666-6666-4666-8666-666666666666', '97aaaaaa-aaaa-47aa-87aa-aaaaaaaaaaaa', 'maintenance-evidence-photo.jpg', 'jpg', 'image/jpeg', 196444, 2, '57777777-7777-4777-8777-777777777777', TIMESTAMPTZ '2026-05-20 08:58:00Z'),
    ('b5777777-7777-4777-8777-777777777777', '97cccccc-cccc-47cc-87cc-cccccccccccc', 'power-constraint-trend.png', 'png', 'image/png', 145220, 1, '51111111-1111-4111-8111-111111111111', TIMESTAMPTZ '2026-05-21 05:28:00Z'),
    ('b5888888-8888-4888-8888-888888888888', '97dddddd-dddd-47dd-87dd-dddddddddddd', 'startup-readiness-pack.pdf', 'pdf', 'application/pdf', 265114, 1, '57777777-7777-4777-8777-777777777777', TIMESTAMPTZ '2026-05-21 13:02:00Z');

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
SELECT
    event_id,
    unit_id,
    equipment_id,
    reason_id,
    occurred_at,
    burned_volume,
    description,
    event_status,
    created_by_user_id,
    updated_by_user_id,
    submitted_by_user_id,
    submitted_at,
    created_at,
    updated_at
FROM demo_seed_extra_events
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
SELECT
    attachment_id,
    event_id,
    file_name,
    file_name,
    file_extension,
    content_type,
    size_bytes,
    version_number,
    'events/' || event_id::text || '/attachments/' || attachment_id::text || '/v' || version_number::text || '/' || file_name,
    uploaded_by_user_id,
    created_at
FROM demo_seed_extra_attachments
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
SELECT
    workflow_id,
    event_id,
    event_status,
    submission_count,
    last_workflow_action_at,
    submitted_at,
    last_workflow_action_at
FROM demo_seed_extra_events
WHERE workflow_id IS NOT NULL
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
SELECT
    ('d' || LPAD(seed_key::text, 4, '0') || '000-0000-4000-8000-000000000001')::uuid,
    workflow_id,
    event_id,
    'SUBMITTED',
    NULL,
    'SUBMITTED',
    submitted_by_user_id,
    actor.display_name,
    actor.email,
    submission_note,
    submitted_at
FROM demo_seed_extra_events seed
JOIN identity.user_account actor ON actor.id = seed.submitted_by_user_id
WHERE workflow_id IS NOT NULL
UNION ALL
SELECT
    ('d' || LPAD(seed_key::text, 4, '0') || '000-0000-4000-8000-000000000002')::uuid,
    workflow_id,
    event_id,
    'REVIEW_STARTED',
    'SUBMITTED',
    'UNDER_REVIEW',
    review_actor_user_id,
    actor.display_name,
    actor.email,
    review_note,
    review_started_at
FROM demo_seed_extra_events seed
JOIN identity.user_account actor ON actor.id = seed.review_actor_user_id
WHERE review_actor_user_id IS NOT NULL
UNION ALL
SELECT
    ('d' || LPAD(seed_key::text, 4, '0') || '000-0000-4000-8000-000000000003')::uuid,
    workflow_id,
    event_id,
    event_status,
    'UNDER_REVIEW',
    event_status,
    final_actor_user_id,
    actor.display_name,
    actor.email,
    final_note,
    last_workflow_action_at
FROM demo_seed_extra_events seed
JOIN identity.user_account actor ON actor.id = seed.final_actor_user_id
WHERE event_status IN ('SENT_BACK', 'APPROVED', 'REJECTED')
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
SELECT
    seed.event_id,
    seed.unit_id,
    unit.code,
    unit.name,
    seed.equipment_id,
    equipment.code,
    equipment.name,
    seed.reason_id,
    reason.code,
    reason.name,
    seed.occurred_at,
    seed.burned_volume,
    seed.description,
    seed.event_status,
    seed.workflow_id,
    CASE WHEN seed.workflow_id IS NULL THEN NULL ELSE seed.event_status END,
    seed.submission_count,
    COALESCE(attachment_counts.attachment_count, 0),
    seed.submitted_at,
    seed.last_workflow_action_at,
    seed.created_at,
    seed.updated_at
FROM demo_seed_extra_events seed
JOIN catalog.operational_unit unit ON unit.id = seed.unit_id
JOIN catalog.equipment equipment ON equipment.id = seed.equipment_id
JOIN catalog.reason_catalog reason ON reason.id = seed.reason_id
LEFT JOIN (
    SELECT event_id, COUNT(*)::integer AS attachment_count
    FROM event.event_attachment
    GROUP BY event_id
) attachment_counts ON attachment_counts.event_id = seed.event_id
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
SELECT
    ('c' || LPAD(seed_key::text, 4, '0') || '000-0000-4000-8000-000000000001')::uuid,
    'EVENT',
    'EVENT_CREATED',
    'EVENT',
    seed.event_id,
    seed.created_by_user_id,
    actor.display_name,
    actor.email,
    'seed-extra-event-created-' || seed_key::text,
    jsonb_build_object('eventId', seed.event_id)::text,
    seed.created_at,
    seed.created_at
FROM demo_seed_extra_events seed
JOIN identity.user_account actor ON actor.id = seed.created_by_user_id
UNION ALL
SELECT
    ('c' || LPAD(seed_key::text, 4, '0') || '000-0000-4000-8000-000000000002')::uuid,
    'EVENT',
    'EVENT_SUBMITTED',
    'EVENT',
    seed.event_id,
    seed.submitted_by_user_id,
    actor.display_name,
    actor.email,
    'seed-extra-event-submitted-' || seed_key::text,
    jsonb_build_object('eventId', seed.event_id)::text,
    seed.submitted_at,
    seed.submitted_at
FROM demo_seed_extra_events seed
JOIN identity.user_account actor ON actor.id = seed.submitted_by_user_id
WHERE submitted_by_user_id IS NOT NULL
UNION ALL
SELECT
    ('c' || LPAD(seed_key::text, 4, '0') || '000-0000-4000-8000-000000000003')::uuid,
    'WORKFLOW',
    'WORKFLOW_REVIEW_STARTED',
    'WORKFLOW',
    seed.workflow_id,
    seed.review_actor_user_id,
    actor.display_name,
    actor.email,
    'seed-extra-review-started-' || seed_key::text,
    jsonb_build_object('workflowId', seed.workflow_id, 'eventId', seed.event_id)::text,
    seed.review_started_at,
    seed.review_started_at
FROM demo_seed_extra_events seed
JOIN identity.user_account actor ON actor.id = seed.review_actor_user_id
WHERE review_actor_user_id IS NOT NULL
UNION ALL
SELECT
    ('c' || LPAD(seed_key::text, 4, '0') || '000-0000-4000-8000-000000000004')::uuid,
    'WORKFLOW',
    CASE event_status
        WHEN 'SENT_BACK' THEN 'WORKFLOW_SENT_BACK'
        WHEN 'APPROVED' THEN 'WORKFLOW_APPROVED'
        WHEN 'REJECTED' THEN 'WORKFLOW_REJECTED'
    END,
    'WORKFLOW',
    seed.workflow_id,
    seed.final_actor_user_id,
    actor.display_name,
    actor.email,
    'seed-extra-final-workflow-' || seed_key::text,
    jsonb_build_object('workflowId', seed.workflow_id, 'eventId', seed.event_id)::text,
    seed.last_workflow_action_at,
    seed.last_workflow_action_at
FROM demo_seed_extra_events seed
JOIN identity.user_account actor ON actor.id = seed.final_actor_user_id
WHERE event_status IN ('SENT_BACK', 'APPROVED', 'REJECTED')
UNION ALL
SELECT
    ('e' || LPAD(seed.seed_key::text, 4, '0') || LPAD(attachment.version_number::text, 3, '0') || '-0000-4000-8000-000000000001')::uuid,
    'EVENT',
    'ATTACHMENT_REGISTERED',
    'ATTACHMENT',
    attachment.attachment_id,
    attachment.uploaded_by_user_id,
    actor.display_name,
    actor.email,
    'seed-extra-attachment-' || seed.seed_key::text || '-v' || attachment.version_number::text,
    jsonb_build_object('eventId', attachment.event_id, 'attachmentId', attachment.attachment_id)::text,
    attachment.created_at,
    attachment.created_at
FROM demo_seed_extra_attachments attachment
JOIN demo_seed_extra_events seed ON seed.event_id = attachment.event_id
JOIN identity.user_account actor ON actor.id = attachment.uploaded_by_user_id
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

DROP TABLE IF EXISTS demo_seed_extra_attachments;
DROP TABLE IF EXISTS demo_seed_extra_events;