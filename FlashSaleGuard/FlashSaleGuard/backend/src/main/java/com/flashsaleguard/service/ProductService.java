package com.flashsaleguard.service;

import com.flashsaleguard.dto.SeedProductRequest;
import com.flashsaleguard.model.Product;
import com.flashsaleguard.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

  private final ProductRepository productRepo;
  private final InventoryService inventory;

  @Transactional
  public List<Product> seed(List<SeedProductRequest> reqs) {
    List<Product> saved = reqs.stream().map(r -> Product.builder()
        .skuId(r.getSkuId())
        .name(r.getName())
        .totalStock(r.getTotalStock())
        .soldStock(r.getSoldStock())
        .build()).map(productRepo::save).toList();

    // Initialize Redis stock from DB values (available = total - sold)
    for (Product p : saved) {
      inventory.setStock(p.getSkuId(), p.availableInDb());
    }
    return saved;
  }

  @Transactional
  public Product restock(String skuId, long addStock) {
    Product p = productRepo.findById(skuId)
        .orElseThrow(() -> new NotFoundException("SKU not found: " + skuId));
    p.setTotalStock(p.getTotalStock() + Math.max(addStock, 0));
    Product saved = productRepo.save(p);

    // Update Redis available stock too
    inventory.incrementStock(skuId, Math.max(addStock, 0));
    return saved;
  }
}
