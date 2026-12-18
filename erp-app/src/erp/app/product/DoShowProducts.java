package erp.app.product;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Shows every product, ordered by identifier.
 */
class DoShowProducts extends Command<ErpManager> {

    DoShowProducts(ErpManager receiver) {
        super(Label.SHOW_PRODUCTS, receiver);
    }

    @Override
    protected final void execute() {
        _display.popup(_receiver.getErp().getProducts());
    }

}
