package erp.app.purchase;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.purchase.Purchase;


/**
 * Shows every purchase (its summary line only), ordered by identifier.
 */
class DoShowPurchases extends Command<ErpManager> {

    DoShowPurchases(ErpManager receiver) {
        super(Label.SHOW_PURCHASES, receiver);
    }

    @Override
    protected final void execute() {
        for (Purchase p: _receiver.getErp().getPurchases()){
            _display.popup(p.show());
        }
    }

}
