package com.mycompany.alograthemp.algorithm;

import com.mycompany.alograthemp.model.BorrowRecord;

public class BorrowAVLNode
{  
    BorrowRecord record;
    BorrowAVLNode left, right;
    int height;

    public BorrowAVLNode(BorrowRecord record)
    {
        this.record = record;
        this.height = 1;
    }
}
