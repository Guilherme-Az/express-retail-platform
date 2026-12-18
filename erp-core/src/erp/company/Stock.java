package erp.company;

import erp.product.Product;
import java.io.Serial;
import java.io.Serializable;

public class Stock implements Serializable{
    @Serial

    private static final long serialVersionUID = 202608261200L;
    private final Product _product;
    private int _availableUnits;
    private double _factor;

    public Stock(Product product, int availableUnits, double factor){
        _product = product;
        _availableUnits = availableUnits;
        _factor = factor;
        product.addUnits(availableUnits);
    }

    public Product getProduct(){
        return _product;
    }

    public int getAvailableUnits(){
        return _availableUnits;
    }

    public void setAvailableUnits(int availableUnits){
        addUnits(availableUnits - _availableUnits);
    }

    public double getFactor(){
        return _factor;
    }

    public void setFactor(double factor){
        _factor = factor;
    }

    public void addUnits(int units){
        _availableUnits += units;
        _product.addUnits(units);
    }
}