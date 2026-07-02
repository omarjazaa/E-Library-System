package com.mycompany.alograthemp.algorithm;

import com.mycompany.alograthemp.model.WatingPatron;
import java.util.ArrayList;
import java.util.List;

public class PriorityQueue
{  
    private List<WatingPatron> heap;

    public PriorityQueue()
    {
        heap = new ArrayList<>();
    }

    private int priority(WatingPatron p)
    {
        return p.isGraduate() ? 2 : 1;
    }

    public void enqueue(WatingPatron patron)
    {
        heap.add(patron);
        heapifyUp(heap.size() - 1);
    }

    public WatingPatron dequeue()
    {
        if (heap.isEmpty()) return null;
        WatingPatron top = heap.get(0);
        WatingPatron last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            heapifyDown(0);
        }
        return top;
    }

    public WatingPatron peek()
    {
        return heap.isEmpty() ? null : heap.get(0);
    }

    public boolean isEmpty()
    {
        return heap.isEmpty();
    }
    public int size()
    {
        return heap.size();
    }

    private void heapifyUp(int i)
    {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (priority(heap.get(i)) > priority(heap.get(parent))) {
                WatingPatron tmp = heap.get(i);
                heap.set(i, heap.get(parent));
                heap.set(parent, tmp);
                i = parent;
            } else break;
        }
    }

    private void heapifyDown(int i)
    {
        int n = heap.size();
        while (true) {
            int largest = i, left = 2*i+1, right = 2*i+2;
            if (left < n && priority(heap.get(left)) > priority(heap.get(largest))) largest = left;
            if (right < n && priority(heap.get(right)) > priority(heap.get(largest))) largest = right;
            if (largest != i) {
                WatingPatron tmp = heap.get(i);
                heap.set(i, heap.get(largest));
                heap.set(largest, tmp);
                i = largest;
            } else break;
        }
    }

    public List<WatingPatron> getAll()
    {
        return new ArrayList<>(heap);
    }

    // إزالة عنصر بعينه (عند إلغاء الطلب)
    public void remove(String patronName, String isbn)
    {
        heap.removeIf(p -> p.getPatronName().equals(patronName) && p.getIsbn().equals(isbn));
        // إعادة بناء الـ heap
        for (int i = heap.size() / 2 - 1; i >= 0; i--) heapifyDown(i);
    }
}
