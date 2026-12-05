package com.torres.tienda.config;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.torres.tienda.model.AppUser;
import com.torres.tienda.model.Brand;
import com.torres.tienda.model.Category;
import com.torres.tienda.model.Order;
import com.torres.tienda.model.OrderStatus;
import com.torres.tienda.model.Product;
import com.torres.tienda.model.Role;
import com.torres.tienda.model.Tag;
import com.torres.tienda.repository.AppUserRepository;
import com.torres.tienda.repository.BrandRepository;
import com.torres.tienda.repository.CategoryRepository;
import com.torres.tienda.repository.ProductRepository;
import com.torres.tienda.repository.RoleRepository;
import com.torres.tienda.repository.TagRepository;
import com.torres.tienda.service.OrderService;

// Equivale a los seeders de Laravel: CommandLineRunner se ejecuta una vez al arrancar la aplicación.
// Solo inserta datos si la base de datos está vacía (si no hay roles)
@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final AppUserRepository appUserRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final TagRepository tagRepository;
    private final ProductRepository productRepository;
    private final OrderService orderService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository, AppUserRepository appUserRepository,
            CategoryRepository categoryRepository, BrandRepository brandRepository, TagRepository tagRepository,
            ProductRepository productRepository, OrderService orderService, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.appUserRepository = appUserRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.tagRepository = tagRepository;
        this.productRepository = productRepository;
        this.orderService = orderService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (roleRepository.count() > 0) {
            return;
        }

        // Roles y usuarios de prueba
        Role admin = roleRepository.save(new Role("ADMIN"));
        Role gestor = roleRepository.save(new Role("GESTOR"));
        Role cliente = roleRepository.save(new Role("CLIENTE"));

        createUser("admin", "admin@tienda.test", "admin123", admin);
        createUser("gestor", "gestor@tienda.test", "gestor123", gestor);
        AppUser clientUser = createUser("cliente", "cliente@tienda.test", "cliente123", cliente);
        // Segundo cliente para comprobar que un cliente no puede ver los pedidos de otro
        AppUser otherClient = createUser("cliente2", "cliente2@tienda.test", "cliente123", cliente);

        // Categorías
        Category electronics = createCategory("Electrónica", "Móviles, portátiles y accesorios");
        Category home = createCategory("Hogar", "Pequeños electrodomésticos y cocina");
        Category sport = createCategory("Deporte", "Ropa y material deportivo");
        Category books = createCategory("Libros", null);

        // Marcas
        Brand techno = createBrand("Technova", "España");
        Brand nordic = createBrand("Nordika", "Suecia");
        Brand sakura = createBrand("Sakura", "Japón");
        Brand atlas = createBrand("Atlas Editorial", "Argentina");

        // Etiquetas
        Tag offer = createTag("oferta");
        Tag news = createTag("novedad");
        Tag eco = createTag("ecológico");
        Tag bestSeller = createTag("más vendido");
        Tag freeShipping = createTag("envío gratis");
        Tag limited = createTag("edición limitada");

        // Productos
        Product phone = createProduct("Móvil Technova X5", "Pantalla de 6,5 pulgadas y 128 GB", "299.99", 15, electronics, techno, news, bestSeller);
        Product laptop = createProduct("Portátil Technova Pro 14", "16 GB de RAM y SSD de 512 GB", "899.00", 6, electronics, techno, freeShipping);
        createProduct("Auriculares Sakura Bass", "Auriculares inalámbricos con cancelación de ruido", "79.90", 25, electronics, sakura, offer);
        createProduct("Cargador solar Nordika", null, "39.95", 18, electronics, nordic, eco);
        Product kettle = createProduct("Hervidor Nordika Steel", "Hervidor de acero de 1,7 litros", "34.50", 20, home, nordic, eco, offer);
        createProduct("Cafetera Sakura Drip", "Cafetera de goteo con jarra de cristal", "59.00", 10, home, sakura, bestSeller);
        createProduct("Juego de sartenes Nordika", "Tres sartenes sin PFAS", "64.99", 8, home, nordic, eco, freeShipping);
        Product mat = createProduct("Esterilla de yoga Sakura", "Esterilla de corcho natural", "29.90", 30, sport, sakura, eco);
        createProduct("Zapatillas Technova Run", "Zapatillas de running ligeras", "89.95", 12, sport, techno, news, freeShipping);
        createProduct("Mancuernas Nordika 2 x 5 kg", null, "44.00", 9, sport, nordic, offer);
        Product novel = createProduct("Rayuela (edición ilustrada)", "Novela de Julio Cortázar", "24.90", 14, books, atlas, limited);
        createProduct("Ficciones", "Cuentos de Jorge Luis Borges", "17.50", 22, books, atlas, bestSeller);

        // Pedidos de ejemplo: se hacen con OrderService para que descuenten stock como uno real
        Map<Long, Integer> firstOrder = new LinkedHashMap<>();
        firstOrder.put(phone.getId(), 1);
        firstOrder.put(kettle.getId(), 2);
        Order confirmed = orderService.create(clientUser, firstOrder);
        orderService.changeStatus(confirmed.getId(), OrderStatus.CONFIRMED);

        Map<Long, Integer> secondOrder = new LinkedHashMap<>();
        secondOrder.put(mat.getId(), 1);
        secondOrder.put(novel.getId(), 3);
        orderService.create(clientUser, secondOrder);

        Map<Long, Integer> otherOrder = new LinkedHashMap<>();
        otherOrder.put(laptop.getId(), 1);
        orderService.create(otherClient, otherOrder);
    }

    private AppUser createUser(String username, String email, String password, Role role) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setEnabled(true);
        user.getRoles().add(role);
        return appUserRepository.save(user);
    }

    private Category createCategory(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    private Brand createBrand(String name, String country) {
        Brand brand = new Brand();
        brand.setName(name);
        brand.setCountry(country);
        return brandRepository.save(brand);
    }

    private Tag createTag(String name) {
        Tag tag = new Tag();
        tag.setName(name);
        return tagRepository.save(tag);
    }

    private Product createProduct(String name, String description, String price, int stock,
            Category category, Brand brand, Tag... tags) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setStock(stock);
        product.setCategory(category);
        product.setBrand(brand);
        for (Tag tag : tags) {
            product.getTags().add(tag);
        }
        return productRepository.save(product);
    }
}
