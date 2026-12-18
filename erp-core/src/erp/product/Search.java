package erp.product;

import java.io.Serializable;

public interface Search extends Serializable{

    public String criterion();

    public boolean matches(Product product, String term);
}