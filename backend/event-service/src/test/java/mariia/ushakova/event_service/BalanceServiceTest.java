package mariia.ushakova.event_service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mariia.ushakova.event_service.application.services.BalanceService;
import mariia.ushakova.event_service.domain.model.BalanceRow;
import mariia.ushakova.event_service.infrastructure.client.UserServiceClient;
import mariia.ushakova.event_service.infrastructure.repository.ExpenseRepository;
import mariia.ushakova.event_service.presentation.dto.responce.BalanceResponse;
import mariia.ushakova.event_service.presentation.dto.responce.UserResponse;

@ExtendWith(MockitoExtension.class)
class BalanceServiceTest {

    @Mock ExpenseRepository expenseRepository;
    @Mock UserServiceClient userServiceClient;
    @InjectMocks BalanceService balanceService;

    private BalanceRow row(UUID userId, double balance) {
        return new BalanceRow() {
            public UUID getUserId() { return userId; }
            public double getBalance() { return balance; }
        };
    }

    @Test
    void calculateEventBalances_returnsDebtOfBorrower() {
        UUID eventId = UUID.randomUUID();
        UserResponse anna = new UserResponse(UUID.randomUUID(), "anna", "Anna", "anna@mail.ru");
        UserResponse ivan = new UserResponse(UUID.randomUUID(), "ivan", "Ivan", "ivan@mail.ru");
        when(expenseRepository.calculateBalances(eventId)).thenReturn(
                List.of(row(anna.getUserId(), 50.0), row(ivan.getUserId(), -50.0)));
        when(userServiceClient.getUsersByIds(anyList())).thenReturn(List.of(anna, ivan));
        when(expenseRepository.findByEventIdAndIsActive(eventId, true)).thenReturn(List.of());

        List<BalanceResponse> result = balanceService.calculateEventBalances(eventId);

        assertEquals(1, result.size());
        assertEquals(anna, result.get(0).getCreditor());
        assertEquals(ivan, result.get(0).getBorrower());
        assertEquals(50.0, result.get(0).getAmount(), 0.001);
        assertEquals("USD", result.get(0).getCurrensy());
    }

    @Test
    void calculateEventBalances_returnsEmptyListWithoutExpenses() {
        UUID eventId = UUID.randomUUID();
        when(expenseRepository.calculateBalances(eventId)).thenReturn(List.of());

        assertTrue(balanceService.calculateEventBalances(eventId).isEmpty());
        verifyNoInteractions(userServiceClient);
    }
}
