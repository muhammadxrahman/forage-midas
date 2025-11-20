package com.jpmc.midascore.entity;

import jakarta.persistence.*;
import org.h2.engine.User;

@Entity
public class TransactionRecord {

    @Id
    @GeneratedValue
    private long id;

    @ManyToOne
    private UserRecord sender;

    @ManyToOne
    private UserRecord receiver;

    @Column(nullable = false)
    private float amount;

    @Column(nullable = false)
    private float incentive;

    protected TransactionRecord() {

    }


    public TransactionRecord(UserRecord sender, UserRecord receiver, float amount, float incentive) {
        this.sender = sender;
        this.receiver = receiver;
        this.amount = amount;
        this.incentive =  incentive;
    }

    public Long getId() {
        return id;
    }

    public UserRecord getSender() {
        return sender;
    }

    public UserRecord getReceiver() {
        return receiver;
    }

    public float getAmount() {
        return amount;
    }

    public float getIncentive() {
        return incentive;
    }

    @Override
    public String toString() {
        return String.format("Transaction[id=%d, sender='%s', recipient='%s', amount='%f', incentive='%f']",
                id, sender.getName(), receiver.getName(), amount, incentive);
    }
}
