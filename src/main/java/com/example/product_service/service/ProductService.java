package com.example.product_service.service;

import com.example.product_service.exception.ObjectNotFoundException;
import com.example.product_service.model.Category;
import com.example.product_service.model.Product;
import com.example.product_service.model.ProductStatus;
import com.example.product_service.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ProductService {
    private ProductRepository productRepository;

    @Transactional
    public Product updateProduct(Product product, Long id){
        Product existingProduct=getProductById(id);
        checkIsValid(product);

        if(existingProduct.getName()!=null){existingProduct.setName(product.getName());}
        if(existingProduct.getDescription()!=null){existingProduct.setDescription(product.getDescription());}
        if(existingProduct.getCategory()!=null){existingProduct.setCategory(product.getCategory());}
        if(existingProduct.getStatus()!=null){existingProduct.setStatus(product.getStatus());}
        if(existingProduct.getSKU()!=null){existingProduct.setSKU(product.getSKU());}
        if(existingProduct.getOwnerId()!=null){existingProduct.setOwnerId(product.getOwnerId());}
        if(existingProduct.getPrice()<0){existingProduct.setPrice(product.getPrice());}

        return productRepository.save(existingProduct);
    }

    @Transactional
    public void deleteProduct(Long id){
        getProductById(id);
        productRepository.deleteById(id);
    }

    @Transactional
    public Product createProduct(Product product){
        checkIsValid(product);
        return productRepository.save(product);
    }

    public Product getProductById(Long id){
        return productRepository.findById(id).orElseThrow(
                ()-> new ObjectNotFoundException("Product with id %s was not found".format(id.toString())));
    }

    public List<Product> getAllProducts(){
        return productRepository.findAll();
    }

    public List<Product> getProductByName(String name){
        return productRepository.findByNameContaining(name);
    }

    public List<Product> getProductByCategory(Category category){
        return productRepository.findByCategory(category);
    }

    public List<Product> getProductByOwner(Long user_id){
        return productRepository.findByOwnerId(user_id);
    }

    public List<Product> getProductByStatus(ProductStatus status){
        return productRepository.findByStatus(status);
    }

    public List<Product> getProductBySKU(String sku){
        return productRepository.findBySKUContaining(sku);
    }

    private void checkIsValid(Product product){
        if(product.getName().length()<=3){
            throw new IllegalArgumentException("Product name cannot be smaller than 3 characters");
        }
        if(product.getSKU().length()!=10){
            throw new IllegalArgumentException("Product SKU should have 10 characters");
        }
        if(product.getPrice() <=0.0){
            throw new IllegalArgumentException("Product price cannot less or equals to zero");
        }
    }
}