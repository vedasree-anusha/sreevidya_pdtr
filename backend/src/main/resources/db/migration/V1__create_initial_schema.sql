CREATE TABLE IF NOT EXISTS app_user (
    id UUID PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE college_profile (
    id BIGSERIAL PRIMARY KEY,
    college_name VARCHAR(200) NOT NULL,
    tagline VARCHAR(300),
    description TEXT,
    address TEXT,
    phone VARCHAR(30),
    email VARCHAR(150),
    principal_name VARCHAR(150),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS academic_streams (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    display_order INTEGER NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS event_outbox (
    id UUID PRIMARY KEY,
    event_type VARCHAR(120) NOT NULL,
    aggregate_type VARCHAR(120) NOT NULL,
    aggregate_id UUID NOT NULL,
    event_version INTEGER NOT NULL DEFAULT 1,
    payload JSONB NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    published_at TIMESTAMPTZ
);

CREATE TABLE faculty_profiles (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    designation VARCHAR(100),
    qualification VARCHAR(200),
    subjects TEXT,
    biography TEXT,
    photo_url TEXT,
    display_order INTEGER NOT NULL DEFAULT 0,
    published BOOLEAN NOT NULL DEFAULT FALSE
);


CREATE TABLE announcements (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(250) NOT NULL,
    description TEXT,
    published_on DATE NOT NULL DEFAULT CURRENT_DATE,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE admission_enquiries (
    id BIGSERIAL PRIMARY KEY,
    student_name VARCHAR(150) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    email VARCHAR(150),
    interested_stream VARCHAR(100),
    message TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'NEW',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Initial college profile. Replace contact details with verified information.
INSERT INTO college_profile (
    college_name, tagline, description, address,
    phone, email, principal_name
) VALUES (
    'SreeVidya Junior College',
    'Building Knowledge. Shaping Futures.',
    'Welcome to SreeVidya Junior College.',
    'Proddatur, Kadapa District, Andhra Pradesh',
    '9642940891',
    'sreevidya.pdtr@gmail.com',
    'K. O. V. Ramana Rao'
);

-- Example streams only. Confirm the actual groups offered before publishing.
INSERT INTO academic_streams (name, description, display_order)
VALUES
    ('MPC', 'Mathematics, Physics and Chemistry', 1),
    ('BiPC', 'Biology, Physics and Chemistry', 2),
    ('CEC', 'Civics, Economics and Commerce', 3),
    ('MEC', 'Mathematics, Economics and Commerce', 4);



CREATE INDEX IF NOT EXISTS idx_event_outbox_pending
    ON event_outbox (created_at)
    WHERE status = 'PENDING';
