package src.structures;

import src.CledeException;
import src.model.Package;

public class PackageBST {
    protected static class Node {
        Package pack;
        int packId;
        int height = 1;
        Node left, right;

        Node(Package pack){
            this.pack = pack;
            this.packId = pack.getNumericId();
            this.left = null;
            this.right = null;
        }
    }


    protected Node root;
    private int size;
    public PackageBST(){
        this.root = null;
        this.size = 0;
    }
    

    public void insert(Package pack) {
        if (pack == null) throw new CledeException("Cannot insert a null package");
        if (find(pack.getNumericId()) != null)
            throw new CledeException("Duplicate package ID: " + pack.getId());

        root = insertRec(root, pack);
        size++;
    }
    protected Node insertRec(Node node, Package pack){
        if (node == null) return new Node(pack);

        if (pack.getNumericId() < node.packId) node.left = insertRec(node.left, pack);
        else if (pack.getNumericId() > node.packId) node.right = insertRec(node.right, pack);

        return node;
    }

    public void delete(int packId) {
        if (find(packId) == null)
            throw new CledeException("Package not found: " + packId);

        root = deleteRec(root, packId);
        size--;
    }
    protected Node deleteRec(Node root, int packId){
        if (root == null) return root;

        if (packId < root.packId) { root.left = deleteRec(root.left, packId); } 
        else if (packId > root.packId) { root.right = deleteRec(root.right, packId); } 
        else {
            // Node with only one child or no child
            if (root.left == null) return root.right;
            else if (root.right == null) return root.left;

            // Node with two children: Get the inorder successor
            Node successor = minNode(root.right);
            root.pack = successor.pack;
            root.packId = successor.packId;
            root.right = deleteRec(root.right, successor.packId);
        }
        return root;
    }
    
    public Package find(int packId) {
        Node current = root;
        while (current != null) {
            if (packId == current.packId) return current.pack;
            current = (packId < current.packId) ? current.left : current.right;
        }
        return null;
    }
    

    protected Node minNode(Node root) {
        while(root.left != null) root = root.left;

        return root;
    }

    public boolean isEmpty() { return root == null; }

    public int size() { return size; }

    // In-order traversal: packages sorted by numeric ID
    public Package[] toArray() {
        Package[] out = new Package[size];
        fill(root, out, new int[]{0});
        return out;
    }
    private void fill(Node node, Package[] out, int[] index) {
        if (node == null) return;
        fill(node.left, out, index);
        out[index[0]++] = node.pack;
        fill(node.right, out, index);
    }
}