package com.flashsaleguard.controller;

import com.flashsaleguard.dto.SeedProductRequest;
import com.flashsaleguard.model.Product;
import com.flashsaleguard.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin")
public class AdminController {

  private final ProductService productService;

  @PostMapping("/products/seed")
  public List<Product> seed(@Valid @RequestBody List<SeedProductRequest> products) {
    return productService.seed(products);
  }

  @PostMapping("/products/{skuId}/restock")
  public Product restock(@PathVariable String skuId, @RequestParam("add") long add) {
    return productService.restock(skuId, add);
  }
}
