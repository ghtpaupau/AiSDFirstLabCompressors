package com.Tasks.Task2;

public class HuffmanNode implements Comparable<HuffmanNode> {
    public Byte value;
    public int frequency;
    public HuffmanNode left;
    public HuffmanNode right;

    public HuffmanNode(Byte value, int frequency) {
        this.value = value;
        this.frequency = frequency;
        this.left = null;
        this.right = null;
    }

    public boolean isLeaf() {
        return (left == null && right == null);
    }

    @Override
    public int compareTo(HuffmanNode other) {
        return frequency - other.frequency;
    }


}
