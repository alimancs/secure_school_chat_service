CREATE SCHEMA IF NOT EXISTS schoolclass;
CREATE SCHEMA IF NOT EXISTS classmembership;
CREATE SCHEMA IF NOT EXISTS guardianlink;

CREATE TABLE schoolclass.schoolclasses (
    id uuid PRIMARY KEY,
    name varchar(255) NOT NULL,
    term varchar(255),
    active boolean NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE classmembership.classmemberships (
    id uuid PRIMARY KEY,
    class_id uuid NOT NULL REFERENCES schoolclass.schoolclasses(id),
    user_id uuid NOT NULL REFERENCES account.accounts(id),
    role varchar(255) NOT NULL CHECK (role IN ('TEACHER', 'STUDENT')),
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_classmemberships_class_user UNIQUE (class_id, user_id)
);

CREATE INDEX ix_classmemberships_user_id
    ON classmembership.classmemberships (user_id);

CREATE TABLE guardianlink.guardianlinks (
    id uuid PRIMARY KEY,
    parent_id uuid NOT NULL REFERENCES account.accounts(id),
    student_id uuid NOT NULL REFERENCES account.accounts(id),
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_guardianlinks_parent_student UNIQUE (parent_id, student_id)
);

CREATE INDEX ix_guardianlinks_student_id
    ON guardianlink.guardianlinks (student_id);

ALTER TABLE conversation.conversations
    ADD COLUMN direct_key varchar(80);

WITH direct_pairs AS (
    SELECT cp.conversation_id,
           array_agg(DISTINCT cp.user_id::text ORDER BY cp.user_id::text) AS user_ids
    FROM conversationparticipant.conversationparticipants cp
    JOIN conversation.conversations c ON c.id = cp.conversation_id
    WHERE c.type = 0
    GROUP BY cp.conversation_id
    HAVING count(DISTINCT cp.user_id) = 2
), ranked_pairs AS (
    SELECT conversation_id,
           user_ids,
           row_number() OVER (PARTITION BY user_ids ORDER BY conversation_id) AS pair_rank
    FROM direct_pairs
)
UPDATE conversation.conversations c
SET direct_key = ranked_pairs.user_ids[1] || ':' || ranked_pairs.user_ids[2]
FROM ranked_pairs
WHERE c.id = ranked_pairs.conversation_id
  AND ranked_pairs.pair_rank = 1;

CREATE UNIQUE INDEX uq_conversations_direct_key
    ON conversation.conversations (direct_key)
    WHERE direct_key IS NOT NULL;

DELETE FROM userrole.userroles older
USING userrole.userroles newer
WHERE older.user_id = newer.user_id
  AND older.role_id = newer.role_id
  AND older.id < newer.id;

ALTER TABLE userrole.userroles
    ADD CONSTRAINT uq_userroles_user_role UNIQUE (user_id, role_id);
