package erp.app.product;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import pt.tecnico.uilib.forms.Form;
import erp.app.exceptions.ProductRegistrationFailedException;
import erp.product.Category;
import erp.product.InvalidProductException;

/**
 * Registers a product in the system's global registry. The extra fields of the
 * imported type are only asked for once that type is chosen, so a new product
 * type only adds its own branch here.
 */
class DoRegisterProduct extends Command<ErpManager> {

    DoRegisterProduct(ErpManager receiver) {
        super(Label.REGISTER_PRODUCT, receiver);
        addOptionField("type", Prompt.productType(), "NACIONAL", "IMPORTADO");
        addStringField("name", Prompt.productName());
        addIntegerField("basePrice", Prompt.basePrice());
        addOptionField("category", Prompt.productCategory(), "ALIMENTAR", "ELECTRONICA", "VESTUARIO");
        addIntegerField("deliveryTime", Prompt.baseDelay());
    }

    @Override
    protected final void execute() throws CommandException {
        try{
            String type = optionField("type");
            String name = stringField("name");
            int basePrice = integerField("basePrice");
            Category category = Category.valueOf(optionField("category"));
            int deliveryTime = integerField("deliveryTime");
            int id;

            if (type.equals("NACIONAL")){
                id = _receiver.getErp().registerNationalProduct(name, basePrice, category, deliveryTime);
            } 

            
            else if (type.equals("IMPORTADO")){
                Form form = new Form();
                form.addStringField("origin", Prompt.originCountry());
                form.addRealField("taxRate", Prompt.customsTax());
                form.parse();
                String origin = form.stringField("origin");
                double taxRate = form.realField("taxRate");
                id = _receiver.getErp().registerImportedProduct(name, basePrice, category, deliveryTime, origin, taxRate); 
            }

            else{
                throw new ProductRegistrationFailedException(name);
            }

            _display.popup(Message.registrationSuccessful(id));

        } catch (InvalidProductException e){
            throw new ProductRegistrationFailedException(e.getName());
        }
    }
}
