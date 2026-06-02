-- Password hashes are seeded at runtime via UserAccountSeeder (BCrypt for demo1234).

INSERT INTO field_notes (
    id, client_id, title, raw_text, summary, category, priority,
    location_label, sync_state, processing_status, ai_structured, captured_at, created_at, updated_at
) VALUES (
    'a1111111-1111-1111-1111-111111111111',
    'seed-note-001',
    'Pump room seal leak',
    'Observed active leak at pump seal. Action: replace gasket before next shift.',
    'Active seal leak requires immediate gasket replacement.',
    'INSPECTION',
    'URGENT',
    'Pump House B2',
    'SYNCED',
    'COMPLETED',
    TRUE,
    NOW() - INTERVAL '2 days',
    NOW() - INTERVAL '2 days',
    NOW() - INTERVAL '2 days'
);

INSERT INTO note_action_items (note_id, action_item) VALUES
    ('a1111111-1111-1111-1111-111111111111', 'Replace pump seal gasket'),
    ('a1111111-1111-1111-1111-111111111111', 'Schedule 30-minute downtime window');
