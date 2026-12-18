package erp.purchase;

import erp.product.Product;
import java.io.Serial;
import java.io.Serializable;

public class PurchaseItem implements Serializable{

    @Serial
    private static final long serialVersionUID = 202608261200L;

    private final Product _product;
    private final int _amount;
    private final double _price;

    public PurchaseItem(Product product, int amount, double price){
        _product = product;
        _amount = amount;
        _price = price;
    }

    public Product getProduct(){
        return _product;
    }

    public int getAmount(){
        return _amount;
    }

    public double getPrice(){
        return _price;
    }

    public double getTotalPrice(){
        return _price * _amount;
    }
}