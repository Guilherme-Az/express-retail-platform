package erp.client;

import java.io.Serializable;
import java.io.Serial;

public class Notification implements Serializable{
    @Serial
    private static final long serialVersionUID = 202608261200L;

    private final NotificationSubject _subject;
    private final String _text;

    public Notification(NotificationSubject subject, String text){
        _subject = subject;
        _text = text;
    }

    public NotificationSubject getSubject(){
        return _subject;
    }

    public String getText(){
        return _text;
    }

    @Override
    public String toString(){
        return _subject + ": " + _text;
    }
}