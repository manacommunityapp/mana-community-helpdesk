package com.manacommunity.helpdesk.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.helpdesk.dto.WorkOrderRequest;
import com.manacommunity.helpdesk.dto.WorkOrderResponse;
import com.manacommunity.helpdesk.security.HelpdeskTenantSupport;
import com.manacommunity.helpdesk.service.WorkOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/helpdesk/work-orders")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','COMMUNITY_ADMIN','STAFF','VENDOR','TECHNICIAN')")
    public ResponseEntity<List<WorkOrderResponse>> getWorkOrders(
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = HelpdeskTenantSupport.resolveCommunityId(principal);
        return ResponseEntity.ok(workOrderService.getWorkOrders(communityId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','COMMUNITY_ADMIN','STAFF')")
    public ResponseEntity<WorkOrderResponse> createWorkOrder(
            @Valid @RequestBody WorkOrderRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = HelpdeskTenantSupport.resolveCommunityId(principal);
        return ResponseEntity.status(HttpStatus.CREATED).body(workOrderService.createWorkOrder(req, communityId));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','COMMUNITY_ADMIN','STAFF','VENDOR','TECHNICIAN')")
    public ResponseEntity<WorkOrderResponse> completeWorkOrder(
            @PathVariable Long id,
            @RequestParam(required = false) String notes,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = HelpdeskTenantSupport.resolveCommunityId(principal);
        return ResponseEntity.ok(workOrderService.completeWorkOrder(id, notes, communityId));
    }
}
