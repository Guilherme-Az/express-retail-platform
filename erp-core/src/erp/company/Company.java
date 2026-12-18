package erp.company;

import erp.product.Product;
import erp.client.Client;
import erp.company.ProductNotAvailableException;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import java.io.Serial;
import java.io.Serializable;
import java.util.Locale;

public class Company implements Serializable{
    @Serial
    private final static long serialVersionUID = 202608261200L;

    private final int _id;
    private String _name;
    private List<Stock> _stock;
    private Map<String, Client> _clients;

    public Company(int id, String name){
        _id = id;
        _name = name; 
        _stock = new ArrayList<>();
        _clients = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    }

    public int getId(){
        return _id;
    }

    public String getName(){
        return _name;
    }

    public void setName(String name){
        _name = name;
    }

    private Stock findStock(Product product){
        for (Stock s: _stock){
            if (s.getProduct().equals(product)){
                return s;
            }
        }
        return null;
    }

    public Stock getStock(Product product) throws ProductNotAvailableException{
        Stock stock = findStock(product);
        if (stock == null || stock.getAvailableUnits() == 0){
            throw new ProductNotAvailableException(_id, product.getId());
        }
        return stock;
    }

    public Collection<Client> getClients(){
        return Collections.unmodifiableCollection(_clients.values());
    }

    public void addClient(Client client){
        _clients.put(client.getEmail(), client);
    }

    public double getSellingPrice(Product product) throws ProductNotAvailableException {
        return sellingPrice(getStock(product));
    }

    private double sellingPrice(Stock s) {
        return Math.round(s.getProduct().calculateRecommendedPrice() * s.getFactor() * 100) / 100.0;
    }

    public Collection<String> getProductsDescription(){
        List<Stock> sorted = new ArrayList<>(_stock);
        sorted.sort(Comparator.comparingInt(s -> s.getProduct().getId()));

        Collection<String> productsDescription = new ArrayList<>();

        for (Stock s: sorted){
            if (s.getAvailableUnits() == 0){
                continue; // Se não houver unidades não aparece
            }
            productsDescription.add(_id + " - " + s.getProduct().getId() + " - " + s.getAvailableUnits() + 
                                    " - " + s.getFactor() + " - " + String.format(Locale.US, "%.2f", sellingPrice(s)));
        }

        return productsDescription;
    }

    public boolean changeInventory(Product product, int units, double factor){
        if (factor <= 0){
            return false;
        }

        Stock stock = findStock(product);
        if (stock == null){
            if (units <= 0){
                return false;
            }
            _stock.add(new Stock(product, units, factor));
            return true;
        }

        if (stock.getAvailableUnits() + units < 0){
            return false;
        }

        stock.addUnits(units);
        stock.setFactor(factor);
        return true;
    }

    @Override
    public String toString(){
        return _id + " - " + _name;
    }

    @Override
    public boolean equals(Object obj){
        if (!(obj instanceof Company)){
            return false;
        }
        return ((Company) obj).getId() == _id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(_id);
    }
}