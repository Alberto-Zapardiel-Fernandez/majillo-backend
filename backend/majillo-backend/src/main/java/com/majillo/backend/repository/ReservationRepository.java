package com.majillo.backend.repository;

import com.majillo.backend.entity.ReservationStatus;
import com.majillo.backend.entity.StockReservation;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Repositorio de reservas de stock. */
public interface ReservationRepository extends JpaRepository<StockReservation, UUID> {
  @Query(
      "select coalesce(sum(r.quantity),0) from StockReservation r where r.warehouse.id=:w and r.variant.id=:v and r.status=:s")
  long sumReserved(
      @Param("w") UUID warehouseId,
      @Param("v") UUID variantId,
      @Param("s") ReservationStatus status);

  List<StockReservation> findAllByReferenceAndStatus(String reference, ReservationStatus status);
}
