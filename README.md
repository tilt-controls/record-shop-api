# Record Shop

A Rest API for an online record store that allows user to browse through various products, add items to cart, and create/update profile.

## Features

- Browse records, CDs, and music accessories
- Filter catalog by price or by genre for music
- User login allows user to create a cart and add products
- Cart can be cleared
- Customizable profile information

## How to run it

1. Open the project in IntelliJ
2. Open `create_database_recordshop.sql` in SQL workbench
3. Create database by running said SQL Script
2. Run `ECommerceApplication.app`
3. Open IntelliJ project capstone-client-recordshop
4. Click Chrome icon in top right to open website
5. Login using user info in SQL database

## Interesting code

```java
@PostMapping
@PreAuthorize("hasRole('ROLE_ADMIN')")
public ResponseEntity<Category> addCategory(@RequestBody Category category)
{
    Category saved = categoryService.create(category);
    return ResponseEntity.status(HttpStatus.CREATED).body(saved);
}
```

## Screenshot

![The home screen](images/home-screen.png)
![The profile screen](images/profile-screen.png)
![The cart screen](images/cart-screen.png)

## Future Improvements
- Add cart total when displaying cart items
- Allow admin to add products from website
- Add search box user can type into
- Add help and FAQs page

Made by JohnPaul Morris for the [Java Academy](https://craigmckeachie.github.io/java-academy-docs/).