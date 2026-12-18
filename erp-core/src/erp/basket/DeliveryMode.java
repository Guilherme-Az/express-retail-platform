package erp.basket;

import java.io.Serializable;
import java.util.List;
import java.util.ArrayList;
import erp.purchase.Order;
import erp.company.ProductNotAvailableException;

public interface DeliveryMode extends Serializable{
    List<Order> createOrders(Basket basket, int currentDate) throws ProductNotAvailableException; 
}