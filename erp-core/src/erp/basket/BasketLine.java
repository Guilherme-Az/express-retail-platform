package erp.basket;

import erp.product.Product;
import java.io.Serial;
import java.io.Serializable;

public class BasketLine implements Serializable{
    @Serial
    private static final long serialVersionUID = 202608261200L;
    
    private final Product _product;
    private int _amount;

    public BasketLine(Product product, int amount){
        _product = product;
        _amount = amount;
    }

    public Product getProduct(){
        return _product;
    }

    public int getAmount(){
        return _amount;
    }

    public void setAmount(int amount){
        _amount = amount;
    }

    public void addAmount(int units){
        _amount += units;
    }
}