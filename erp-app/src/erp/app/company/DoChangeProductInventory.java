package erp.app.company;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.company.UnknownCompanyException;
import erp.product.UnknownProductException;
import erp.app.exceptions.UnknownCompanyKeyException;
import erp.app.exceptions.UnknownProductKeyException;
import erp.app.exceptions.ProductNotSuppliedException;

/**
 * Changes what a company holds of a product — the amount is added to its
 * inventory and the factor replaces the previous one — starting the supply if
 * the company did not offer the product yet.
 *
 * <p>Reaching zero units only makes the product unavailable at that company: the
 * product itself stays in the system.</p>
 */
class DoChangeProductInventory extends Command<ErpManager> {

    DoChangeProductInventory(ErpManager receiver) {
        super(Label.CHANGE_PRODUCT_INVENTORY, receiver);
        addIntegerField("companyId", Prompt.companyId());
        addIntegerField("productId", erp.app.product.Prompt.productId());
        addIntegerField("units", Prompt.amountToUpdate());
        addRealField("factor", Prompt.priceFactor());
    }

    @Override
    protected final void execute() throws CommandException {
        try{
            int companyId = integerField("companyId");
            int productId = integerField("productId");
            int units = integerField("units");
            double factor = realField("factor");

            boolean changed = _receiver.getErp().updateInventory(companyId, productId, units, factor);

            _display.popup(changed ? Message.supplySuccessful(companyId, productId) : Message.cannotChangeInventory(productId));        
        } catch (UnknownCompanyException e){
            throw new UnknownCompanyKeyException(e.getId());
        } catch (UnknownProductException e){
            throw new UnknownProductKeyException(e.getId());
        }
    }
}