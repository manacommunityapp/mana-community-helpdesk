package com.manacommunity.helpdesk.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.helpdesk.dto.VisitRequest;
import com.manacommunity.helpdesk.dto.VisitResponse;
import com.manacommunity.helpdesk.security.HelpdeskTenantSupport;
import com.manacommunity.helpdesk.service.TicketService;
import com.manacommunity.helpdesk.service.VendorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/helpdesk/tickets/{ticketId}/visits")
@RequiredArgsConstructor
public class VisitController {

    private final VendorService vendorService;
    private final TicketService ticketService;

    @GetMapping
    public ResponseEntity<List<VisitResponse>> getVisits(
            @PathVariable Long ticketId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = HelpdeskTenantSupport.resolveCommunityId(principal);
        ticketService.getTicketDetail(ticketId, communityId, true);
        return ResponseEntity.ok(vendorService.getVisits(ticketId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','COMMUNITY_ADMIN','STAFF','VENDOR','TECHNICIAN')")
    public ResponseEntity<VisitResponse> recordVisit(
            @PathVariable Long ticketId,
            @Valid @RequestBody VisitRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = HelpdeskTenantSupport.resolveCommunityId(principal);
        ticketService.getTicketDetail(ticketId, communityId, true);
        return ResponseEntity.status(HttpStatus.CREATED).body(vendorService.recordVisit(ticketId, req));
    }
}
