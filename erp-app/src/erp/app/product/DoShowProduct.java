package erp.app.product;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.exceptions.UnknownProductKeyException;
import erp.product.UnknownProductException;

/**
 * Shows one product, given its identifier.
 */
class DoShowProduct extends Command<ErpManager> {

    DoShowProduct(ErpManager receiver) {
        super(Label.SHOW_PRODUCT, receiver);
        addIntegerField("id", Prompt.productId());
    }

    @Override
    protected final void execute() throws CommandException {
        try{
            int id = integerField("id");
            _display.popup(_receiver.getErp().getProduct(id));
        } catch (UnknownProductException e){
            throw new UnknownProductKeyException(e.getId());
        } 
    }

}
