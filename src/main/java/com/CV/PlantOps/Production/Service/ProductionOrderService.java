package com.CV.PlantOps.Production.Service;

import com.CV.PlantOps.Production.Dto.ProductionOrderRequest;
import com.CV.PlantOps.Production.Dto.ProductionOrderResponse;
import com.CV.PlantOps.Production.Entity.ProductionOrder;
import com.CV.PlantOps.Production.Mapper.ProductionOrderMapper;
import com.CV.PlantOps.Production.Repository.ProductionOrderRepository;
import com.CV.PlantOps.Products.Dto.ProductResponse;
import com.CV.PlantOps.Products.Entity.Product;
import com.CV.PlantOps.Products.Mapper.ProductMapper;
import com.CV.PlantOps.Products.Repository.ProductRepository;
import com.CV.PlantOps.Products.Service.ProductService;
import com.CV.PlantOps.Users.Entity.User;
import com.CV.PlantOps.Users.Repository.UserRepository;
import com.CV.PlantOps.Users.Service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionOrderService implements IProductionOrderService {

    private final ProductionOrderRepository productionOrderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ProductionOrderMapper productionOrderMapper;
    private final UserService userService;
    private final ProductService productService;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    @CacheEvict(value = "productionOrders", allEntries = true)
    public ProductionOrderResponse create(ProductionOrderRequest request) {

        ProductResponse productResponse = productService.getProductById(request.product_id());
        if (!productResponse.active()) {
            throw new IllegalStateException("No se puede producir un producto inactivo");
        }

        Product product = productRepository.findById(request.product_id())
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado: " + request.product_id()));

        User operator = userService.getUserById(request.user_id()); //operator
        validateQuantities(request.plannedQuantity(), request.producedQuantity());

        // Construir entidad
        ProductionOrder productionOrder = productionOrderMapper.toEntity(request);
        productionOrder.setProduct(product);
        productionOrder.setUser(operator);

        ProductionOrder savedOrder = productionOrderRepository.save(productionOrder);
        return productionOrderMapper.toResponse(savedOrder);
    }

    @Override
    @Cacheable(value = "productionOrders", key = "'todos'")
    public List<ProductionOrderResponse> getAll() {
        return productionOrderMapper.toResponseList(
                productionOrderRepository.findAllByOrderByProductionDateDesc()
        );
    }

    @Override
    @Cacheable(value = "productionOrders", key = "#id")
    public ProductionOrderResponse getById(Long id) {
        ProductionOrder productionOrder = productionOrderRepository.findById(id)
                .orElseThrow(()
                        -> new EntityNotFoundException("Orden de producción no encontrada: " + id));
        return productionOrderMapper.toResponse(productionOrder);
    }

    @Override
    @Transactional
    @CacheEvict(value = "productionOrders", allEntries = true)
    public ProductionOrderResponse update(Long id, ProductionOrderRequest request) {
        ProductionOrder productionOrder = productionOrderRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Orden de producción no encontrada: " + id));

        ProductResponse productResponse = productService.getProductById(request.product_id());

        if (!Boolean.TRUE.equals(productResponse.active())) {
            throw new IllegalStateException("No se puede asignar un producto inactivo");
        }

        Product product = productRepository.findById(request.product_id())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Producto no encontrado: " + request.product_id()
                ));

        // Validar operador
        userService.getUserById(request.user_id());

        User operator = userRepository.findById(request.user_id())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Operador no encontrado: " + request.user_id()
                ));

        // Validar cantidades
        validateQuantities(request.plannedQuantity(), request.producedQuantity());

        // Actualizar campos
        productionOrder.setProduct(product);
        productionOrder.setUser(operator);
        productionOrder.setPlannedQuantity(request.plannedQuantity());
        productionOrder.setProducedQuantity(request.producedQuantity());
        productionOrder.setProductionDate(request.productionDate());

        ProductionOrder updatedOrder = productionOrderRepository.save(productionOrder);

        return productionOrderMapper.toResponse(updatedOrder);
    }

    @Override
    @Transactional
    @CacheEvict(value = "productionOrders", allEntries = true)
    public void delete(Long id) {
        ProductionOrder productionOrder = productionOrderRepository.findById(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException("Orden de producción no encontrada: " + id));
        productionOrderRepository.delete(productionOrder);
    }

    /** Helper method*/
    private void validateQuantities(BigDecimal plannedQuantity, BigDecimal producedQuantity) {
        if (producedQuantity.compareTo(plannedQuantity) > 0) {
            throw new IllegalStateException("La cantidad producida no puede superar la planificada");
        }
    }
}
