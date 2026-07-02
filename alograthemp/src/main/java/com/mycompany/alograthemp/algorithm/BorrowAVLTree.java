package com.mycompany.alograthemp.algorithm;

import com.mycompany.alograthemp.model.BorrowRecord;
import java.util.ArrayList;
import java.util.List;

public class BorrowAVLTree
{
    private BorrowAVLNode root;

    private int height(BorrowAVLNode n)
    {
        return n == null ? 0 : n.height;
    }
    
    private int getBalance(BorrowAVLNode n)
    {
        return n == null ? 0 : height(n.left) - height(n.right);
    }
    
    private void updateHeight(BorrowAVLNode n)
    {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    public BorrowAVLNode rotateRight(BorrowAVLNode y)
    {
        BorrowAVLNode x = y.left;
        BorrowAVLNode T2 = x.right;
        x.right = y; y.left = T2;
        updateHeight(y); updateHeight(x);
        return x;
    }

    private BorrowAVLNode rotateLeft(BorrowAVLNode x)
    {
        BorrowAVLNode y = x.right;
        BorrowAVLNode T2 = y.left;
        y.left = x; x.right = T2;
        updateHeight(x); updateHeight(y);
        return y;
    }

    private BorrowAVLNode balance(BorrowAVLNode node)
    {
        updateHeight(node);
        int bf = getBalance(node);
        if (bf > 1 && getBalance(node.left) >= 0) return rotateRight(node);
        if (bf > 1 && getBalance(node.left) < 0) { node.left = rotateLeft(node.left); return rotateRight(node); }
        if (bf < -1 && getBalance(node.right) <= 0) return rotateLeft(node);
        if (bf < -1 && getBalance(node.right) > 0) { node.right = rotateRight(node.right); return rotateLeft(node); }
        return node;
    }

    public void insert(BorrowRecord record)
    {
        root = insertRec(root, record);
    }

    private BorrowAVLNode insertRec(BorrowAVLNode node, BorrowRecord record)
    {
        if (node == null) return new BorrowAVLNode(record);
        int cmp = record.getRecordId().compareTo(node.record.getRecordId());
        if (cmp < 0) node.left = insertRec(node.left, record);
        else if (cmp > 0) node.right = insertRec(node.right, record);
        else { node.record = record; return node; } // تحديث
        return balance(node);
    }

    public BorrowRecord search(String recordId)
    {
        BorrowAVLNode n = searchRec(root, recordId);
        return n != null ? n.record : null;
    }

    private BorrowAVLNode searchRec(BorrowAVLNode node, String id)
    {
        if (node == null)
            return null;
        int cmp = id.compareTo(node.record.getRecordId());
        if (cmp == 0)
            return node;
        return cmp < 0 ? searchRec(node.left, id) : searchRec(node.right, id);
    }

    public List<BorrowRecord> getAllRecords()
    {
        List<BorrowRecord> list = new ArrayList<>();
        inorder(root, list);
        return list;
    }

    private void inorder(BorrowAVLNode node, List<BorrowRecord> list)
    {
        if (node == null)
            return;
        inorder(node.left, list);
        list.add(node.record);
        inorder(node.right, list);
    }
}
