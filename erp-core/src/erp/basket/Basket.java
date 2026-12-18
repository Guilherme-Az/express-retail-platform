package erp.basket;

import java.io.Serializable;
import erp.company.Company;
import erp.company.ProductNotAvailableException;
import erp.product.Product;
import erp.client.Client;
import erp.purchase.ShippingMethod;
import java.util.Map;
import java.util.TreeMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import java.util.Objects;

/**
 * A client's shopping basket at one company: what it intends to buy, and how it
 * wants the purchase shipped.
 *
 * <p>The basket menu is opened <em>over</em> a basket, so this class is the
 * receiver of every command in {@code erp.app.basket}. Its name and package are
 * fixed by that code; its content is yours to define.</p>
 */
public class Basket implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final Client _client;
    private final Company _company;
    private final Map<Integer, BasketLine> _lines;
    private DeliveryMode _deliveryMode;
    private ShippingMethod _shippingMethod;
    private List<AdditionalService> _services;

    public Basket(Client client, Company company){
        _client = client;
        _company = company;
        _deliveryMode = new Unica();
        _lines = new TreeMap<Integer, BasketLine>(); // Ordenado pelo productId
        _services = new ArrayList<>();
    }
    
    public Client getClient(){
        return _client;
    }

    public Company getCompany(){
        return _company;
    }

    public Collection<BasketLine> getLines(){
        return Collections.unmodifiableCollection(_lines.values());
    }

    public DeliveryMode getDeliveryMode(){
        return _deliveryMode;
    }

    public void setDeliveryMode(DeliveryMode deliveryMode){
        _deliveryMode = deliveryMode;
    }

    public ShippingMethod getShippingMethod(){
        return _shippingMethod;
    }

    public void setShippingMethod(ShippingMethod shippingMethod){
        _shippingMethod = shippingMethod;
    }

    public AddResult addProduct(Product product, int amount) throws ProductNotAvailableException{
        BasketLine line = _lines.get(product.getId());
        int currentUnits = (line == null) ? 0 : line.getAmount();

        if (currentUnits == 0 || amount > 0){
            int availableUnits = _company.getStock(product).getAvailableUnits(); // Lança ProductNotAvailableException se a empresa não tiver o produto
            if (amount > 0 && currentUnits + amount > availableUnits){
                return AddResult.NOT_ENOUGH_INVENTORY;
            }
        }

        if (currentUnits == 0 && amount <= 0){
            return AddResult.NOT_IN_BASKET;
        }

        if (currentUnits + amount <= 0){
            _lines.remove(product.getId());
            return AddResult.REMOVED;
        }

        if (currentUnits == 0){
            _lines.put(product.getId(), new BasketLine(product, amount));
        } else{
            line.addAmount(amount);
        }

        return AddResult.CHANGED;
    }

    public boolean isEmpty(){
        return _lines.isEmpty();
    }

    public boolean hasShippingMethod(){
        return _shippingMethod != null;
    }

    public int getAmount(Product product){
        BasketLine line = _lines.get(product.getId());
        return line == null ? 0 : line.getAmount();
    }

    public Collection<AdditionalService> getServices(){
        return Collections.unmodifiableCollection(_services);
    }

    public void addService(AdditionalService service){
        _services.addFirst(service);
    }

    public double getProductPrice(BasketLine line) throws ProductNotAvailableException{
        Product product = line.getProduct();
        return _company.getSellingPrice(product);
    }

    public double getLinePrice(BasketLine line) throws ProductNotAvailableException{
        return getProductPrice(line) * line.getAmount();
    }

    public double getTotalPrice() throws ProductNotAvailableException{
        double res = 0;
        for (BasketLine line: _lines.values()){
            res += getLinePrice(line);
        }
        return res;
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

    public void clear(){
        _lines.clear();
        _services.clear();
        _deliveryMode = new Unica();
        _shippingMethod = null;
    }


@Override
public boolean equals(Object obj){
        if (!(obj instanceof Basket)){
            return false;
        }
        return ((Basket) obj).getCompany().equals(_company) && ((Basket) obj).getClient().equals(_client);
}

@Override
    public int hashCode() {
        return Objects.hash(_client.getEmail(), _company.getId());
    }

    @Override
    public String toString(){
        try{
            String res = _client.getEmail() + " - " + _company.getId() + " - " + _deliveryMode + " - " +
                transportDescription() + " - " + String.format(Locale.US, "%.2f", getTotalPrice()) + "\n";

            for (BasketLine line : _lines.values()){
                Product product = line.getProduct();
                res += String.format(Locale.US, "  %d - %s - %d - %.2f - %.2f%n",
                        product.getId(), product.getName(), line.getAmount(),
                        getProductPrice(line), getLinePrice(line));
            }

            return res;
        } catch (ProductNotAvailableException e){
            throw new IllegalStateException(e);
        }
    }
}