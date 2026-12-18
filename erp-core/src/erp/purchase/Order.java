package erp.purchase;

import erp.basket.AdditionalService;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

public class Order implements Serializable{

    @Serial
    private static final long serialVersionUID = 202608261200L;

    private final List<PurchaseItem> _items;
    private int _processCost;
    private final int _deliveryDate;
    private final ShippingMethod _shippingMethod;
    private final List<AdditionalService> _services;
    private boolean _delivered;

    public Order(List<PurchaseItem> items, ShippingMethod shippingMethod, List<AdditionalService> services, int currentDate){
        List<PurchaseItem> sortedItems = new ArrayList<>(items);
        sortedItems.sort(Comparator.comparingInt(item -> item.getProduct().getId()));
        
        _items = List.copyOf(sortedItems);
        _shippingMethod = shippingMethod;
        _services = List.copyOf(services);
        _processCost = getSumProductsPrice() > 50 ? 0 : 5;
        _deliveryDate = getDeliveryDate(currentDate);
        _delivered = false;
    }

    public List<PurchaseItem> getItems(){
        return _items;
    }

    public int getProcessCost(){
        return _processCost;
    }

    public void setProcessCost(int processCost){
        _processCost = processCost;
    }

    public int getDeliveryDate(){
        return _deliveryDate;
    }

    public ShippingMethod getShippingMethod(){
        return _shippingMethod;
    }

    public List<AdditionalService> getServices(){
        return _services;
    }

    public boolean delivered(){
        return _delivered;
    }

    public void deliver(){
        _delivered = true;
    }

    public double getSumProductsPrice(){
        double price = 0;
        for (PurchaseItem item: _items){
            price += item.getTotalPrice();
        }
        return price;
    }

    public double getOrderCost(){
        double cost = 0;
        cost += _shippingMethod == null ? 0 : (double) _shippingMethod.getFee();
        
        for (AdditionalService service: _services){
            cost += service.getCost();
        }

        return cost + (double) _processCost;
    }

    public double getTotalPrice(){
        double price = getSumProductsPrice();
        price += _shippingMethod == null ? 0 : (double) _shippingMethod.getFee();
        
        for (AdditionalService service: _services){
            price += service.getCost();
        }

        return price + (double) _processCost;
    }

    private String transportDescription(){
        List<String> parts = new ArrayList<>();

        if (_shippingMethod != null){
            parts.add(_shippingMethod.getName());
        } else{
            parts.add("SEM TRANSPORTE");
        }

        for (AdditionalService service: _services){
            parts.add(service.name());
        }

        return String.join("+", parts);
    }

    public int getDeliveryDate(int currentDate){
        int productDeliveryTime = 0;
        int additionalServiceTime = 0;
        int shippingMethodTime = _shippingMethod == null ? 0 :  _shippingMethod.getTime();

        for (PurchaseItem item: _items){
            if (item.getProduct().getDeliveryTime() > productDeliveryTime){
                productDeliveryTime = item.getProduct().getDeliveryTime();
            }
        }

        for (AdditionalService service: _services){
            additionalServiceTime += service.getAdditionalTime();
        }

        return currentDate + productDeliveryTime + shippingMethodTime + additionalServiceTime;
    }

    public String showOrderForNotification(int purchaseId){
        String text = purchaseId + " - " + transportDescription() + " - " + _deliveryDate + 
                        " - " + String.format(Locale.US, "%.2f", getOrderCost());
        for (PurchaseItem item: _items){
            text += " - " + item.getProduct().getId();
        }
        return text;
    }

    public String showOrder(int purchaseId){
        return purchaseId + " - " + transportDescription() + " - " + _deliveryDate + 
                        " - " + String.format(Locale.US, "%.2f", getOrderCost()) + "\n";
    }

    public String showItems(){
        String text = "";
        for (PurchaseItem item: _items){
            text += "  " + item.getProduct().getId() + " - " + item.getProduct().getName() + " - " +
                    item.getAmount() + " - " + String.format(Locale.US, "%.2f", item.getPrice()) + 
                    " - " + String.format(Locale.US, "%.2f", item.getTotalPrice()) + "\n";
        }

        return text;
    }
}