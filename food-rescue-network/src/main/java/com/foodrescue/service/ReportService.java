package com.foodrescue.service;

import com.foodrescue.model.org.Ecosystem;
import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.request.DeliveryAssignmentRequest;
import com.foodrescue.model.request.DonationCollectionRequest;
import com.foodrescue.model.request.RequestStatus;
import com.foodrescue.model.request.WorkRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Numbers for the report screens. */
public class ReportService {

    public record SummaryReport(int organizations, int donationsReceived, int donatedQuantityReceived,
                                int deliveriesInProgress, int quantityDistributedToShelters,
                                int pendingRequests, int completedRequests, int foodBankStock) { }

    public SummaryReport summary(Ecosystem ecosystem) {
        List<WorkRequest> all = ecosystem.getAllRequests();
        int donationsReceived = 0, donatedQuantity = 0, inProgress = 0, distributed = 0, pending = 0, completed = 0;
        for (WorkRequest r : all) {
            if (!r.getStatus().isFinal()) pending++;
            if (r.getStatus() == RequestStatus.COMPLETED) completed++;
            if (r instanceof DonationCollectionRequest d && d.getStatus() == RequestStatus.COMPLETED) {
                donationsReceived++;
                donatedQuantity += d.getTotalQuantity();
            }
            if (r instanceof DeliveryAssignmentRequest a) {
                if (a.getStatus() == RequestStatus.COMPLETED) distributed += a.getDelivery().getReceivedQuantity();
                if (a.getStatus() == RequestStatus.ASSIGNED || a.getStatus() == RequestStatus.IN_PROGRESS) inProgress++;
            }
        }
        int bankStock = ecosystem.getAllOrganizations().stream()
                .filter(o -> o.getEnterprise().getType() == EnterpriseType.FOOD_BANK)
                .mapToInt(o -> o.getInventory().getTotalQuantity()).sum();
        return new SummaryReport(ecosystem.getAllOrganizations().size(), donationsReceived, donatedQuantity,
                inProgress, distributed, pending, completed, bankStock);
    }

    /** Total stock per organization. */
    public Map<String, Integer> inventoryByOrganization(Ecosystem ecosystem) {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (Organization org : ecosystem.getAllOrganizations()) {
            result.put(org.getName(), org.getInventory().getTotalQuantity());
        }
        return result;
    }
}
