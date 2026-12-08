package kz.university.bank;

public sealed interface TransactionResult
        permits TransactionResult.Success,
        TransactionResult.InsufficientFunds,
        TransactionResult.DbFailure {

    record Success(String message) implements TransactionResult {}

    record InsufficientFunds(String message) implements TransactionResult {}

    record DbFailure(String message) implements TransactionResult {}
}
