package com.api.transaction_authorizer;

public enum Violations {
    FIRST_TRANSACTION_ABOVE_THRESHOLD,
    INSUFICIENT_LIMIT,
    FREQUENCY_SMALL_INTERVAL,
    DOUBLED_TRANSACTION;

}
