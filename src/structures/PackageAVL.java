package src.structures;

import src.model.Package;

public class PackageAVL extends PackageBST {

    private int llCount, rrCount, lrCount, rlCount;
    private boolean verbose = false;

    public void setVerbose(boolean verbose) { this.verbose = verbose; }

    @Override
    protected Node insertRec(Node node, Package pack) {
        node = super.insertRec(node, pack);
        return rebalance(node);
    }

    @Override
    protected Node deleteRec(Node node, int packId) {
        node = super.deleteRec(node, packId);
        if (node == null) return null;
        return rebalance(node);
    }

    // ---------- height and balance ----------

    private int height(Node node) { return node == null ? 0 : node.height; }

    private void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private int balanceFactor(Node node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }


    // ---------- rotations ----------

    private Node rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        x.right = y;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node rebalance(Node node) {
        updateHeight(node);
        int balance = balanceFactor(node);

        if (balance > 1) {                               // left heavy
            if (balanceFactor(node.left) >= 0) {
                logRotation("LL", node);
                llCount++;
                return rotateRight(node);
            } else {
                logRotation("LR", node);
                lrCount++;
                node.left = rotateLeft(node.left);
                return rotateRight(node);
            }
        }
        if (balance < -1) {                              // right heavy
            if (balanceFactor(node.right) <= 0) {
                logRotation("RR", node);
                rrCount++;
                return rotateLeft(node);
            } else {
                logRotation("RL", node);
                rlCount++;
                node.right = rotateRight(node.right);
                return rotateLeft(node);
            }
        }
        return node;
    }

    private void logRotation(String type, Node node) {
        if (verbose) System.out.println("rotation " + type + " at P" + node.packId);
    }


    // ---------- for demos and tests ----------

    public int height() { return height(root); }

    public int rootId() { return root == null ? -1 : root.packId; }

    public int rotationCount() { return llCount + rrCount + lrCount + rlCount; }
    public int llCount() { return llCount; }
    public int rrCount() { return rrCount; }
    public int lrCount() { return lrCount; }
    public int rlCount() { return rlCount; }

    public boolean isBalanced() { return checkBalanced(root); }

    private boolean checkBalanced(Node node) {
        if (node == null) return true;
        int expected = 1 + Math.max(height(node.left), height(node.right));
        if (node.height != expected) return false;
        if (Math.abs(balanceFactor(node)) > 1) return false;
        return checkBalanced(node.left) && checkBalanced(node.right);
    }
}