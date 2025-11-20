package com.jpmc.midascore.component;

import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.service.IncentiveService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


@Component
public class KafkaConsumer {
    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumer.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRecordRepository transactionRepository;

    @Autowired
    private IncentiveService incentiveService;

    @KafkaListener(topics = "${general.kafka-topic}")
    public void listen(Transaction transaction) {
        logger.info("Received: {}", transaction);

        UserRecord sender = userRepository.findById(transaction.getSenderId());
        UserRecord receiver = userRepository.findById(transaction.getRecipientId());

        processTransaction(transaction, sender, receiver);

//        UserRecord waldorf = userRepository.findByName("waldorf");
        UserRecord wilbur = userRepository.findByName("wilbur");
        if (wilbur != null) {
            logger.info("Wilbur's balance: {}", wilbur.getBalance());
        }
    }

    // helpers
    private boolean isValidTransaction(Transaction transaction, UserRecord sender, UserRecord receiver) {
        if (sender == null || receiver == null) {
            logger.warn("A user not found");
            return false;
        }

        if (sender.getBalance() < transaction.getAmount()) {
            logger.warn("Insufficient balance for sender: {}", sender.getName());
            return false;
        }

        return true;
    }

    private void processTransaction(Transaction transaction, UserRecord sender, UserRecord receiver) {

        if (!isValidTransaction(transaction, sender, receiver)) {
            logger.warn("Invalid transaction: {}", transaction);
            return;
        }

        float incentive = incentiveService.getIncentive(transaction);
        logger.info("Received incentive amount: {}", incentive);

        sender.setBalance(sender.getBalance() - transaction.getAmount());
        receiver.setBalance(receiver.getBalance() + transaction.getAmount());

        userRepository.save(sender);
        userRepository.save(receiver);

        TransactionRecord transactionRecord = new TransactionRecord(sender, receiver, transaction.getAmount(), incentive);
        transactionRepository.save(transactionRecord);

        logger.info("Transaction completed: {}", transactionRecord);

    }

}
