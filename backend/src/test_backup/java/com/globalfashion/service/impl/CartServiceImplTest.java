package com.globalfashion.service.impl;

import com.globalfashion.entity.Cart;
import com.globalfashion.entity.CartItem;
import com.globalfashion.entity.Product;
import com.globalfashion.repository.CartRepository;
import com.globalfashion.repository.CartItemRepository;
import com.globalfashion.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CartServiceImpl单元测试
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;
    
    @Mock
    private CartItemRepository cartItemRepository;
    
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    private Cart testCart;
    private CartItem testCartItem;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .retailPrice(new BigDecimal("99.99"))
                .stockQuantity(10)
                .build();

        testCartItem = CartItem.builder()
                .id(1L)
                .productId(1L)
                .quantity(2)
                .unitPrice(new BigDecimal("99.99"))
                .totalPrice(new BigDecimal("199.98"))
                .createdAt(LocalDateTime.now())
                .build();

        testCart = Cart.builder()
                .id(1L)
                .userId(100L)
                .sessionId("session123")
                .totalAmount(new BigDecimal("199.98"))
                .itemCount(2)
                .cartItems(Arrays.asList(testCartItem))
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testAddToCart_NewItem_Success() {
        // Given
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(testCart));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class))).thenReturn(testCartItem);
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // When
        Cart result = cartService.addToCart(100L, 1L, 2);

        // Then
        assertNotNull(result);
        verify(cartItemRepository).save(any(CartItem.class));
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void testAddToCart_ExistingItem_UpdateQuantity() {
        // Given
        CartItem existingItem = CartItem.builder()
                .id(1L)
                .productId(1L)
                .quantity(1)
                .unitPrice(new BigDecimal("99.99"))
                .build();
                
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(testCart));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.of(existingItem));
        when(cartItemRepository.save(any(CartItem.class))).thenReturn(testCartItem);
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // When
        Cart result = cartService.addToCart(100L, 1L, 2);

        // Then
        assertNotNull(result);
        verify(cartItemRepository).save(any(CartItem.class));
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void testAddToCart_ProductNotFound_ThrowsException() {
        // Given
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(testCart));
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cartService.addToCart(100L, 999L, 2));
        assertTrue(exception.getMessage().contains("产品不存在"));
        
        verify(cartItemRepository, never()).save(any());
    }

    @Test
    void testRemoveFromCart_Success() {
        // Given
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(testCart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.of(testCartItem));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // When
        cartService.removeFromCart(100L, 1L);

        // Then
        verify(cartItemRepository).delete(testCartItem);
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void testUpdateCartItemQuantity_Success() {
        // Given
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(testCart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.of(testCartItem));
        when(cartItemRepository.save(any(CartItem.class))).thenReturn(testCartItem);
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // When
        Cart result = cartService.updateCartItemQuantity(100L, 1L, 3);

        // Then
        assertNotNull(result);
        verify(cartItemRepository).save(any(CartItem.class));
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void testGetCartByUserId_Success() {
        // Given
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(testCart));

        // When
        Optional<Cart> result = cartService.getCartByUserId(100L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(100L, result.get().getUserId());
        verify(cartRepository).findByUserId(100L);
    }

    @Test
    void testClearCart_Success() {
        // Given
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // When
        cartService.clearCart(100L);

        // Then
        verify(cartItemRepository).deleteAll(testCart.getCartItems());
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void testCalculateCartTotal_Success() {
        // When
        BigDecimal total = cartService.calculateCartTotal(testCart.getCartItems());

        // Then
        assertEquals(new BigDecimal("199.98"), total);
    }

    @Test
    void testMergeGuestCart_Success() {
        // Given
        Cart guestCart = Cart.builder()
                .sessionId("guest123")
                .cartItems(Arrays.asList(testCartItem))
                .build();
                
        when(cartRepository.findBySessionId("guest123")).thenReturn(Optional.of(guestCart));
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(testCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);

        // When
        Cart result = cartService.mergeGuestCart(100L, "guest123");

        // Then
        assertNotNull(result);
        verify(cartRepository).findBySessionId("guest123");
        verify(cartRepository).save(any(Cart.class));
    }
}