package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersistTransactionUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private PersistTransactionUseCase persistTransactionUseCase;

    @Test
    void shouldPersistValidTransactionAndTrimDescription() {
        var input = new PersistTransactionInput("  Almoço  ", 3500L, Category.GROCERIES);
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var output = persistTransactionUseCase.execute(input);

        assertNotNull(output.id());
        assertEquals("Almoço", output.description());
        assertEquals(3500.0, output.value());
        assertEquals("GROCERIES", output.category());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void shouldRejectBlankDescription() {
        var input = new PersistTransactionInput("   ", 1000L, Category.GROCERIES);

        var exception = assertThrows(IllegalArgumentException.class,
                () -> persistTransactionUseCase.execute(input));

        assertEquals("Transaction description must not be blank", exception.getMessage());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldRejectZeroOrNegativeAmount() {
        var zeroAmountInput = new PersistTransactionInput("Café", 0L, Category.GROCERIES);
        var negativeAmountInput = new PersistTransactionInput("Café", -500L, Category.GROCERIES);

        assertThrows(IllegalArgumentException.class,
                () -> persistTransactionUseCase.execute(zeroAmountInput));
        assertThrows(IllegalArgumentException.class,
                () -> persistTransactionUseCase.execute(negativeAmountInput));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldRejectNullCategory() {
        var input = new PersistTransactionInput("Uber", 2000L, null);

        var exception = assertThrows(IllegalArgumentException.class,
                () -> persistTransactionUseCase.execute(input));

        assertEquals("Transaction category must not be null", exception.getMessage());
        verify(transactionRepository, never()).save(any());
    }
}
