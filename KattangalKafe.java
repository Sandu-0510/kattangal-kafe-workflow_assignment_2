import java.util.*;

public class KattangalKafe {

    public enum OrderStatus { OPEN, CONFIRMED }
    public enum KOTStatus { QUEUED, IN_PROGRESS, READY_FOR_SERVING, SERVED }

    public static class MenuItem {
        private String name;
        private double price;
        public MenuItem(String name, double price) { this.name = name; this.price = price; }
        public String getName() { return name; }
        public double getPrice() { return price; }
    }

    public static class OrderItem {
        private MenuItem menuItem;
        private int quantity;
        public OrderItem(MenuItem menuItem, int quantity) { this.menuItem = menuItem; this.quantity = quantity; }
        public MenuItem getMenuItem() { return menuItem; }
        public int getQuantity() { return quantity; }
    }

    public static class Order {
        private List<OrderItem> items = new ArrayList<>();
        private OrderStatus status = OrderStatus.OPEN;
        public void addItem(MenuItem item, int quantity) { items.add(new OrderItem(item, quantity)); }
        public double calculateTotal() {
            return items.stream()
                        .mapToDouble(i -> i.getMenuItem().getPrice() * i.getQuantity())
                        .sum();
        }
        public KitchenOrderTicket finalizeOrder() {
            if (status != OrderStatus.OPEN) throw new IllegalStateException("Order already finalized");
            status = OrderStatus.CONFIRMED;
            return new KitchenOrderTicket(items);
        }
        public OrderStatus getStatus() { return status; }
    }

    public static class KitchenOrderTicket {
        private List<OrderItem> items;
        private KOTStatus status;
        public KitchenOrderTicket(List<OrderItem> items) {
            this.items = new ArrayList<>(items);
            this.status = KOTStatus.QUEUED;
        }
        public void startPreparation() {
            if (status != KOTStatus.QUEUED) throw new IllegalStateException("Invalid transition");
            status = KOTStatus.IN_PROGRESS;
        }
        public void markAsReady() {
            if (status != KOTStatus.IN_PROGRESS) throw new IllegalStateException("Invalid transition");
            status = KOTStatus.READY_FOR_SERVING;
        }
        public void markAsServed() {
            if (status != KOTStatus.READY_FOR_SERVING) throw new IllegalStateException("Invalid transition");
            status = KOTStatus.SERVED;
        }
        public KOTStatus getStatus() { return status; }
        public List<OrderItem> getItems() { return items; }
    }

    public static class KitchenManager {
        private List<KitchenOrderTicket> kotList = new ArrayList<>();
        public void addKOT(KitchenOrderTicket kot) { kotList.add(kot); }
        public List<KitchenOrderTicket> getReadyToServeKOTs() {
            List<KitchenOrderTicket> ready = new ArrayList<>();
            for (KitchenOrderTicket kot : kotList) {
                if (kot.getStatus() == KOTStatus.READY_FOR_SERVING) ready.add(kot);
            }
            return ready;
        }
    }
}