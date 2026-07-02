package com.mycompany.alograthemp.algorithm;

import com.mycompany.alograthemp.model.Book;

public class AVLNode
{
    Book book;
    AVLNode left, right;
    int height;

    public AVLNode(Book book)
    {
        this.book = book;
        this.height = 1;
        this.left = this.right = null;
    }
}
