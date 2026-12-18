package erp.client;

import java.io.Serializable;
import java.util.List;

public interface NotificationDelivery extends Serializable{
    List<Notification> getNotifications();
    void deliver(Notification notification);
}