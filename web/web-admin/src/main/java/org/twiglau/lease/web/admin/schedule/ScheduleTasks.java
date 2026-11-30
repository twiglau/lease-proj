package org.twiglau.lease.web.admin.schedule;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.twiglau.lease.model.entity.LeaseAgreement;
import org.twiglau.lease.model.enums.LeaseStatus;
import org.twiglau.lease.web.admin.service.ILeaseAgreementService;

import java.util.Date;

@Component
@RequiredArgsConstructor
public class ScheduleTasks {

    private final ILeaseAgreementService leaseAgreementService;

    @Scheduled(cron = "0 0 0 * * *")
    public void checkLeaseStatus() {
        LambdaUpdateWrapper<LeaseAgreement> wrapper = Wrappers.lambdaUpdate(LeaseAgreement.class);
        wrapper.le(LeaseAgreement::getLeaseEndDate, new Date());
        wrapper.in(LeaseAgreement::getStatus, LeaseStatus.SIGNED, LeaseStatus.WITHDRAWING);
        wrapper.set(LeaseAgreement::getStatus, LeaseStatus.EXPIRED);

        leaseAgreementService.update(wrapper);
    }
}
