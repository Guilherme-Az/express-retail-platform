package erp.app.company;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.exceptions.UnknownCompanyKeyException;
import erp.company.UnknownCompanyException;

/**
 * Shows one company, given its identifier.
 */
class DoShowCompany extends Command<ErpManager> {

    DoShowCompany(ErpManager receiver) {
        super(Label.SHOW_COMPANY, receiver);
        addIntegerField("id", Prompt.companyId());
    }

    @Override
    protected final void execute() throws CommandException {
        try{
            int id = integerField("id");
            _display.popup(_receiver.getErp().getCompany(id));
        } catch (UnknownCompanyException e){
            throw new UnknownCompanyKeyException (e.getId());
        }
        
    }

}
