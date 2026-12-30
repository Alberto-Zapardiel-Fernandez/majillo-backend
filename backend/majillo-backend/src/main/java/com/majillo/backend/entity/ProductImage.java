package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Metadatos de una imagen almacenada en Supabase Storage. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "product_images")
public class ProductImage {

  @Id @GeneratedValue private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "color_id")
  private Color color;

  @Column(name = "storage_path", nullable = false, unique = true, length = 500)
  private String storagePath;

  @Column(name = "public_url", nullable = false, length = 1000)
  private String publicUrl;

  @Column(name = "alt_text", length = 300)
  private String altText;

  @Column(name = "sort_order", nullable = false)
  private int sortOrder;

  @Column(name = "is_primary", nullable = false)
  private boolean primary;

  @Column(name = "mime_type", nullable = false, length = 100)
  private String mimeType;

  @Column(name = "file_size", nullable = false)
  private long fileSize;

  @Column(name = "created_at", nullable = false)
  private OffsetDateTime createdAt;

  public ProductImage(
      Product product,
      Color color,
      String storagePath,
      String publicUrl,
      String altText,
      int sortOrder,
      boolean primary,
      String mimeType,
      long fileSize) {
    this.product = product;
    this.color = color;
    this.storagePath = storagePath;
    this.publicUrl = publicUrl;
    this.altText = altText;
    this.sortOrder = sortOrder;
    this.primary = primary;
    this.mimeType = mimeType;
    this.fileSize = fileSize;
    this.createdAt = OffsetDateTime.now();
  }

  public void markPrimary(boolean value) {
    this.primary = value;
  }

  public void moveTo(int value) {
    if (value < 0) {
      throw new IllegalArgumentException("El orden de la imagen no puede ser negativo");
    }
    this.sortOrder = value;
  }

}
