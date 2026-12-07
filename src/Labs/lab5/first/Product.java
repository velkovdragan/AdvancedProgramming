package Labs.lab5.first;

import java.util.*;

public class Product {
    // TODO: fields for the product's data
    private String id;
    private String name;
    private String category;
    private int price;
    private int quantity;

    public Product(String id, String name, String category, int price, int quantity) {
        // TODO
        this.id=id;
        this.name=name;
        this.category=category;
        this.price=price;
        this.quantity=quantity;
    }

    public String getId() {
        // TODO
        return id;
    }

    public String getName() {
        // TODO
        return name;
    }

    public String getCategory() {
        // TODO
        return category;
    }

    public int getPrice() {
        // TODO
        return price;
    }

    public int getQuantity() {
        // TODO
        return quantity;
    }

    public void setQuantity(int quantity) {
        // TODO
        this.quantity=quantity;
    }

    @Override
    public String toString() {
        // TODO: ID name [category] price xquantity
        return id+" " + name+ " [" + category + "] " + price + " x" + quantity;
    }
}

class Inventory {
    // TODO: choose a collection for the products
    private final Map<String,Product>products=new HashMap<>();


    public boolean addProduct(Product product) {
        if(products.containsKey(product.getId())){
            return false;
        }

        products.put(product.getId(),product);
        return true;
    }

    public Product findById(String id) {
        if(!products.containsKey(id)){
            return null;
        }

        Product product= products.get(id);
        return product;

    }

    public int size() {
        // TODO
        return products.size();
    }

    public boolean addStock(String id, int amount) {
        if(!products.containsKey(id)){
            return false;
        }

        Product product=products.get(id);
        int quantity=product.getQuantity();
        quantity+=amount;
        product.setQuantity(quantity);
        return true;

    }

    public boolean removeStock(String id, int amount) {
        // TODO
        if(!products.containsKey(id) ||products.get(id).getQuantity()<amount){
            return false;
        }

        Product product=products.get(id);
        int quantity=product.getQuantity();
        quantity-=amount;
        if(quantity<=0){
            quantity=0;
        }
        product.setQuantity(quantity);
        return true;
    }

    public Set<String> getCategories() {
        // TODO
        Set<String>categories=new TreeSet<>();
        for(Product product: products.values()){
            categories.add(product.getCategory());
        }
        return categories;
    }

    public Set<String> getOutOfStock() {
        Set<String>outOfStocks=new TreeSet<>();
        for(Product product: products.values()){
            if(product.getQuantity()==0){
                outOfStocks.add(product.getId());
            }
        }
        return outOfStocks;
    }

    public Map<String, Integer> quantityByCategory() {
        Map<String,Integer>totals=new TreeMap<>();
        for(Product product: products.values()){
            totals.merge(product.getCategory(),product.getQuantity(),Integer::sum);
        }
        return totals;
    }

    public int totalValue() {
        int value=0;
        for(Product product:products.values()){
            value+=product.getPrice()*product.getQuantity();
        }
        return value;
    }
}