package com.shopsphere.service;

import com.shopsphere.model.Product;
import com.shopsphere.model.Category;
import com.shopsphere.repository.ProductRepository;
import com.shopsphere.service.impl.ProductServiceImpl;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.exception.InsufficientStockException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

/**
 * Unit tests for ProductService
 * 
 * Tests product business logic including:
 * - CRUD operations
 * - Inventory management
 * - Caching behavior
 * - Exception handling
 * - Business rules validation
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CacheManager cacheManager;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product sampleProduct;
    private Category sampleCategory;

    @BeforeEach
    void setUp() {
        // Create sample category
        sampleCategory = new Category();
        sampleCategory.setId(1L);
        sampleCategory.setName("Electronics");
        sampleCategory.setDescription("Electronic devices");

        // Create sample product
        sampleProduct = new Product();
        sampleProduct.setId(1L);
        sampleProduct.setName("iPhone 15 Pro");
        sampleProduct.setDescription("Latest Apple smartphone");
        sampleProduct.setPrice(new BigDecimal("99999.00"));
        sampleProduct.setSku("APL-IP15P-128");
        sampleProduct.setStockQuantity(50);
        sampleProduct.setReservedQuantity(0);
        sampleProduct.setCategory(sampleCategory);
        sampleProduct.setBrand("Apple");
        sampleProduct.setStatus(Product.ProductStatus.ACTIVE);
    }

    @Test
    void getAllProducts_ShouldReturnPageOfProducts() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<Product> products = Arrays.asList(sampleProduct);
        Page<Product> productPage = new PageImpl<>(products, pageable, 1);

        given(productRepository.findAll(pageable)).willReturn(productPage);

        // When
        Page<Product> result = productService.getAllProducts(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("iPhone 15 Pro", result.getContent().get(0).getName());
        verify(productRepository).findAll(pageable);
    }

    @Test
    void getProductById_WhenProductExists_ShouldReturnProduct() {
        // Given
        Long productId = 1L;
        given(productRepository.findById(productId)).willReturn(Optional.of(sampleProduct));

        // When
        Product result = productService.getProductById(productId);

        // Then
        assertNotNull(result);
        assertEquals(productId, result.getId());
        assertEquals("iPhone 15 Pro", result.getName());
        verify(productRepository).findById(productId);
    }

    @Test
    void getProductById_WhenProductNotExists_ShouldThrowException() {
        // Given
        Long productId = 999L;
        given(productRepository.findById(productId)).willReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            productService.getProductById(productId);
        });
        verify(productRepository).findById(productId);
    }

    @Test
    void createProduct_WithValidData_ShouldSaveProduct() {
        // Given
        Product newProduct = new Product();
        newProduct.setName("Samsung Galaxy S24");
        newProduct.setPrice(new BigDecimal("79999.00"));
        newProduct.setSku("SAM-GS24-256");
        newProduct.setStockQuantity(30);

        given(productRepository.save(any(Product.class))).willReturn(newProduct);

        // When
        Product result = productService.createProduct(newProduct);

        // Then
        assertNotNull(result);
        assertEquals("Samsung Galaxy S24", result.getName());
        verify(productRepository).save(newProduct);
    }

    @Test
    void updateProduct_WhenProductExists_ShouldUpdateProduct() {
        // Given
        Long productId = 1L;
        Product updateData = new Product();
        updateData.setName("iPhone 15 Pro Max");
        updateData.setPrice(new BigDecimal("119999.00"));

        given(productRepository.findById(productId)).willReturn(Optional.of(sampleProduct));
        given(productRepository.save(any(Product.class))).willReturn(sampleProduct);

        // When
        Product result = productService.updateProduct(productId, updateData);

        // Then
        assertNotNull(result);
        verify(productRepository).findById(productId);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void updateProduct_WhenProductNotExists_ShouldThrowException() {
        // Given
        Long productId = 999L;
        Product updateData = new Product();

        given(productRepository.findById(productId)).willReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            productService.updateProduct(productId, updateData);
        });
        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void deleteProduct_WhenProductExists_ShouldDeleteProduct() {
        // Given
        Long productId = 1L;
        given(productRepository.findById(productId)).willReturn(Optional.of(sampleProduct));
        willDoNothing().given(productRepository).delete(sampleProduct);

        // When
        productService.deleteProduct(productId);

        // Then
        verify(productRepository).findById(productId);
        verify(productRepository).delete(sampleProduct);
    }

    @Test
    void deleteProduct_WhenProductNotExists_ShouldThrowException() {
        // Given
        Long productId = 999L;
        given(productRepository.findById(productId)).willReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            productService.deleteProduct(productId);
        });
        verify(productRepository).findById(productId);
        verify(productRepository, never()).delete(any(Product.class));
    }

    @Test
    void reserveStock_WithSufficientStock_ShouldReserveSuccessfully() {
        // Given
        Long productId = 1L;
        int quantityToReserve = 5;

        given(productRepository.findById(productId)).willReturn(Optional.of(sampleProduct));
        given(productRepository.save(any(Product.class))).willReturn(sampleProduct);

        // When
        productService.reserveStock(productId, quantityToReserve);

        // Then
        verify(productRepository).findById(productId);
        verify(productRepository).save(sampleProduct);
    }

    @Test
    void reserveStock_WithInsufficientStock_ShouldThrowException() {
        // Given
        Long productId = 1L;
        int quantityToReserve = 100; // More than available stock

        given(productRepository.findById(productId)).willReturn(Optional.of(sampleProduct));

        // When & Then
        assertThrows(InsufficientStockException.class, () -> {
            productService.reserveStock(productId, quantityToReserve);
        });
        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void releaseStock_ShouldReleaseReservedQuantity() {
        // Given
        Long productId = 1L;
        int quantityToRelease = 5;
        sampleProduct.setReservedQuantity(10);

        given(productRepository.findById(productId)).willReturn(Optional.of(sampleProduct));
        given(productRepository.save(any(Product.class))).willReturn(sampleProduct);

        // When
        productService.releaseStock(productId, quantityToRelease);

        // Then
        verify(productRepository).findById(productId);
        verify(productRepository).save(sampleProduct);
    }

    @Test
    void decreaseStock_WithSufficientStock_ShouldDecreaseSuccessfully() {
        // Given
        Long productId = 1L;
        int quantityToDecrease = 10;

        given(productRepository.findById(productId)).willReturn(Optional.of(sampleProduct));
        given(productRepository.save(any(Product.class))).willReturn(sampleProduct);

        // When
        productService.decreaseStock(productId, quantityToDecrease);

        // Then
        verify(productRepository).findById(productId);
        verify(productRepository).save(sampleProduct);
    }

    @Test
    void searchProducts_WithKeyword_ShouldReturnMatchingProducts() {
        // Given
        String keyword = "iPhone";
        Pageable pageable = PageRequest.of(0, 10);
        List<Product> products = Arrays.asList(sampleProduct);
        Page<Product> productPage = new PageImpl<>(products, pageable, 1);

        given(productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                eq(keyword), eq(keyword), eq(pageable))).willReturn(productPage);

        // When
        Page<Product> result = productService.searchProducts(keyword, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertTrue(result.getContent().get(0).getName().contains("iPhone"));
        verify(productRepository).findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                keyword, keyword, pageable);
    }

    @Test
    void getProductsByCategory_ShouldReturnProductsInCategory() {
        // Given
        Long categoryId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        List<Product> products = Arrays.asList(sampleProduct);
        Page<Product> productPage = new PageImpl<>(products, pageable, 1);

        given(productRepository.findByCategoryIdAndStatus(
                eq(categoryId), eq(Product.ProductStatus.ACTIVE), eq(pageable)))
                .willReturn(productPage);

        // When
        Page<Product> result = productService.getProductsByCategory(categoryId, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(productRepository).findByCategoryIdAndStatus(categoryId, Product.ProductStatus.ACTIVE, pageable);
    }

    @Test
    void getFeaturedProducts_ShouldReturnFeaturedProducts() {
        // Given
        sampleProduct.setIsFeatured(true);
        List<Product> featuredProducts = Arrays.asList(sampleProduct);

        given(productRepository.findByIsFeaturedTrueAndStatusOrderByCreatedAtDesc(
                eq(Product.ProductStatus.ACTIVE))).willReturn(featuredProducts);

        // When
        List<Product> result = productService.getFeaturedProducts();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getIsFeatured());
        verify(productRepository).findByIsFeaturedTrueAndStatusOrderByCreatedAtDesc(Product.ProductStatus.ACTIVE);
    }

    @Test
    void isProductAvailable_WithSufficientStock_ShouldReturnTrue() {
        // Given
        Long productId = 1L;
        int requiredQuantity = 10;

        given(productRepository.findById(productId)).willReturn(Optional.of(sampleProduct));

        // When
        boolean result = productService.isProductAvailable(productId, requiredQuantity);

        // Then
        assertTrue(result);
        verify(productRepository).findById(productId);
    }

    @Test
    void isProductAvailable_WithInsufficientStock_ShouldReturnFalse() {
        // Given
        Long productId = 1L;
        int requiredQuantity = 100; // More than available

        given(productRepository.findById(productId)).willReturn(Optional.of(sampleProduct));

        // When
        boolean result = productService.isProductAvailable(productId, requiredQuantity);

        // Then
        assertFalse(result);
        verify(productRepository).findById(productId);
    }
}
