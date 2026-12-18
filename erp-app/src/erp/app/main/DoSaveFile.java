package erp.app.main;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.forms.Form;
//FIXME maybe import classes
import java.io.IOException;
import erp.exceptions.MissingFileAssociationException;

/**
 * Saves the current state of the application to a file using the serialization
 * mechanism. If no file is currently associated with the application, asks the user for
 * the name of the file to save to.
 */
class DoSaveFile extends Command<ErpManager> {

    DoSaveFile(ErpManager receiver) {
        super(Label.SAVE_FILE, receiver);
	//FIXME maybe define fields
    }

    @Override
    protected final void execute() {
        //FIXME implement command
        try {
			_receiver.save();
		} catch (MissingFileAssociationException _) {
			try {
				_receiver.saveAs(Form.requestString(Prompt.newSaveAs()));
			} catch (MissingFileAssociationException | IOException e) {
				e.printStackTrace();   // not tested
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
    }

}
