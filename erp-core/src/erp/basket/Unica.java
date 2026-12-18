package erp.basket;

import java.io.Serializable;
import java.io.Serial;
import java.util.List;
import java.util.ArrayList;
import erp.purchase.PurchaseItem;
import erp.product.Product;
import erp.purchase.Order;
import erp.company.ProductNotAvailableException;

public class Unica implements DeliveryMode{
    @Serial
    private static final long serialVersionUID = 202608261200L;
    
    @Override
    public List<Order> createOrders(Basket basket, int currentDate) throws ProductNotAvailableException{
        List<Order> order = new ArrayList<>();
        List<PurchaseItem> items = new ArrayList<>();

        for (BasketLine line: basket.getLines()){
            Product product = line.getProduct();
            items.add(new PurchaseItem(product, line.getAmount(), basket.getCompany().getSellingPrice(product)));
        }

        order.add(new Order(items, basket.getShippingMethod(), new ArrayList<>(basket.getServices()), currentDate));

        return order;
    }

    @Override
    public String toString(){
        return "UNICA";
    }
}