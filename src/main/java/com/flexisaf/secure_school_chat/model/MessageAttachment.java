package com.flexisaf.secure_school_chat.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name="messageattachments", schema="messageattachment")
public class MessageAttachment {
    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="message_id", nullable=false, updatable=false)
    private Message message;
    
    @Column(nullable=false)
    private String name;

    @Column(nullable=false)
    private String url;

    @Column(nullable=false)
    private Integer size;

    protected MessageAttachment(){};
    public MessageAttachment(Message message, String name, String url, Integer size) {
        this.message=message;
        this.name=name;
        this.url=url;
        this.size=size;
    }

    public UUID getId() {
        return this.id;
    }

    public Message getMessage() {
        return this.message;
    }

    public String getName() {
        return this.name;
    }

    public String getUrl() {
        return this.url;
    }

    public Integer getSize() {
        return this.size;
    }
}