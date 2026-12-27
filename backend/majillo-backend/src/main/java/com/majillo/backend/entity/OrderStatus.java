package com.majillo.backend.entity;

/** Estados del ciclo de vida de un pedido. */
public enum OrderStatus {
  DRAFT,
  CONFIRMED,
  CANCELLED,
  FULFILLED
}
