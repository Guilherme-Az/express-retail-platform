package erp.app.basket;

import erp.ErpManager;
import erp.basket.Basket;
import pt.tecnico.uilib.menus.CommandException;
import erp.company.InsufficientInventoryException;
import erp.company.ProductNotAvailableException;
import erp.app.exceptions.NotEnoughInventoryException;
import erp.app.exceptions.ProductNotSuppliedException;
import erp.purchase.UnknownPurchaseException;
import erp.app.exceptions.UnknownPurchaseKeyException;

/**
 * Turns the basket into a purchase, shows it, and closes the menu.
 *
 * <p>Only offered once the basket has lines and a modality. If some product ran
 * out since it was added, the checkout fails without any effect and the menu
 * stays open, so the basket can be fixed and checked out again.</p>
 */
class DoCheckout extends BasketCommand {

    DoCheckout(ErpManager manager, Basket basket) {
        super(true, Label.CHECKOUT, manager, basket, b -> !b.isEmpty() && b.hasShippingMethod());
    }

    @Override
    protected final void execute() throws CommandException {
        try{
            int purchaseId = _manager.getErp().doCheckout(_receiver);
            _display.popup(_manager.getErp().getPurchase(purchaseId));
        } catch (InsufficientInventoryException e){
            throw new NotEnoughInventoryException(e.getProductId());
        } catch (ProductNotAvailableException e){
            throw new ProductNotSuppliedException(e.getCompanyId(), e.getProductId());
        } catch (UnknownPurchaseException e){
            throw new UnknownPurchaseKeyException(e.getId());
        }
    }

}
