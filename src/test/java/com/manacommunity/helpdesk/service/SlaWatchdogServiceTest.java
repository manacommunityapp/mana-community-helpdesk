package com.manacommunity.helpdesk.service;

import com.manacommunity.helpdesk.enums.AuditAction;
import com.manacommunity.helpdesk.enums.EscalationLevel;
import com.manacommunity.helpdesk.enums.TicketPriority;
import com.manacommunity.helpdesk.enums.TicketStatus;
import com.manacommunity.helpdesk.model.HelpdeskEscalationLog;
import com.manacommunity.helpdesk.model.HelpdeskTicket;
import com.manacommunity.helpdesk.repository.HelpdeskEscalationLogRepository;
import com.manacommunity.helpdesk.repository.HelpdeskTicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SlaWatchdogServiceTest {

    @Mock
    private HelpdeskTicketRepository ticketRepository;

    @Mock
    private HelpdeskEscalationLogRepository escalationLogRepository;

    @Mock
    private SlaService slaService;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private SlaWatchdogService watchdogService;

    private HelpdeskTicket testTicket;

    @BeforeEach
    void setUp() {
        testTicket = HelpdeskTicket.builder()
                .id(101L)
                .ticketNumber("HD-20261009-0001")
                .communityId(1L)
                .status(TicketStatus.IN_PROGRESS)
                .priority(TicketPriority.HIGH)
                .escalationLevel(EscalationLevel.NONE)
                .slaDeadline(LocalDateTime.now().plusHours(2))
                .build();
    }

    @Test
    @DisplayName("Watchdog escalates to STAFF_75_PERCENT when 75% consumed")
    void testScanAndEscalateSla_Staff75Percent() {
        when(ticketRepository.findByStatusNotInAndSlaDeadlineIsNotNull(anyList()))
                .thenReturn(List.of(testTicket));
        when(slaService.getPercentConsumed(testTicket)).thenReturn(78.5);

        watchdogService.scanAndEscalateSla();

        assertEquals(EscalationLevel.STAFF_75_PERCENT, testTicket.getEscalationLevel());
        verify(escalationLogRepository).save(any(HelpdeskEscalationLog.class));
        verify(auditService).record(eq(1L), eq(101L), eq(AuditAction.HELPDESK_TICKET_ESCALATED), isNull(), eq("SYSTEM_WATCHDOG"), anyString());
        verify(ticketRepository).save(testTicket);
    }

    @Test
    @DisplayName("Watchdog escalates to SUPERVISOR_90_PERCENT when 90% consumed")
    void testScanAndEscalateSla_Supervisor90Percent() {
        when(ticketRepository.findByStatusNotInAndSlaDeadlineIsNotNull(anyList()))
                .thenReturn(List.of(testTicket));
        when(slaService.getPercentConsumed(testTicket)).thenReturn(92.0);

        watchdogService.scanAndEscalateSla();

        assertEquals(EscalationLevel.SUPERVISOR_90_PERCENT, testTicket.getEscalationLevel());
        verify(escalationLogRepository).save(any(HelpdeskEscalationLog.class));
        verify(auditService).record(eq(1L), eq(101L), eq(AuditAction.HELPDESK_TICKET_ESCALATED), isNull(), eq("SYSTEM_WATCHDOG"), anyString());
        verify(ticketRepository).save(testTicket);
    }

    @Test
    @DisplayName("Watchdog escalates to ADMIN_BREACHED when 100% SLA exceeded")
    void testScanAndEscalateSla_AdminBreached() {
        when(ticketRepository.findByStatusNotInAndSlaDeadlineIsNotNull(anyList()))
                .thenReturn(List.of(testTicket));
        when(slaService.getPercentConsumed(testTicket)).thenReturn(105.0);

        watchdogService.scanAndEscalateSla();

        assertEquals(EscalationLevel.ADMIN_BREACHED, testTicket.getEscalationLevel());
        verify(escalationLogRepository).save(any(HelpdeskEscalationLog.class));
        verify(auditService).record(eq(1L), eq(101L), eq(AuditAction.HELPDESK_SLA_BREACHED), isNull(), eq("SYSTEM_WATCHDOG"), anyString());
        verify(ticketRepository).save(testTicket);
    }
}