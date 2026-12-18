package erp;

import erp.exceptions.*;
import erp.product.*;
import erp.company.*;
import erp.client.*;
import java.io.*;

/**
 * The façade of the ERP core: the single entry point through which the
 * application interacts with the domain.
 *
 * <p><b>Façade</b> pattern.</p>
 */
public class ErpManager {

    /** The object doing all the actual work. */
    private Erp _erp = new Erp();

    // --- persistence -------------------------------------------------------

    public void save() throws MissingFileAssociationException, IOException {
        if (!_erp.hasChanged()) return;
        String filename = _erp.getFilename();
        if (filename == null) throw new MissingFileAssociationException();
        try (var oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(filename)))) {
            oos.writeObject(_erp);
            _erp.setChanged(false);
        }
    }

    public void saveAs(String filename) throws MissingFileAssociationException, IOException {
        _erp.setFilename(filename);
        save();
    }

    public void importFile(String filename) throws ImportFileException {
        try {
            _erp.importFile(filename);
        } catch (UnrecognizedEntryException | IOException | InvalidCompanyNameException
                | InvalidClientRegistrationException | InvalidProductException 
                | UnknownCompanyException | UnknownProductException e) {
            throw new ImportFileException(filename, e);
        }
    }

    public void load(String filename) throws UnavailableFileException {
        try (var ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(filename)))) {
            _erp = (Erp) ois.readObject();
            _erp.setFilename(filename); // update filename
            _erp.setChanged(false);
        } catch (IOException | ClassNotFoundException _) {
            throw new UnavailableFileException(filename);
        }
    }

    public Erp getErp(){
        return _erp;    
    }

    public void advanceDate(int days){
        _erp.advanceDate(days);
    }

    public void reset(){
        _erp = new Erp();
    }
}
