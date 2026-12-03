ALTER TABLE conversation.conversations
    ADD COLUMN archived_at timestamptz;

ALTER TABLE message.messages
    ADD COLUMN idempotency_key varchar(128),
    ADD COLUMN deleted_at timestamptz,
    ADD COLUMN reply_to_id uuid;

ALTER TABLE message.messages
    ADD CONSTRAINT fk_messages_reply_to
    FOREIGN KEY (reply_to_id) REFERENCES message.messages(id);

CREATE UNIQUE INDEX uq_messages_idempotency
    ON message.messages (conversation_id, sender_id, idempotency_key)
    WHERE idempotency_key IS NOT NULL;

ALTER TABLE messageattachment.messageattachments
    ALTER COLUMN message_id DROP NOT NULL,
    ADD COLUMN uploader_id uuid,
    ADD COLUMN media_type varchar(255) NOT NULL DEFAULT 'application/octet-stream',
    ADD COLUMN sha256 varchar(64),
    ADD COLUMN status varchar(32) NOT NULL DEFAULT 'ATTACHED',
    ADD COLUMN created_at timestamptz NOT NULL DEFAULT now();

ALTER TABLE messagereceipt.messagereceipts
    ALTER COLUMN status TYPE varchar(32)
    USING CASE status::text
        WHEN '0' THEN 'SENT'
        WHEN '1' THEN 'DELIVERED'
        WHEN '2' THEN 'READ'
        ELSE status::text
    END,
    ALTER COLUMN status SET DEFAULT 'SENT';

UPDATE messageattachment.messageattachments attachment
SET uploader_id = message.sender_id
FROM message.messages message
WHERE attachment.message_id = message.id
  AND attachment.uploader_id IS NULL;

ALTER TABLE messageattachment.messageattachments
    ALTER COLUMN uploader_id SET NOT NULL,
    ADD CONSTRAINT fk_messageattachments_uploader
        FOREIGN KEY (uploader_id) REFERENCES account.accounts(id);
