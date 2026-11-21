package no.juleoelkalender.utils

import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager

internal fun afterCommit(action: () -> Unit) {
    if (TransactionSynchronizationManager.isActualTransactionActive() &&
        TransactionSynchronizationManager.isSynchronizationActive()
    ) {
        TransactionSynchronizationManager.registerSynchronization(object : TransactionSynchronization {
            override fun afterCommit() = action()
        })
    } else {
        action()
    }
}
