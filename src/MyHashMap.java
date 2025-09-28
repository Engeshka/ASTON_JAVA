public class MyHashMap<K, V> {

    private static class Node<K, V> {
        final K key;
        V value;
        Node<K, V> nextNode;
        Node(K key, V value) {
            this.key = key;
            this.value = value;
            this.nextNode = null;
        }
    }

    private Node<K, V>[] table;
    private int capacity = 16;
    private int size = 0;
    private final float loadFactor = 0.75f;

    public MyHashMap() {
        table = (Node<K, V>[]) new Node[capacity];
    }

    private int hash(K key) {
        if (key == null) {
            return 0;
        }
        return Math.abs(key.hashCode()) % capacity;
    }

    public void put(K key, V value) {
        int index = hash(key);
        Node<K, V> current = table[index];
        while (current != null) {
            if (key == null ? current.key == null : key.equals(current.key)) {
                current.value = value;
                return;
            }
            current = current.nextNode;
        }

        Node<K, V> newNode = new Node<>(key, value);
        newNode.nextNode = table[index];
        table[index] = newNode;
        size++;

        if (size / capacity >= loadFactor) {
            resize();
        }
    }

    public V get(K key) {
        int index = hash(key);

        Node<K, V> current = table[index];
        while (current != null) {
            if (key == null ? current.key == null : key.equals(current.key)) {
                return current.value;
            }
            current = current.nextNode;
        }
        return null;
    }

    public V remove(K key) {
        int index = hash(key);
        Node<K, V> current = table[index];
        Node<K, V> prev = null;

        while (current != null) {
            if (key == null ? current.key == null : key.equals(current.key)) {
                if (prev == null) {
                    table[index] = current.nextNode;
                } else {
                    prev.nextNode = current.nextNode;
                }
                size--;
                return current.value;
            }
            prev = current;
            current = current.nextNode;
        }
        return null;
    }
    public int size() {
        return size;
    }

    private void resize() {
        int oldCapacity = capacity;
        capacity *= 2;
        Node<K, V>[] oldTable = table;
        table = (Node<K, V>[]) new Node[capacity];
        size = 0;

        for (int i = 0; i < oldCapacity; i++) {
            Node<K, V> current = oldTable[i];
            while (current != null) {
                put(current.key, current.value);
                current = current.nextNode;
            }
        }
    }
}

