package Labs.lab6;

import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

class UnknownRestaurantException extends Exception {
    public UnknownRestaurantException(String restaurant) {
        // TODO: порака / message: "Unknown restaurant: <restaurant>"
        super("Unknown restaurant: " + restaurant);
    }
}

class UnknownDishException extends Exception {
    public UnknownDishException(String dish, String restaurant) {
        // TODO: порака / message: "Unknown dish: <dish> in restaurant <restaurant>"
        super("Unknown dish: " + dish + " in restaurant " + restaurant);
    }
}

class MenuItem {
    // TODO: name, category, price
    String name;
    String category;
    int price;

    public MenuItem(String name, String category, int price) {
        // TODO
        this.name=name;
        this.category=category;
        this.price=price;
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
}

class Restaurant {
    // TODO: name, menu (Map<String, MenuItem>)
    String name;
    Map<String,MenuItem>menu=new HashMap<>();

    public Restaurant(String name) {
        this.name=name;

    }

    public String getName() {
        // TODO
        return name;
    }

    public void addItem(MenuItem item) {
          menu.put(item.getName(),item);

    }

    public MenuItem getItem(String dish) throws UnknownDishException {
        if(menu.containsKey(dish)){
            return menu.get(dish);
        }

        throw new UnknownDishException(dish,name);
    }
}

class OrderItem {
    // TODO: item, quantity
    MenuItem item;
    int quantity;

    public OrderItem(MenuItem item, int quantity) {
        // TODO
        this.item=item;
        this.quantity=quantity;
    }

    public MenuItem getItem() {
        // TODO
        return item;
    }

    public int getQuantity() {
        // TODO
        return quantity;
    }

    public int getTotal() {
        // TODO
        return item.getPrice()*quantity;
    }
}

class Order {
    // TODO: id, customer, restaurant, items
    int id;
    String customer;
    String restaurant;
    List<OrderItem>items;

    public Order(int id, String customer, String restaurant, List<OrderItem> items) {
        // TODO
        this.id=id;
        this.customer=customer;
        this.restaurant=restaurant;
        this.items=items;
    }

    public int getId() {
        // TODO
        return id;
    }

    public String getCustomer() {
        // TODO
        return customer;
    }

    public String getRestaurant() {
        // TODO
        return restaurant;
    }

    public List<OrderItem> getItems() {
        // TODO
        return items;
    }

    public int getSubtotal() {
        // TODO: со reduce / using reduce
        return items.stream().map(orderItem -> orderItem.getTotal()).reduce(0,Integer::sum);
    }

    public int getItemCount() {
        // TODO: со reduce / using reduce
        return items.stream().map(orderItem -> orderItem.getQuantity()).reduce(0,Integer::sum);
    }

    public int getDeliveryFee() {
        // T
        return getSubtotal()<1000 ? 100 : 0;
    }

    public int getTotal() {
        // TODO
        return getSubtotal()+getDeliveryFee();
    }

    @Override
    public String toString() {
        // TODO
        return String.format("Order %d | %s | %s | %d items | subtotal: %d | delivery: %d | total: %d", id, customer, restaurant, getItemCount(), getSubtotal(), getDeliveryFee(), getTotal());
    }
}

class FoodApp {
    // TODO: restaurants (Map<String, Restaurant>), orders (List<Order>)
    Map<String,Restaurant>restaurants=new HashMap<>();
    List<Order>orders=new ArrayList<>();

    public void addMenuItem(String restaurant, String dish, String category, int price) {
        // TODO
        Restaurant r = restaurants.computeIfAbsent(restaurant,k->new Restaurant(k));
        r.addItem(new MenuItem(dish,category,price));
    }

    public Order placeOrder(int id, String customer, String restaurantName, String itemsSpec)
            throws UnknownRestaurantException, UnknownDishException {
        Restaurant restaurant = restaurants.get(restaurantName);
        if(restaurant==null){
            throw new UnknownRestaurantException(restaurantName);
        }

        Map<String,Integer>quantities=new LinkedHashMap<>();
        for(String pair: itemsSpec.split(",")){
            String[] parts=pair.split(":");
            String dish=parts[0];
            int quantity=Integer.parseInt(parts[1]);

            quantities.merge(dish, quantity,Integer::sum);
        }
        List<OrderItem>items = new ArrayList<>();

        for(Map.Entry<String,Integer>entry : quantities.entrySet()){
            MenuItem menuItem = restaurant.getItem(entry.getKey());
            items.add(new OrderItem(menuItem, entry.getValue()));
        }

        Order order = new Order(id, customer, restaurantName, items);
        orders.add(order);
        return order;
    }

    public void printOrders(OutputStream os) {
        // TODO
        PrintWriter pw = new PrintWriter(os);

        orders.stream()
                .sorted(Comparator.comparingInt(Order::getTotal).reversed()
                        .thenComparingInt(Order::getId))
                .forEach(order -> pw.println(order));

        pw.flush();
    }

    public Map<String, Integer> revenueByRestaurant() {
        Map<String, Integer> revenue = new TreeMap<>();

        restaurants.keySet().forEach(name -> revenue.put(name, 0));

        orders.forEach(order ->
                revenue.merge(order.getRestaurant(), order.getSubtotal(), Integer::sum));

        return revenue;
    }

    public Map<String, Integer> dishQuantities() {
        // TODO
        return orders.stream()
                .flatMap(order -> order.getItems().stream())
                .collect(Collectors.groupingBy(
                        orderItem -> orderItem.getItem().getName(),
                        TreeMap::new,
                        Collectors.summingInt(OrderItem::getQuantity)));
    }

    public void printPopularDishes(OutputStream os, int n) {
        // TODO
        PrintWriter pw = new PrintWriter(os);

        dishQuantities().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(n)
                .forEach(e -> pw.println(e.getKey() + ": " + e.getValue()));

        pw.flush();
    }

    public void printCustomers(OutputStream os) {
        // TODO
        PrintWriter pw = new PrintWriter(os);

        Map<String, List<Order>> byCustomer = orders.stream()
                .collect(Collectors.groupingBy(Order::getCustomer, TreeMap::new, Collectors.toList()));

        byCustomer.forEach((customer, customerOrders) -> {
            int spent = customerOrders.stream()
                    .map(Order::getTotal)
                    .reduce(0, Integer::sum);
            double average = (double) spent / customerOrders.size();

            pw.printf("%s: %d orders, spent: %d, avg: %.2f%n",
                    customer, customerOrders.size(), spent, average);
        });

        pw.flush();
    }
}

public class FoodAppTest {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        FoodApp app = new FoodApp();
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split(";");
            switch (parts[0]) {
                case "MENU":
                    app.addMenuItem(parts[1], parts[2], parts[3], Integer.parseInt(parts[4]));
                    break;
                case "ORDER":
                    try {
                        Order order = app.placeOrder(Integer.parseInt(parts[1]), parts[2], parts[3], parts[4]);
                        System.out.println("Placed: " + order);
                    } catch (UnknownRestaurantException | UnknownDishException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case "PRINT_ORDERS":
                    System.out.println("=== ORDERS ===");
                    app.printOrders(System.out);
                    break;
                case "REVENUE":
                    System.out.println("=== REVENUE ===");
                    app.revenueByRestaurant().forEach((r, v) -> System.out.printf("%s: %d%n", r, v));
                    break;
                case "POPULAR":
                    System.out.println("=== POPULAR " + parts[1] + " ===");
                    app.printPopularDishes(System.out, Integer.parseInt(parts[1]));
                    break;
                case "CUSTOMERS":
                    System.out.println("=== CUSTOMERS ===");
                    app.printCustomers(System.out);
                    break;
                default:
                    System.out.println("Unknown command: " + parts[0]);
            }
        }
    }
}
