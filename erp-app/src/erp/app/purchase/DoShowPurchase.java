package erp.app.purchase;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.purchase.UnknownPurchaseException;
import erp.app.exceptions.UnknownPurchaseKeyException;


/** Shows a purchase followed by each of its orders in detail. */
class DoShowPurchase extends Command<ErpManager> {

    DoShowPurchase(ErpManager receiver) {
        super(Label.SHOW_PURCHASE, receiver);
        addIntegerField("purchaseId", Prompt.purchaseId());
    }

    @Override
    protected final void execute() throws CommandException {
        try{
            int purchaseId = integerField("purchaseId");
            _display.popup(_receiver.getErp().getPurchase(purchaseId));
        } catch (UnknownPurchaseException e){
            throw new UnknownPurchaseKeyException(e.getId());
        }
    }

}
