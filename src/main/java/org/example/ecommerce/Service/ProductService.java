package org.example.ecommerce.Service;

import org.example.ecommerce.Model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class ProductService {

   private final ArrayList<Product> products = new ArrayList<>();

    public ArrayList<Product> getProducts(){
        return products;
    }

    public void addProduct (Product product){
        products.add(product);
    }

    public boolean updateProduct (String  id , Product product ) {
        for(int i = 0; i < products.size(); i++) {
            if(products.get(i).getId().equalsIgnoreCase(id)) {
                products.set(i ,product);
                return true;
            }
        }
        return false;
    }

    public boolean deleteProduct (String id) {
        for(int i = 0; i < products.size(); i++){
            if(products.get(i).getId().equalsIgnoreCase(id)){
                products.remove(id);
                return true;
            }
        }
        return false;
    }
}
