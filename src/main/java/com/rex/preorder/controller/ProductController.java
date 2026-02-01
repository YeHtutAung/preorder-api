package com.rex.preorder.controller;

import com.rex.preorder.dto.ProductDto;
import com.rex.preorder.service.ProductService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/t/{tenantSlug}/products")
public class ProductController {
  private final ProductService productService;

  public ProductController(ProductService productService) {
    this.productService = productService;
  }

  @GetMapping
  public List<ProductDto> list(@PathVariable String tenantSlug) {
    return productService.listActiveProducts(tenantSlug);
  }

  @GetMapping("/{productSlug}")
  public ProductDto get(@PathVariable String tenantSlug, @PathVariable String productSlug) {
    return productService.getActiveProduct(tenantSlug, productSlug);
  }
}
