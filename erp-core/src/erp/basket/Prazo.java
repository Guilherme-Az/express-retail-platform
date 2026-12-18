package erp.basket;

import java.io.Serializable;
import java.io.Serial;
import java.util.List;
import java.util.ArrayList;
import erp.purchase.PurchaseItem;
import erp.product.Product;
import erp.purchase.Order;
import erp.company.ProductNotAvailableException;

public class Prazo implements DeliveryMode{
    @Serial
    private static final long serialVersionUID = 202608261200L;
    
    private double getAverage(List<PurchaseItem> items){
        int sum = 0;
        int n = items.size();
        
        for(PurchaseItem item: items){
            sum += item.getProduct().getDeliveryTime();
        }

        return (double) sum / n;
    }


    @Override
    public List<Order> createOrders(Basket basket, int currentDate) throws ProductNotAvailableException{
        List<Order> orders = new ArrayList<>();
        List<PurchaseItem> items = new ArrayList<>();

        for (BasketLine line: basket.getLines()){
            Product product = line.getProduct();
            items.add(new PurchaseItem(product, line.getAmount(), basket.getCompany().getSellingPrice(product)));
        }

        double average = getAverage(items);

        for (PurchaseItem item: List.copyOf(items)){
            if (item.getProduct().getDeliveryTime() > average){
                orders.add(new Order(List.of(item), basket.getShippingMethod(), new ArrayList<>(basket.getServices()), currentDate));
                items.remove(item);
            }
        }

        orders.add(new Order(items, basket.getShippingMethod(), new ArrayList<>(basket.getServices()), currentDate));

        return orders;
    }


    @Override
    public String toString(){
        return "PRAZO";
    }
}