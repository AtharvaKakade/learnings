package com.fusion.Services;

import com.fusion.Repository.ClientRepository;
import com.fusion.Repository.OtpDataRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class SchedulingTask {

    @Autowired
    private OtpDataRepository otpDataRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Scheduled(fixedRate = 60000) // runs every 60 seconds, for example
    @Transactional
    public void clearOldOtps() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(2);
        otpDataRepository.deleteOtpsOlderThan(cutoff);
        System.out.println("Old OTPs deleted at: " + LocalDateTime.now());
    }


    @Scheduled(fixedRate = 60000) // runs every 60 seconds, for example
    @Transactional
    public void clearUnOtpVerified(){
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        int deletedCount = clientRepository.deleteUnvalidatedClientsWithoutOTP();
        System.out.println("Deleted " + deletedCount + " unverified clients");
    }

}
