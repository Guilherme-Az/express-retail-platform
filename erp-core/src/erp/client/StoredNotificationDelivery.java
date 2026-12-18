package erp.client;

import java.io.Serial;
import java.util.List;
import java.util.ArrayList;

public class StoredNotificationDelivery implements NotificationDelivery{
    @Serial
    private static final long serialVersionUID = 202608261200L;

    private final List<Notification> _notifications = new ArrayList<>();

    @Override
    public List<Notification> getNotifications(){
        return List.copyOf(_notifications);
    }

    @Override
    public void deliver(Notification notification){
        _notifications.add(notification);
    }
}