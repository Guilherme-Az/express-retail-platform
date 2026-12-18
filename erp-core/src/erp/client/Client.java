package erp.client;

import erp.basket.Basket;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.io.Serial;
import java.io.Serializable;
import java.util.Locale;

public class Client implements Serializable{
    @Serial
    private static final long serialVersionUID = 202608261200L;
    
    private final String _email;
    private String _name;
    private double _totalSpent;
    private final Map<Integer, Basket> _baskets;
    private NotificationDelivery _delivery;

    public Client(String email, String name){
        _email = email;
        _name = name;
        _totalSpent = 0;
        _baskets = new HashMap<>();
        _delivery = new StoredNotificationDelivery();
    }

    public String getEmail() {
        return _email;
    }

    public String getName() {
        return _name;
    }

    public void setName(String name) {
        _name = name;
    }

    public double getTotalSpent() {
        return _totalSpent;
    }

    public void setTotalSpent(double totalSpent) {
        _totalSpent = totalSpent;
    }

    public void addTotalSpent(double spent){
        _totalSpent += spent;
    }

    public Basket getBasket(int companyId){
        return _baskets.get(companyId);
    }

    public void addBasket(Basket basket){
        _baskets.put(basket.getCompany().getId(), basket);
    }

    public List<Notification> getNotifications(){
        return _delivery.getNotifications();
    }

    public void setDelivery(NotificationDelivery delivery){
        _delivery = delivery;
    }

    public void notifyClient(Notification notification){
        _delivery.deliver(notification);
    }

    @Override
    public String toString(){
        return _email + " - " + _name + " - " + String.format(Locale.US, "%.2f", _totalSpent);
    }

    @Override
    public boolean equals(Object obj){
        if (!(obj instanceof Client)){
            return false;
        } 
        return ((Client) obj).getEmail().equalsIgnoreCase(_email);
    }

    @Override
    public int hashCode(){
        return _email.toLowerCase().hashCode();
    }
}