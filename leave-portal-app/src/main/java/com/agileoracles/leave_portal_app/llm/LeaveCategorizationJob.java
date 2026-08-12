package com.agileoracles.leave_portal_app.llm;

import com.agileoracles.leave_portal_app.entity.LeaveRequestEntity;
import com.agileoracles.leave_portal_app.repository.LeaveRequestRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LeaveCategorizationJob {

    private final LeaveRequestRepository repository;

    private final DeepSeekCategorizationService
            deepSeekCategorizationService;

    public LeaveCategorizationJob(
            LeaveRequestRepository repository,
            DeepSeekCategorizationService
                    deepSeekCategorizationService
    ) {

        this.repository = repository;

        this.deepSeekCategorizationService =
                deepSeekCategorizationService;
    }

    /*
     * Runs automatically in the background.
     *
     * The delay comes from:
     *
     * llm.job-delay
     */
    @Scheduled(
            fixedDelayString =
                    "${llm.job-delay:60000}"
    )
    public void categorizePendingRequests() {

        System.out.println(
                "=================================="
        );

        System.out.println(
                "AI leave categorization job started"
        );

        List<LeaveRequestEntity> pendingRequests =
                repository
                        .findByLeaveCategoryIsNullAndReasonForLeaveIsNotNull();

        System.out.println(
                "Pending leave requests found: "
                        + pendingRequests.size()
        );

        for (LeaveRequestEntity leaveRequest
                : pendingRequests) {

            processOneRequest(
                    leaveRequest
            );
        }

        System.out.println(
                "AI leave categorization job finished"
        );

        System.out.println(
                "=================================="
        );
    }

    private void processOneRequest(
            LeaveRequestEntity leaveRequest
    ) {

        try {

            System.out.println(
                    "Processing leave request ID: "
                            + leaveRequest.getId()
            );

            String reason =
                    leaveRequest
                            .getReasonForLeave();

            String category =
                    deepSeekCategorizationService
                            .categorize(reason);

            leaveRequest.setLeaveCategory(
                    category
            );

            repository.save(
                    leaveRequest
            );

            System.out.println(
                    "Leave request "
                            + leaveRequest.getId()
                            + " categorized as: "
                            + category
            );

        } catch (Exception exception) {

            /*
             * One failed row should NOT stop
             * the entire background job.
             */
            System.err.println(
                    "Could not categorize leave request ID "
                            + leaveRequest.getId()
                            + ": "
                            + exception.getMessage()
            );
        }
    }
}