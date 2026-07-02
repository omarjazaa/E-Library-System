package com.mycompany.alograthemp.algorithm;

import com.mycompany.alograthemp.model.Book;
import java.util.ArrayList;
import java.util.List;

public class AVLTree
{
    private AVLNode root;

    // ارتفاع العقدة
    private int height(AVLNode node) {
        return (node == null) ? 0 : node.height;
    }

    // حساب عامل التوازن
    private int getBalance(AVLNode node) {
        return (node == null) ? 0 : height(node.left) - height(node.right);
    }

    private void updateHeight(AVLNode node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    // دوران يمين
    private AVLNode rotateRight(AVLNode y) {
        AVLNode x = y.left;
        AVLNode T2 = x.right;
        x.right = y;
        y.left = T2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    // دوران يسار
    private AVLNode rotateLeft(AVLNode x) {
        AVLNode y = x.right;
        AVLNode T2 = y.left;
        y.left = x;
        x.right = T2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    // موازنة العقدة
    private AVLNode balance(AVLNode node) {
        updateHeight(node);
        int bf = getBalance(node);

        // Left Left
        if (bf > 1 && getBalance(node.left) >= 0)
            return rotateRight(node);
        // Left Right
        if (bf > 1 && getBalance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        // Right Right
        if (bf < -1 && getBalance(node.right) <= 0)
            return rotateLeft(node);
        // Right Left
        if (bf < -1 && getBalance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    // إضافة كتاب
    public void insert(Book book) {
        root = insertRec(root, book);
    }

    private AVLNode insertRec(AVLNode node, Book book) {
        if (node == null) return new AVLNode(book);
        int cmp = book.getIsbn().compareTo(node.book.getIsbn());
        if (cmp < 0)
            node.left = insertRec(node.left, book);
        else if (cmp > 0)
            node.right = insertRec(node.right, book);
        else {
            // الكتاب موجود مسبقاً، لا نضيف مجدداً
            return node;
        }
        return balance(node);
    }

    // بحث عن كتاب
    public Book search(String isbn) {
        AVLNode result = searchRec(root, isbn);
        return (result != null) ? result.book : null;
    }

    private AVLNode searchRec(AVLNode node, String isbn) {
        if (node == null) return null;
        int cmp = isbn.compareTo(node.book.getIsbn());
        if (cmp == 0) return node;
        else if (cmp < 0) return searchRec(node.left, isbn);
        else return searchRec(node.right, isbn);
    }

    // حذف كتاب
    public void delete(String isbn) {
        root = deleteRec(root, isbn);
    }

    private AVLNode deleteRec(AVLNode node, String isbn) {
        if (node == null) return null;
        int cmp = isbn.compareTo(node.book.getIsbn());
        if (cmp < 0)
            node.left = deleteRec(node.left, isbn);
        else if (cmp > 0)
            node.right = deleteRec(node.right, isbn);
        else {
            // العقدة المراد حذفها
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            // العقدة لها فرعان: نجد أصغر عقدة في الفرع الأيمن
            AVLNode minNode = getMin(node.right);
            node.book = minNode.book;
            node.right = deleteRec(node.right, minNode.book.getIsbn());
        }
        return balance(node);
    }

    private AVLNode getMin(AVLNode node) {
        while (node.left != null) node = node.left;
        return node;
    }

    // الحصول على جميع الكتب (Inorder)
    public List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        inorder(root, list);
        return list;
    }

    private void inorder(AVLNode node, List<Book> list) {
        if (node == null) return;
        inorder(node.left, list);
        list.add(node.book);
        inorder(node.right, list);
    }
}
