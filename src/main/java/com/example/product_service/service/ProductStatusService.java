package com.example.product_service.service;

import com.example.product_service.exception.ObjectCannotBeDeleted;
import com.example.product_service.exception.ObjectNotFoundException;
import com.example.product_service.model.ProductStatus;
import com.example.product_service.repository.ProductRepository;
import com.example.product_service.repository.ProductStatusRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.apache.kafka.common.errors.DuplicateResourceException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ProductStatusService {
    private final ProductStatusRepository productStatusRepository;
    private final ProductRepository productRepository;

    @Transactional
    public ProductStatus createProductStatus(ProductStatus productStatus) {
        String normalizedStatus=normalizeStatus(productStatus.getName());
        validateProductStatus(normalizedStatus);
        productStatus.setName(normalizedStatus);

        return productStatusRepository.save(productStatus);
    }

    @Transactional
    public ProductStatus updateProductStatus(ProductStatus productStatus, Long id) {
        String normalizedStatus=normalizeStatus(productStatus.getName());
        validateProductStatus(normalizedStatus);
        ProductStatus existingProductStatus=getProductStatusById(id);

        existingProductStatus.setName(normalizedStatus);

        return productStatusRepository.save(existingProductStatus);
    }

    @Transactional
    public void deleteProductStatus(Long id) {
        ProductStatus status =getProductStatusById(id);
        if(productRepository.existsByStatus(status)) {
            throw new ObjectCannotBeDeleted
                    ("Product status with id %s and name %s is used by at least one product and cannot be deleted".format(id.toString(), status.getName()));
        }
        productStatusRepository.deleteById(id);
    }

    public List<ProductStatus> getAllProductStatuses(){
        return productStatusRepository.findAll();
    }

    public ProductStatus getProductStatusById(Long id){
        return productStatusRepository.findById(id).orElseThrow(() ->
                new ObjectNotFoundException("Product status with id %s was not found".format(id.toString())));
    }

    private String normalizeStatus(String status){
        if(status==null || status.isEmpty()){
            throw new IllegalArgumentException("Status cannot be null or empty");
        }
        return status.toLowerCase().trim();
    }

    private void validateProductStatus(String status){
        List<ProductStatus> productStatuses=getAllProductStatuses();
        for(ProductStatus productStatus:productStatuses){
            if(productStatus.getName().equals(status)){
                throw new DuplicateResourceException("Product status with the name %s already exists".format(status));
            }
        }
    }
}
