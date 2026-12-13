package com.lothrazar.cyclic.lib.capabilities.bridge;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

public class TransactionHelper {

  /** opens an outer transaction, or a nested one if a transaction is already in progress on this thread */
  public static Transaction open() {
    if (Transaction.isOpen()) {
      return Transaction.openNested(Transaction.getCurrentUnsafe());
    }
    return Transaction.openOuter();
  }
}
