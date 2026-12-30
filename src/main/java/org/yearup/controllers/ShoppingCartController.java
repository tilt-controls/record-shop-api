package org.yearup.controllers;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.*;
import org.yearup.repository.ShoppingCartRepository;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

// convert this class to a REST controller
// only logged in users should have access to these actions
@RestController
@RequestMapping("/cart")
@CrossOrigin(origins = "*")
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController
{
    // a shopping cart controller depends on the service layer
    private ShoppingCartService shoppingCartService;
    private UserService userService;

    public ShoppingCartController(ShoppingCartService shoppingCartService,  UserService userService) {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }

    // each method in this controller requires a Principal object as a parameter
    @GetMapping
    public ShoppingCart getCart(Principal principal)
    {
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();
        return shoppingCartService.getByUserId(userId);
    }

    @PostMapping("/products/{id}")
    public ResponseEntity<ShoppingCart> addToCart(Principal principal, @PathVariable int id) {
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        ShoppingCart cart = shoppingCartService.getByUserId(userId);
        ShoppingCartItem cartItem = shoppingCartService.create(userId, id);
        cart.add(cartItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(cart);
    }


    // add a PUT method to update an existing product in the cart - the url should be
    // https://localhost:8080/cart/products/15  (15 is the productId to be updated)
    @PutMapping("/products/{id}")
    public ResponseEntity<ShoppingCart> updateCart(Principal principal, @PathVariable int id, @RequestBody ShoppingCartItem cartItem) {

        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();
        int productId = id;
        int quantity = cartItem.getQuantity();

        shoppingCartService.update(userId, productId, quantity);
        ShoppingCart cart = shoppingCartService.getByUserId(userId);

        return ResponseEntity.status(HttpStatus.OK).body(cart);
    }
    // the BODY should be a ShoppingCartItem - quantity is the only value that will be updated; return the cart (200 OK)


    // add a DELETE method to clear all products from the current users cart
    // https://localhost:8080/cart  - return the (now empty) cart so the front end can refresh it (200 OK)
    @DeleteMapping
    @Transactional
    public ResponseEntity<ShoppingCart> deleteCart(Principal principal) {
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();
        shoppingCartService.delete(userId);
        ShoppingCart cart = shoppingCartService.getByUserId(userId);
        return ResponseEntity.status(HttpStatus.OK).body(cart);
    }

}
