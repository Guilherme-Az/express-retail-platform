package erp.product;

public class ImportedProduct extends Product {
    private String _origin;
    private double _taxRate;

    public ImportedProduct(int id, String name, int basePrice, Category category, int deliveryTime, String origin, double taxRate){
        super(id, name, basePrice, category, deliveryTime);
        _origin = origin;
        _taxRate = taxRate;
    }

    public String getOrigin() {
        return _origin;
    }

    public void setOrigin(String origin) {
        _origin = origin;
    }

    public double getTaxRate() {
        return _taxRate;
    }

    public void setTaxRate(double taxRate) {
        _taxRate = taxRate;
    }

    @Override
    public double calculateRecommendedPrice(){
        return getBasePrice() * (100 + _taxRate) / 100;
    }

    @Override
    public String getProductType(){
        return "IMPORTADO";
    }

    @Override
    public String toString(){
        return super.toString() + " - " + _origin + " - " + _taxRate;
    }
}