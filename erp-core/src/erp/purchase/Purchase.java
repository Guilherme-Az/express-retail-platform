package erp.purchase;

import erp.client.Client;
import erp.company.Company;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

public class Purchase implements Serializable{

    @Serial
    private static final long serialVersionUID = 202608261200L;

    private final int _id;
    private final Client _client;
    private final Company _company;
    private final int _date;
    private final List<Order> _orders;

    public Purchase(int id, Client client, Company company, int date, List<Order> orders) {
        _id = id;
        _client = client;
        _company = company;
        _date = date;
        _orders = List.copyOf(orders);
    }

    public int getId() {
        return _id;
    }

    public Client getClient() {
        return _client;
    }

    public Company getCompany() {
        return _company;
    }

    public int getDate(){
        return _date;
    }

    public List<Order> getOrders(){
        return _orders;
    }

    public double getSumProductsPrice(){
        double price = 0;
        for (Order order: _orders){
            price += order.getSumProductsPrice();
        }
        
        return price;
    }

    public double getTotalOrderCost(){
        double cost = 0;
        for (Order order: _orders){
            cost += order.getOrderCost();
        }

        return cost;
    }

    public double getTotalPrice(){
        double price = 0;
        for (Order order: _orders){
            price += order.getTotalPrice();
        }
        
        return price;
    }

    public List<Order> sortOrders(){
        if (_orders.isEmpty()){
            return List.of();
        }

        List<Order> sortedOrders = new ArrayList<>(List.copyOf(_orders));
        sortedOrders.sort(
            Comparator.comparingInt((Order order) -> order.getDeliveryDate(_date))
                    .thenComparingInt(order -> order.getItems().get(0).getProduct().getId())
        );
        return List.copyOf(sortedOrders);
    }


    public String show(){
        return _id + " - " + _client.getEmail() + " - " + _company.getId() + " - " + _date +
                        " - " + String.format(Locale.US, "%.2f", getSumProductsPrice()) + " - " +
                        String.format(Locale.US, "%.2f", getTotalOrderCost()) + " - " +
                        String.format(Locale.US, "%.2f", getTotalPrice()) + "\n";
    }

    @Override
    public String toString(){
        List<Order> orders = sortOrders();

        String text = show();

        for (Order order: orders){
            text += order.showOrder(_id);
            text += order.showItems();
        }

        return text;
    }
}