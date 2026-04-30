import adapter.DatabaseStorage;
import domain.EntityInterface;
import domain.Product;
import service.ProductService;
import utils.GenerationValue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.UUID;

void main(String[] args) {
        ProductService productService = new ProductService();

        Product produto = new Product(
                GenerationValue.uuid(),
                "SKU",
                "asas",
                2f);
                
        productService.create(produto);
        productService.listAll();
    }
