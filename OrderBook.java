import java.util.HashMap;
import java.util.Map;

class OrderNode {
    long orderId;
    double price;
    int vol;
    OrderNode left, right;

    OrderNode(long oid, double price, int vol) {
        this.orderId = oid;
        this.price = price;
        this.vol = vol;
    }
}

public class OrderBook {

    private OrderNode root = null;
    private Map<Long, OrderNode> byId = new HashMap<>();

    public void insertOrder(long oid, double price, int vol) {
        OrderNode node = new OrderNode(oid, price, vol);

        root = insert(root, node);

        byId.put(oid, node);
    }

    private OrderNode insert(OrderNode root, OrderNode node) {

        if (root == null)
            return node;

        // Descending-price BST
        if (node.price > root.price)
            root.left = insert(root.left, node);
        else
            root.right = insert(root.right, node);

        return root;
    }

    public boolean cancelById(long oid) {

        OrderNode node = byId.get(oid);

        if (node == null)
            return false;

        root = delete(root, node.price);

        byId.remove(oid);

        return true;
    }

    private OrderNode delete(OrderNode root, double price) {

        if (root == null)
            return null;

        if (price > root.price) {
            root.left = delete(root.left, price);
        } else if (price < root.price) {
            root.right = delete(root.right, price);
        } else {

            if (root.left == null)
                return root.right;

            if (root.right == null)
                return root.left;

            OrderNode successor = findMin(root.right);

            root.orderId = successor.orderId;
            root.price = successor.price;
            root.vol = successor.vol;

            root.right = delete(root.right, successor.price);
        }

        return root;
    }

    private OrderNode findMin(OrderNode node) {

        while (node.left != null)
            node = node.left;

        return node;
    }

    public OrderNode peekBestBid() {

        if (root == null)
            return null;

        OrderNode curr = root;

        while (curr.left != null)
            curr = curr.left;

        return curr;
    }

    public static void main(String[] args) {

        OrderBook book = new OrderBook();

        book.insertOrder(101, 2980, 100);
        book.insertOrder(102, 2965, 100);
        book.insertOrder(104, 2985, 100);
        book.insertOrder(105, 2970, 100);
        book.insertOrder(107, 2978, 100);

        OrderNode best = book.peekBestBid();

        System.out.println(
                "Best Bid: Order " +
                best.orderId +
                " @ " +
                best.price);

        book.cancelById(104);

        System.out.println(
                "Order 104 cancelled successfully.");
    }
}
