package com.flexisaf.secure_school_chat.model;

import com.flexisaf.secure_school_chat.type.ReceiptStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="messagereceipts", schema="messagereceipt")
public class MessageReceipt {
    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;

    @Column(nullable=true)
    private Instant deliveredAt;

    @Column(nullable=true)
    private Instant readAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private ReceiptStatus status = ReceiptStatus.SENT;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="recipient_id", nullable=false, updatable=false)
    private Account recipient;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="message_id", nullable=false, updatable=false)
    private Message message;

    protected MessageReceipt(){};
    public MessageReceipt(Account recipient, Message message) {
        this.recipient=recipient;
        this.message=message;
    }

    public UUID getId() {
        return this.id;
    }

    public Instant getDeliveredAt() {
        return this.deliveredAt;
    }
    public void setDeliveredAt(Instant newDeliveredAt) {
        this.deliveredAt=newDeliveredAt;
    }

    public Instant getReadAt() {
        return this.readAt;
    }
    public void setReadAt(Instant newReadAt) {
        this.readAt=newReadAt;
    }

    public ReceiptStatus getStatus() {
        return status;
    }
    public void setStatus(ReceiptStatus newStatus) {
        this.status=newStatus;
    }

    public Account getRecipient() {
        return recipient;
    }

    public Message getMessage() {
        return message;
    }
}