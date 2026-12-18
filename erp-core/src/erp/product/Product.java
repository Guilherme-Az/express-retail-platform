package erp.product;

import java.io.Serial;
import java.io.Serializable;
import java.util.Locale;

public abstract class Product implements Serializable{
    @Serial
    private static final long serialVersionUID = 202608261200L;

    private final int _id;
    private String _name;
    private int _basePrice;
    private Category _category;
    private int _deliveryTime;
    private int _units;

    public Product(int id, String name, int basePrice, Category category, int deliveryTime){
        _id = id;
        _name = name;
        _basePrice = basePrice;
        _category = category;
        _deliveryTime = deliveryTime;
        _units = 0;
    }

    public int getId() {
        return _id;
    }

    public String getName() {
        return _name;
    }

    public void setName(String name) {
        _name = name;
    }

    public int getBasePrice() {
        return _basePrice;
    }

    public void setBasePrice(int basePrice) {
        _basePrice = basePrice;
    }

    public Category getCategory() {
        return _category;
    }

    public void setCategory(Category category) {
        _category = category;
    }

    public int getDeliveryTime() {
        return _deliveryTime;
    }

    public void setDeliveryTime(int deliveryTime) {
        _deliveryTime = deliveryTime;
    }

    public int getUnits(){
        return _units;
    }

    public void addUnits(int units){
        _units += units;
    }

    public void removeUnits(int units){
        _units -= units;
    }

    public abstract double calculateRecommendedPrice();

    public abstract String getProductType();

    @Override 
    public String toString(){
        return getId() + " - " + getProductType() + " - " + getName() + " - " + getCategory() + " - " 
            + String.format(Locale.US, "%.2f", (double) getBasePrice()) + " - " + 
            String.format(Locale.US, "%.2f", calculateRecommendedPrice()) + " - " + getDeliveryTime() + " - " + getUnits();
    }

    @Override
    public boolean equals(Object obj){
        if (!(obj instanceof Product)){
            return false;
        } 
        return ((Product) obj).getId() == _id;
    }

    @Override
    public int hashCode(){
        return Integer.hashCode(_id);
    }
}