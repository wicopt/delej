package mariia.ushakova.event_service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mariia.ushakova.event_service.application.mappers.ExpenseParticipantMapper;
import mariia.ushakova.event_service.application.services.ExpenseParticipantService;
import mariia.ushakova.event_service.infrastructure.repository.ExpenseParticipantRepository;
import mariia.ushakova.event_service.presentation.dto.request.ExpenseParticipantCreateRequest;

@ExtendWith(MockitoExtension.class)
class ExpenseParticipantServiceTest {

    @Mock ExpenseParticipantRepository participantRepository;
    @Mock ExpenseParticipantMapper participantMapper;
    @InjectMocks ExpenseParticipantService participantService;

    @Test
    void addParticipantToExpense_throwsOnDuplicate() {
        UUID expenseId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(participantRepository.existsByIdExpenseIdAndIdUserId(expenseId, userId)).thenReturn(true);

        assertThrows(RuntimeException.class, () -> participantService.addParticipantToExpense(
                new ExpenseParticipantCreateRequest(expenseId, userId)));
        verify(participantRepository, never()).save(any());
    }

    @Test
    void removeParticipantFromExpense_deletesExistingParticipant() {
        UUID expenseId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(participantRepository.existsByIdExpenseIdAndIdUserId(expenseId, userId)).thenReturn(true);

        participantService.removeParticipantFromExpense(expenseId, userId);

        verify(participantRepository).deleteByIdExpenseIdAndIdUserId(expenseId, userId);
    }
}
