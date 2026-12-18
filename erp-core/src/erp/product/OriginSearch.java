package erp.product;

import java.io.Serial;

public class OriginSearch implements Search{
    @Serial
    private static final long serialVersionUID = 202608261200L;
    
    @Override
    public String criterion(){
        return "ORIGEM";
    }

    @Override
    public boolean matches(Product product, String term){
        if (product instanceof ImportedProduct){
            return term != null && ((ImportedProduct) product).getOrigin().equalsIgnoreCase(term);
        }
        return false;
    }
}