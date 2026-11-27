package org.example.loan.scheduler;

import org.example.loan.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoanScheduler {

    private final LoanService loanService;

    /**
     * Runs the job to check for loan defaults every day at 1:00 AM.
     *
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void runDefaultCheck() {
        loanService.checkForLoanDefaults();
    }


    // @Scheduled(cron = "0 */1 * * * ?")
    // public void runDefaultCheck() {
    //     loanService.checkForLoanDefaults();
    // }
}