package com.manacommunity.helpdesk;

import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.common.model.Community;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.helpdesk.controller.AssetController;
import com.manacommunity.helpdesk.controller.FeedbackController;
import com.manacommunity.helpdesk.controller.VendorController;
import com.manacommunity.helpdesk.controller.WorkOrderController;
import com.manacommunity.helpdesk.dto.FeedbackRequest;
import com.manacommunity.helpdesk.dto.TechnicianRequest;
import com.manacommunity.helpdesk.model.HelpdeskAsset;
import com.manacommunity.helpdesk.model.HelpdeskTicket;
import com.manacommunity.helpdesk.model.HelpdeskVendor;
import com.manacommunity.helpdesk.model.HelpdeskWorkOrder;
import com.manacommunity.helpdesk.repository.*;
import com.manacommunity.helpdesk.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HelpdeskTenantIsolationTest {

    @Mock HelpdeskWorkOrderRepository workOrderRepo;
    @Mock HelpdeskAssetRepository assetRepo;
    @Mock HelpdeskAssetMaintenanceLogRepository maintenanceLogRepo;
    @Mock HelpdeskVendorRepository vendorRepo;
    @Mock HelpdeskTechnicianRepository technicianRepo;
    @Mock HelpdeskVisitRepository visitRepo;
    @Mock HelpdeskFeedbackRepository feedbackRepo;
    @Mock HelpdeskTicketRepository ticketRepo;
    @Mock AuditService auditService;
    @Mock TicketService ticketService;

    private UserPrincipal userInCommunity(long userId, long communityId, String role) {
        Community c = Community.builder().id(communityId).name("C" + communityId).type("APARTMENT").active(true).build();
        AppUser u = AppUser.builder().id(userId).email("h" + userId + "@mana.test").role(role).community(c).build();
        return new UserPrincipal(userId, u.getEmail(), "pw",
                List.of(new SimpleGrantedAuthority("ROLE_" + role)), u);
    }

    @Test
    void crossCommunityWorkOrderAssetVendorAndFeedbackRejected() {
        UserPrincipal callerC1 = userInCommunity(1L, 1L, "ADMIN");

        when(workOrderRepo.findById(10L)).thenReturn(Optional.of(HelpdeskWorkOrder.builder().id(10L).communityId(2L).build()));
        WorkOrderService woSvc = new WorkOrderService(workOrderRepo, assetRepo, vendorRepo, technicianRepo);
        WorkOrderController woCtrl = new WorkOrderController(woSvc);
        assertThatThrownBy(() -> woCtrl.completeWorkOrder(10L, "done", callerC1))
                .isInstanceOf(UnauthorizedActionException.class);

        when(assetRepo.findById(20L)).thenReturn(Optional.of(HelpdeskAsset.builder().id(20L).communityId(2L).build()));
        AssetService assetSvc = new AssetService(assetRepo, maintenanceLogRepo, vendorRepo);
        AssetController assetCtrl = new AssetController(assetSvc);
        assertThatThrownBy(() -> assetCtrl.getAssetById(20L, callerC1))
                .isInstanceOf(UnauthorizedActionException.class);
        assertThatThrownBy(() -> assetCtrl.getMaintenanceHistory(20L, callerC1))
                .isInstanceOf(UnauthorizedActionException.class);

        when(vendorRepo.findById(30L)).thenReturn(Optional.of(HelpdeskVendor.builder().id(30L).communityId(2L).build()));
        VendorService vendorSvc = new VendorService(vendorRepo, technicianRepo, visitRepo);
        VendorController vendorCtrl = new VendorController(vendorSvc);
        assertThatThrownBy(() -> vendorCtrl.getScorecard(30L, callerC1))
                .isInstanceOf(UnauthorizedActionException.class);
        assertThatThrownBy(() -> vendorCtrl.createTechnician(30L, new TechnicianRequest(), callerC1))
                .isInstanceOf(UnauthorizedActionException.class);

        when(ticketRepo.findById(40L)).thenReturn(Optional.of(HelpdeskTicket.builder().id(40L).communityId(2L).build()));
        FeedbackService fbSvc = new FeedbackService(feedbackRepo, ticketRepo, vendorRepo, auditService);
        FeedbackController fbCtrl = new FeedbackController(fbSvc, ticketService);
        assertThatThrownBy(() -> fbCtrl.submitFeedback(40L, new FeedbackRequest(), callerC1))
                .isInstanceOf(UnauthorizedActionException.class);
    }
}
