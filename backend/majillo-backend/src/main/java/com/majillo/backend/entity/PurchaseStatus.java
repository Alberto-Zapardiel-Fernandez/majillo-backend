package com.majillo.backend.entity;

/** Estados del ciclo de vida de una compra. */
public enum PurchaseStatus {
  DRAFT,
  ORDERED,
  PARTIALLY_RECEIVED,
  RECEIVED,
  CANCELLED
}
