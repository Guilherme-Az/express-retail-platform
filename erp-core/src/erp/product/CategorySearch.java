package erp.product;

import java.io.Serial;

public class CategorySearch implements Search{
    @Serial
    private static final long serialVersionUID = 202608261200L;
    
    @Override
    public String criterion(){
        return "CATEGORIA";
    }

    @Override
    public boolean matches(Product product, String term){
        return term != null && product.getCategory().name().equalsIgnoreCase(term);
    }
}