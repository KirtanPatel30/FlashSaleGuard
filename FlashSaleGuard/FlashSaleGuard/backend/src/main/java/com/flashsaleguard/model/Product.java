package com.flashsaleguard.model;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "products")
public class Product {

  @Id
  @Column(name = "sku_id", nullable = false, updatable = false)
  private String skuId;

  @Column(nullable = false)
  private String name;

  @Column(name = "total_stock", nullable = false)
  private long totalStock;

  @Column(name = "sold_stock", nullable = false)
  private long soldStock;

  public long availableInDb() {
    long avail = totalStock - soldStock;
    return Math.max(avail, 0);
  }
}
