package com.torres.tienda.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.torres.tienda.exception.InsufficientStockException;
import com.torres.tienda.exception.OperationNotAllowedException;
import com.torres.tienda.exception.ResourceNotFoundException;
import com.torres.tienda.model.AppUser;
import com.torres.tienda.model.Order;
import com.torres.tienda.model.OrderItem;
import com.torres.tienda.model.OrderStatus;
import com.torres.tienda.model.Product;
import com.torres.tienda.repository.OrderRepository;
import com.torres.tienda.repository.ProductRepository;

// @Transactional en la clase: cada método público es una transacción. Si algo falla a mitad
// (por ejemplo, el tercer producto no tiene stock), se deshace todo, también el stock ya descontado
@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderPolicy orderPolicy;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
            OrderPolicy orderPolicy) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.orderPolicy = orderPolicy;
    }

    @Transactional(readOnly = true)
    public List<Order> findByUser(AppUser user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orderRepository.findAllWithUserAndItems();
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orderRepository.findDetailById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido " + id + " no encontrado"));
    }

    // Busca el pedido y comprueba que este usuario puede verlo
    @Transactional(readOnly = true)
    public Order findForUser(Long id, AppUser user) {
        Order order = findById(id);
        orderPolicy.checkAccess(user, order);
        return order;
    }

    // quantities: id del producto -> cantidad pedida (las cantidades vacías o 0 se ignoran)
    public Order create(AppUser user, Map<Long, Integer> quantities) {
        Order order = new Order();
        order.setUser(user);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            Integer quantity = entry.getValue();
            if (quantity == null || quantity <= 0) {
                continue;
            }
            Product product = productRepository.findById(entry.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto " + entry.getKey() + " no encontrado"));
            if (product.getStock() < quantity) {
                throw new InsufficientStockException(product.getName(), quantity, product.getStock());
            }
            product.setStock(product.getStock() - quantity);

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setUnitPrice(product.getPrice());
            order.addItem(item);
        }

        if (order.getItems().isEmpty()) {
            throw new OperationNotAllowedException("El pedido tiene que llevar al menos un producto");
        }
        return orderRepository.save(order);
    }

    // Solo se cancelan pedidos PENDING, y se devuelve al stock lo que se había descontado
    public void cancel(Long id, AppUser user) {
        Order order = findForUser(id, user);
        cancel(order);
    }

    // GESTOR y ADMIN cambian el estado. Pasar a CANCELLED es lo mismo que cancelar (devuelve stock)
    public void changeStatus(Long id, OrderStatus newStatus) {
        Order order = findById(id);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new OperationNotAllowedException("El pedido " + id + " está cancelado y ya no puede cambiar de estado");
        }
        if (newStatus == OrderStatus.CANCELLED) {
            cancel(order);
        } else {
            order.setStatus(newStatus);
        }
    }

    private void cancel(Order order) {
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new OperationNotAllowedException("Solo se pueden cancelar pedidos pendientes y el pedido "
                    + order.getId() + " está " + order.getStatus().getLabel().toLowerCase());
        }
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
        }
        order.setStatus(OrderStatus.CANCELLED);
    }
}
