package com.codewithmosh.store.services;

import com.codewithmosh.store.dtos.CartDto;
import com.codewithmosh.store.dtos.UpdateItemToCartRequest;
import com.codewithmosh.store.entities.Cart;
import com.codewithmosh.store.dtos.CartItemDto;
import com.codewithmosh.store.mappers.CartMapper;
import com.codewithmosh.store.repositories.CartRepository;
import com.codewithmosh.store.exceptions.ProductNotFoundException;
import com.codewithmosh.store.exceptions.CartNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import lombok.AllArgsConstructor;

import java.util.Map;
import java.util.UUID;

@AllArgsConstructor
@Service
public class CartService {
    private final CartMapper cartMapper;
    private final CartRepository cartRepository;
    private final ProductService productService;

    public CartDto createCart() {
        var cart = new Cart();
        cartRepository.save(cart);
        return cartMapper.toDto(cart);
    }

    public Cart getCart(UUID cartId) {
        var cart =  cartRepository.findById(cartId).orElse(null);
        if (cart == null){
            throw new CartNotFoundException();
        }
        return cart;
    }

    public CartItemDto addItemToCart(UUID cartId, Long productId) {
        var cart = getCart(cartId);
        var product = productService.getProduct(productId);
        var cartItem = cart.addItem(product);
        cartRepository.save(cart);
        return cartMapper.toItemDto(cartItem);
    }

    public CartItemDto updateItemInCart(UUID cartId, Long productId, UpdateItemToCartRequest request) {
        var cart = getCart(cartId);
        var cartItem = cart.getItem(productId);

        if(cartItem == null){
            throw new ProductNotFoundException();
        }

        cartItem.setQuantity(request.getQuantity());
        cartRepository.save(cart);
        return cartMapper.toItemDto(cartItem);
    }

    public void removeItemFromCart(UUID cartId, Long productId) {
        var cart = getCart(cartId);

        cart.removeItem(productId);
        cartRepository.save(cart);
    }

    public void clearCart(UUID cartId) {
        var cart = getCart(cartId);

        cart.clear();
        cartRepository.save(cart);
    }
}
