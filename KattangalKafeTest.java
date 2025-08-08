import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class KattangalKafeTest {

    @Test
    void testOrderTotal() {
        KattangalKafe.Order order = new KattangalKafe.Order();
        order.addItem(new KattangalKafe.MenuItem("Chai", 10), 2);
        order.addItem(new KattangalKafe.MenuItem("Vada", 12), 3);
        assertEquals(56.0, order.calculateTotal());
    }

    @Test
    void testKOTGeneration() {
        KattangalKafe.Order order = new KattangalKafe.Order();
        order.addItem(new KattangalKafe.MenuItem("Chai", 10), 2);
        KattangalKafe.KitchenOrderTicket kot = order.finalizeOrder();
        assertEquals(KattangalKafe.OrderStatus.CONFIRMED, order.getStatus());
        assertEquals(KattangalKafe.KOTStatus.QUEUED, kot.getStatus());
        assertEquals(1, kot.getItems().size());
    }

    @Test
    void testKOTLifecycle() {
        KattangalKafe.Order order = new KattangalKafe.Order();
        order.addItem(new KattangalKafe.MenuItem("Chai", 10), 2);
        KattangalKafe.KitchenOrderTicket kot = order.finalizeOrder();
        kot.startPreparation();
        assertEquals(KattangalKafe.KOTStatus.IN_PROGRESS, kot.getStatus());
        kot.markAsReady();
        assertEquals(KattangalKafe.KOTStatus.READY_FOR_SERVING, kot.getStatus());
        kot.markAsServed();
        assertEquals(KattangalKafe.KOTStatus.SERVED, kot.getStatus());
    }

    @Test
    void testInvalidStateTransition() {
        KattangalKafe.KitchenOrderTicket kot = 
            new KattangalKafe.KitchenOrderTicket(
                List.of(new KattangalKafe.OrderItem(
                    new KattangalKafe.MenuItem("Tea", 10), 1)));
        assertThrows(IllegalStateException.class, kot::markAsReady);
    }

    @Test
    void testKOTFiltering() {
        KattangalKafe.KitchenManager manager = new KattangalKafe.KitchenManager();

        KattangalKafe.KitchenOrderTicket kot1 = 
            new KattangalKafe.KitchenOrderTicket(
                List.of(new KattangalKafe.OrderItem(
                    new KattangalKafe.MenuItem("Tea", 10), 1)));
        KattangalKafe.KitchenOrderTicket kot2 = 
            new KattangalKafe.KitchenOrderTicket(
                List.of(new KattangalKafe.OrderItem(
                    new KattangalKafe.MenuItem("Vada", 12), 2)));
        kot2.startPreparation();
        kot2.markAsReady();

        manager.addKOT(kot1);
        manager.addKOT(kot2);

        List<KattangalKafe.KitchenOrderTicket> readyList = manager.getReadyToServeKOTs();
        assertEquals(1, readyList.size());
        assertEquals(KattangalKafe.KOTStatus.READY_FOR_SERVING, readyList.get(0).getStatus());
    }
}