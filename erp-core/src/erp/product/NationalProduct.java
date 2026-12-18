package erp.product;

public class NationalProduct extends Product {

    public NationalProduct(int id, String name, int basePrice, Category category, int deliveryTime){
        super(id, name, basePrice, category, deliveryTime);
    }

    @Override
    public double calculateRecommendedPrice(){
        int units = getUnits();
        if (units > 10000){
            return 90 * getBasePrice() / 100.0;
        } else if (units < 100){
            return 130 * getBasePrice() / 100.0;
        } else{
            return getBasePrice();
        }
    }

    @Override
    public String getProductType(){
        return "NACIONAL";
    }

    @Override
    public String toString(){
        return super.toString();
    }
}