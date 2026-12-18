    package erp;

    import erp.exceptions.*;
    import java.io.IOException;
    import java.io.Serializable;
    import java.io.BufferedReader;
    import java.nio.file.Files;
    import java.nio.file.Path;
    import java.util.Map;
    import java.util.TreeMap;
    import java.util.Collection;
    import java.util.Collections;
    import java.util.List;
    import java.util.ArrayList;
    import java.util.Comparator;
    

    import erp.company.*;
    import erp.client.*;
    import erp.product.*;
    import erp.basket.*;
    import erp.purchase.*;

    /** The whole ERP system: holds all the state and the domain logic. */
    public class Erp implements Serializable {

        @java.io.Serial
        private static final long serialVersionUID = 202608261200L;

        private transient boolean _changed = false;

        private String _filename = null;

        private int _date = 1;

        private TreeMap<Integer, Company> _companies = new TreeMap<>();
        private Map<String, Client> _clients = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        private TreeMap<Integer, Product> _products = new TreeMap<>();
        private TreeMap<Integer, Purchase> _purchases = new TreeMap<>();
        private TreeMap<String, ShippingMethod> _shippingMethods = new TreeMap<>();
        private List<Purchase> _pendingPurchases = new ArrayList<>();

        public Erp(){
            registerShippingMethod("NORMAL", 3, 3);
            registerShippingMethod("EXPRESSO", 8, 1);
            setChanged(false);
        }

        public void setChanged(boolean changed){
            _changed = changed;
        }

        public void change(){
            _changed = true;
        }

        public boolean hasChanged(){
            return _changed;
        }

        public String getFilename(){
            return _filename;
        }

        public void setFilename(String filename){
            _filename = filename;
            _changed = true;
        }

        public int getDate(){
            return _date;
        }

        /**
         * Advances the current date by the given number of days, one day at a time.
         * Notifies the client the day before and on the delivery date of their order,
         * marking orders as delivered and discarding purchases with no pending orders.
         * Does nothing if days is not positive.
         *
         * @param days number of days to advance
         */
        public void advanceDate(int days){
            if (days <= 0) return;
            for (int i = 0; i < days; i++){
                _date++;
                for(Purchase purchase: List.copyOf(_pendingPurchases)){
                    boolean canBeRemoved = true;
                    for (Order o: purchase.getOrders()){
                        if (o.delivered()){
                            continue;
                        }

                        if (getDate() == o.getDeliveryDate() - 1){
                            NotificationSubject subject = NotificationSubject.ENTREGA_AMANHA;
                            Notification notification = new Notification(subject, o.showOrderForNotification(purchase.getId()));
                            purchase.getClient().notifyClient(notification);
                            canBeRemoved = false;
                        } 
                        
                        else if (getDate() == o.getDeliveryDate()){
                            NotificationSubject subject = NotificationSubject.ENTREGUE;
                            Notification notification = new Notification(subject, o.showOrderForNotification(purchase.getId()));
                            purchase.getClient().notifyClient(notification);
                            o.deliver();
                        } 
                        
                        else if (getDate() < o.getDeliveryDate()){
                            canBeRemoved = false;
                        }
                        
                    }

                    if (canBeRemoved){
                        _pendingPurchases.remove(purchase);
                    }
                }
            }
            change();
        }

        /**
         * Imports data from the given file.
         *
         * @param filename path to the file to import
         * @throws IOException if an error occurs while reading the file
         * @throws UnrecognizedEntryException if an entry in the file is not recognized
         * @throws InvalidCompanyNameException if the company name is invalid
         * @throws InvalidClientRegistrationException if the client name or email is invalid
         * @throws InvalidProductException if the product name, base price or category is invalid
         * @throws UnknownCompanyException if the company does not exist
         * @throws UnknownProductException if the product does not exist
         */
        public void importFile(String filename) throws IOException, UnrecognizedEntryException,
            InvalidCompanyNameException, InvalidClientRegistrationException, InvalidProductException, 
            UnknownCompanyException, UnknownProductException{

        try (BufferedReader in = Files.newBufferedReader(Path.of(filename))) { 
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] f = line.split(":");
                switch (f[0]) {
                    case "RATE" -> registerShippingMethod(f[1], Integer.parseInt(f[2]), Integer.parseInt(f[3]));
                    case "COMPANY" -> registerCompany(f[1]);
                    case "CLIENT" -> registerClient(f[2], f[1]); // ficheiro: nome:email
                    case "NATIONAL" -> registerNationalProduct(f[1], Integer.parseInt(f[2]),
                            Category.valueOf(f[3]), Integer.parseInt(f[4]));
                    case "IMPORTED" -> registerImportedProduct(f[1], Integer.parseInt(f[2]),
                            Category.valueOf(f[3]), Integer.parseInt(f[4]),
                            f[5], Double.parseDouble(f[6]));
                    case "SUPPLY" -> updateInventory(Integer.parseInt(f[1]), Integer.parseInt(f[2]),
                            Integer.parseInt(f[3]), Double.parseDouble(f[4]));
                    default -> throw new UnrecognizedEntryException(line);
                    }
                }
            }
        }


        /**
         * Validates the company name.
         * 
         * @param name company name to validate
         * @throws InvalidCompanyNameException if the name is null or blank
         */
        private void validateCompany(String name) throws InvalidCompanyNameException{
            if (name == null || name.isBlank()){
                throw new InvalidCompanyNameException(name);
            }
        }

        
        /**
         * Registers a new company.
         * 
         * @param name company name to register
         * @return ID assigned to the company 
         * @throws InvalidCompanyNameException if the name is invalid
         */
        public int registerCompany(String name) throws InvalidCompanyNameException{
            validateCompany(name);
            int id = _companies.isEmpty() ? 1 : _companies.lastKey() + 1; 
            
            Company company = new Company(id, name);
            _companies.put(company.getId(), company);
            change(); 
            return company.getId();
        }

        
        /**
         * Finds the company by its ID.
         * 
         * @param id company ID
         * @return the company with the given ID
         * @throws UnknownCompanyException if no company exists with the given ID
         */
        public Company getCompany(int id) throws UnknownCompanyException{
            Company company = _companies.get(id);
            if (company == null){
                throw new UnknownCompanyException(id);
            }
            return company;
        }

        
        /**
         * Lists all companies sorted by ID.
         * 
         * @return unmodifiable collection with all companies
         */
        public Collection<Company> getCompanies(){
            return Collections.unmodifiableCollection(_companies.values());
        }

        
        /**
         * Retrieves all clients from the company with the given ID.
         * 
         * @param id company id
         * @return unmodifiable collection of the company's clients
         * @throws UnknownCompanyException if no company exists with the given ID
         */
        public Collection<Client> getCompanyClients(int id) throws UnknownCompanyException{
            Company company = _companies.get(id);
            if (company == null){
                throw new UnknownCompanyException(id);
            }

            return Collections.unmodifiableCollection(company.getClients());
        }

        
        /**
         * Retrieves all product descriptions from the company with the given ID.
         * 
         * @param id company ID
         * @return unmodifiable collection of the company's product descriptions
         * @throws UnknownCompanyException if no company exists with the given ID
         */
        public Collection<String> getCompanyProducts(int id) throws UnknownCompanyException{
            Company company = _companies.get(id);
            if (company == null){
                throw new UnknownCompanyException(id);
            }

            return Collections.unmodifiableCollection(company.getProductsDescription());
        }

        
        /**
         * Registers a new client.
         * 
         * @param email client email
         * @param name client name
         * @return email of the registered client
         * @throws InvalidClientRegistrationException if the name or email is invalid, or if a client with the given email already exists
         */
        public String registerClient(String email, String name) throws InvalidClientRegistrationException{
            if (name == null || name.isBlank() || email == null || email.isBlank()){
                throw new InvalidClientRegistrationException(name, email);
            }

            if (_clients.containsKey(email)){
                throw new InvalidClientRegistrationException(name, email);
            }

            Client client = new Client(email, name);
            _clients.put(client.getEmail(), client);
            change();
            return client.getEmail();
        }

        
        /**
         * Finds the client by its email.
         * 
         * @param email client email
         * @return client with the given email
         * @throws UnknownClientException if no client exists with the given email
         */
        public Client getClient(String email) throws UnknownClientException{
            Client client = _clients.get(email);
            if(client == null){
                throw new UnknownClientException(email);
            }
            return client;
        }

        
        /**
         * Lists all clients sorted by name and email.
         * 
         * @return collection with all clients
         */
        public Collection<Client> getClients(){
            List<Client> sorted = new ArrayList<>(_clients.values());
            sorted.sort(Comparator.comparing(Client::getName, String.CASE_INSENSITIVE_ORDER)
                                .thenComparing(Client::getEmail, String.CASE_INSENSITIVE_ORDER));
            return sorted;
        }

        
        /**
         * Validates the product name, base price and category.
         * 
         * @param name product name to validate
         * @param basePrice base price to validate
         * @param category category to validate
         * @throws InvalidProductException if the name is null or blank, the base price is not positive or the category is null
         */
        private void validateProduct(String name, int basePrice, Category category) throws InvalidProductException{
            if (name == null || name.isBlank()){ // O nome é uma String não vazia
                throw new InvalidProductException(name);
            }

            if (basePrice <= 0){
                throw new InvalidProductException(name);
            }

            if (category == null){
                throw new InvalidProductException(name);
            }
        }

        
        /**
         * Registers a national product.
         * 
         * @param name product name
         * @param basePrice product base price
         * @param category product category
         * @param deliveryTime product delivery time
         * @return ID assigned to the registered product
         * @throws InvalidProductException if the product to register is invalid
         */
        public int registerNationalProduct(String name, int basePrice, Category category, int deliveryTime) throws InvalidProductException{
            validateProduct(name, basePrice, category);

            int id = _products.isEmpty() ? 1 : _products.lastKey() + 1;

            Product product = new NationalProduct(id, name, basePrice, category, deliveryTime);
            _products.put(product.getId(), product);
            change();
            return id;
        }

        
        /**
         * Registers an imported product.
         * 
         * @param name product name
         * @param basePrice product base price
         * @param category product category
         * @param deliveryTime product delivery time
         * @param origin product origin
         * @param taxRate product tax rate
         * @return ID assigned to the registered product
         * @throws InvalidProductException if the product is invalid, the origin is null or blank, or the tax rate is negative
         */
        public int registerImportedProduct(String name, int basePrice, Category category, int deliveryTime, String origin, double taxRate) throws InvalidProductException{
            validateProduct(name, basePrice, category);

            if (origin == null || origin.isBlank() || taxRate < 0){
                throw new InvalidProductException(name);
            }

            int id = _products.isEmpty() ? 1 : _products.lastKey() + 1;

            Product product = new ImportedProduct(id, name, basePrice, category, deliveryTime, origin, taxRate);
            _products.put(product.getId(), product);
            change();
            return id;
        }

        
        /**
         * Finds the product by its ID.
         * 
         * @param id product ID
         * @return the product with the given ID
         * @throws UnknownProductException if no product exists with the given ID
         */
        public Product getProduct(int id) throws UnknownProductException{
            Product product = _products.get(id);
            if(product == null){ 
                throw new UnknownProductException(id);
            }
            return product;
        }

        
        /**
         * Lists all products sorted by ID.
         * 
         * @return unmodifiable collection with all products
         */      
        public Collection<Product> getProducts(){
            return Collections.unmodifiableCollection(_products.values());
        }


        /**
         * Updates the company's inventory.
         * @param companyId company ID
         * @param productId product ID
         * @param units units to add to the company's inventory (or remove if negative)
         * @param factor multiplicative factor to apply to the company's stock
         * @return true if the inventory was changed, false otherwise
         * @throws UnknownCompanyException if no company exists with the given ID
         * @throws UnknownProductException if no product exists with the given ID
         */
        public boolean updateInventory(int companyId, int productId, int units, double factor) throws UnknownCompanyException, UnknownProductException{
            Company company = getCompany(companyId);
            Product product = getProduct(productId);

            boolean hasChanged = company.changeInventory(product, units, factor);
            if (hasChanged){
                change();
            }
            return hasChanged;
        }

        
        /**
         * Searches for products matching the given criterion and term.
         * The search can be performed by product name, category or origin.
         * Returns an empty collection if the criterion is null or unrecognized.
         * 
         * @param criterion search criterion (name, category or origin)
         * @param term term to search for
         * @return collection of products matching the search term
         */
        public Collection<Product> performSearch(String criterion, String term){
            Collection<Product> productsFound = new ArrayList<>();

            if (criterion == null){
                return productsFound;
            }
            
            Search search = switch (criterion.toUpperCase()){
                case "NOME" -> new NameSearch();
                case "CATEGORIA" -> new CategorySearch();
                case "ORIGEM" -> new OriginSearch();
                default -> null;
            };

            if (search == null){
                return productsFound;
            }

            for (Product product: _products.values()){
                if (search.matches(product, term)){
                    productsFound.add(product);
                }
            }

            return productsFound;
        }

        
        /**
         * Finds the basket by the company ID and the client email.
         * Creates a new basket if one does not exist.
         * 
         * @param companyId company ID
         * @param email client email
         * @return the existing basket or a newly created one
         * @throws UnknownClientException if no client exists with the given email
         * @throws UnknownCompanyException if no company exists with the given ID
         */
        public Basket getBasket(int companyId, String email) throws UnknownClientException, UnknownCompanyException{
            Client client = getClient(email);

            Basket basket = client.getBasket(companyId);

            if (basket == null){
                basket = new Basket(client, getCompany(companyId));
                client.addBasket(basket);
                change();
            }
            return basket;
        }

        
        /**
         * Registers a new shipping method.
         * Does nothing if the name is null or blank.
         * 
         * @param name shipping method's name
         * @param fee fee to pay
         * @param time delivery time
         */
        public void registerShippingMethod(String name, int fee, int time){
            if (name == null || name.isBlank()){
                return;
            }
            ShippingMethod shippingMethod = new ShippingMethod(name, fee, time);
            _shippingMethods.put(name, shippingMethod);
            change();
        }
        

        /**
         * Lists all shipping method names sorted alphabetically.
         * 
         * @return unmodifiable collection with all shipping method names
         */
        public Collection<String> getShippingMethodNames(){
            return Collections.unmodifiableCollection(_shippingMethods.keySet());
        }


        /**
         * Sets the basket's shipping method.
         * If no shipping method has the given name, the basket is left unchanged.
         * 
         * @param basket basket whose shipping method is set
         * @param name shipping method's name
         */
        public void selectShippingMethod(Basket basket, String name){
            ShippingMethod shippingMethod = _shippingMethods.get(name);
            if (shippingMethod != null){
                basket.setShippingMethod(shippingMethod);
            }
            change();
        }


        /**
         * Adds an additional service to the basket.
         * If no additional service has the given key, the basket is left unchanged.
         * 
         * @param basket basket where is going to be added the service
         * @param key additional service's key
         */
        public void addService(Basket basket, String key){
            for (AdditionalService service : AdditionalService.values()) {
                if (service.name().equals(key)) {
                    basket.addService(service);
                    change();
                    return;
                }
            }
        }

        /**
         * Returns a string representation of the given basket's contents.
         * 
         * @param basket the basket whose contents will be shown
         * @return a string representation of the basket, or null if the basket is null
         */
        public String showBasket(Basket basket){
            if (basket == null){
                return null;
            }
            return basket.toString();
        }


        /**
         * Sets the basket's delivery mode.
         * If no delivery mode has the given name, the basket is left unchanged.
         * 
         * @param basket basket whose delivery mode is set
         * @param deliveryMode delivery mode choosen
         */
        public void setDeliveryMode(Basket basket, DeliveryMode deliveryMode){
            if (deliveryMode != null){
                basket.setDeliveryMode(deliveryMode);
            }
            change();
        }


        /**
         * Finds the purchase by its id.
         * 
         * @param purchaseId purchase ID
         * @return purchase with the given ID
         * @throws UnknownPurchaseException if no purchase exists with the given ID
         */
        public Purchase getPurchase(int purchaseId) throws UnknownPurchaseException{
            Purchase purchase = _purchases.get(purchaseId);
            if (purchase == null){
                throw new UnknownPurchaseException(purchaseId);
            }
            return purchase;
        }


        /**
         * Lists all purchases, sorted by its id.
         * 
         * @return unmodifiable collection with all purchases
         */
        public Collection<Purchase> getPurchases(){
            return Collections.unmodifiableCollection(_purchases.values());
        }


        /**
         * Checks the availability of the products int the basket.
         * Creates a purchase, generating its orders according to the selected delivery mode.
         * Updates the company's stock, the client's total spent and the company's client list.
         * Finally, it empties the basket.
         * 
         * @param basket the basket to checkout
         * @throws InsufficientInventoryException if there is insufficient stock for any product in the basket
         */
        public int doCheckout(Basket basket) throws InsufficientInventoryException, ProductNotAvailableException{
            for (BasketLine line: basket.getLines()){
                Product product = line.getProduct();
                Stock stock = basket.getCompany().getStock(product);

                if (stock.getAvailableUnits() < line.getAmount()){
                    throw new InsufficientInventoryException(product.getId());
                }
            }

            List<Order> orders = basket.getDeliveryMode().createOrders(basket, getDate());
            int id = _purchases.isEmpty() ? 1 : _purchases.lastKey() + 1; 
            
            Purchase purchase = new Purchase(id, basket.getClient(), basket.getCompany(), getDate(), orders);
            _purchases.put(id, purchase);
            _pendingPurchases.add(purchase);

            for (BasketLine line: basket.getLines()){
                Stock stock = basket.getCompany().getStock(line.getProduct());
                stock.addUnits(- line.getAmount());
            }

            for (Order o: orders){
               basket.getClient().addTotalSpent(o.getTotalPrice()); 
            }

            basket.getCompany().addClient(basket.getClient());

            basket.clear();

            change();

            return id;
        }


        /**
         * 
         */
        public Collection<Notification> getClientNotifications(String email) throws UnknownClientException{
            Client client = getClient(email);
            return Collections.unmodifiableCollection(client.getNotifications());
        }
    }