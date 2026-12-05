package mariia.ushakova.event_service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mariia.ushakova.event_service.application.mappers.ExpenseMapper;
import mariia.ushakova.event_service.application.services.ExpenseParticipantService;
import mariia.ushakova.event_service.application.services.ExpenseService;
import mariia.ushakova.event_service.infrastructure.entity.ExpenseEntity;
import mariia.ushakova.event_service.infrastructure.repository.ExpenseRepository;
import mariia.ushakova.event_service.presentation.dto.request.ExpenseCreateRequest;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock ExpenseRepository expenseRepository;
    @Mock ExpenseMapper expenseMapper;
    @Mock ExpenseParticipantService participantService;
    @InjectMocks ExpenseService expenseService;

    @Test
    void createExpense_setsDefaultValues() {
        ExpenseCreateRequest request = new ExpenseCreateRequest();
        request.setName("Pizza");
        request.setCategory(null);
        request.setSplitType(null);
        when(expenseRepository.save(any(ExpenseEntity.class)))
                .thenAnswer(call -> call.getArgument(0));

        expenseService.createExpense(request);

        ArgumentCaptor<ExpenseEntity> captor = ArgumentCaptor.forClass(ExpenseEntity.class);
        verify(expenseRepository).save(captor.capture());
        assertEquals("other", captor.getValue().getCategory());
        assertEquals("equal", captor.getValue().getSplitType());
        assertEquals(LocalDate.now(), captor.getValue().getDateOfPayment());
        assertTrue(captor.getValue().getIsActive());
        verify(participantService).addParticipantToExpense(any());
    }
}
