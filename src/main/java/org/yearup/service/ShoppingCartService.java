package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    public ShoppingCart getByUserId(int userId)
    {
        // load the user's cart rows, look up each product, and build the ShoppingCart
        List<CartItem> items = shoppingCartRepository.findByUserId(userId);
        ShoppingCart shoppingCart = new ShoppingCart();
        for (CartItem item : items) {
            Product product = productService.getById(item.getProductId());
            ShoppingCartItem cartItem = new ShoppingCartItem();
            cartItem.setProduct(product);
            cartItem.setQuantity(item.getQuantity());
            shoppingCart.add(cartItem);
        }
        return shoppingCart;
    }

    // add additional methods here

    public ShoppingCartItem create(int userId, int productId) {
        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        Product product = productService.getById(productId);

        ShoppingCartItem shoppingCartItem = new ShoppingCartItem();
        shoppingCartItem.setProduct(product);

        if (existing == null) {
            CartItem cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(product.getProductId());
            cartItem.setQuantity(1);
            shoppingCartRepository.save(cartItem);
            shoppingCartItem.setQuantity(1);
        } else {
            existing.setQuantity(existing.getQuantity() + 1);
            shoppingCartRepository.save(existing);
            shoppingCartItem.setQuantity(existing.getQuantity());
        }
        return shoppingCartItem;
    }

    public ShoppingCartItem update(int userId, int productId, int quantity) {
        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        existing.setQuantity(quantity);
        shoppingCartRepository.save(existing);

        ShoppingCartItem shoppingCartItem = new ShoppingCartItem();
        shoppingCartItem.setQuantity(quantity);
        shoppingCartItem.setProduct(productService.getById(productId));

        return shoppingCartItem;
    }

    public void delete(int userId) {
        shoppingCartRepository.deleteByUserId(userId);
    }
}
