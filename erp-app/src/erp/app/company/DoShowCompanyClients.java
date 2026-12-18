package erp.app.company;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.exceptions.UnknownCompanyKeyException;
import erp.company.UnknownCompanyException;
/**
 * Shows the clients that have bought from a company, ordered by identifier
 * (their e-mail address).
 */
class DoShowCompanyClients extends Command<ErpManager> {

    DoShowCompanyClients(ErpManager receiver) {
        super(Label.SHOW_COMPANY_CLIENTS, receiver);
        addIntegerField("id", Prompt.companyId());
    }

    @Override
    protected final void execute() throws CommandException {
        try{
            int id = integerField("id");
            _display.popup(_receiver.getErp().getCompanyClients(id));
        } catch (UnknownCompanyException e){
            throw new UnknownCompanyKeyException (e.getId());
        }
    }

}
