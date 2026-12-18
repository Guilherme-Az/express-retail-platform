package erp.app.client;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.exceptions.ClientRegistrationFailedException;
import erp.client.InvalidClientRegistrationException;

/** Registers a client. The e-mail address is its identifier, so it must be new. */
class DoRegisterClient extends Command<ErpManager> {

    DoRegisterClient(ErpManager receiver) {
        super(Label.REGISTER_CLIENT, receiver);
        addStringField("name", Prompt.clientName());
        addStringField("email", Prompt.clientEMail());
    }

    @Override
    protected final void execute() throws CommandException {
        try{
            String email = stringField("email");
            String name = stringField("name");
            email = _receiver.getErp().registerClient(email, name);
            _display.popup(Message.registrationSuccessful(email));
        } catch (InvalidClientRegistrationException e){
            throw new ClientRegistrationFailedException(e.getName(), e.getEmail());
        }
    }
}
