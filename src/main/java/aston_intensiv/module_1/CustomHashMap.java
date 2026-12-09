package aston_intensiv.module_1;

import java.util.AbstractMap;
import java.util.Objects;
import java.util.Set;

public class CustomHashMap<K, V> extends AbstractMap<K, V> {

    static final int DEFAULT_INITIAL_CAPACITY = 1 << 4;
    static final int MAX_CAPACITY = 1 << 30;
    static final float DEFAULT_LOAD_FACTOR = 0.75f;

    private final float loadFactor;
    private Node<K, V>[] table;
    private int size;
    private int threshold;

    public CustomHashMap() {
        this(DEFAULT_INITIAL_CAPACITY, DEFAULT_LOAD_FACTOR);
    }

    public CustomHashMap(int initialCapacity) {
        this(initialCapacity, DEFAULT_LOAD_FACTOR);
    }

    public CustomHashMap(int initialCapacity, float loadFactor) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("Illegal initial capacity: " + initialCapacity);
        }
        if (initialCapacity > MAX_CAPACITY) {
            initialCapacity = MAX_CAPACITY;
        }
        if (loadFactor <= 0 || Float.isNaN(loadFactor)) {
            throw new IllegalArgumentException("Illegal load factor: " + loadFactor);
        }
        this.table = (Node<K, V>[]) new Node[initialCapacity];
        this.loadFactor = loadFactor;
        this.threshold = (int) (initialCapacity * loadFactor);
    }

    private static class Node<K, V> {
        final int hash;
        final K key;
        V value;
        Node<K, V> next;

        public Node(int hash, K key, V value, Node<K, V> next) {
            this.hash = hash;
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    @Override
    public V put(K key, V value) {
        if (size >= threshold) {
            resize();
        }
        int hash = hash(key);
        int index = indexFor(hash, table.length);
        Node<K, V> current = table[index];
        if (current == null) {
            Node<K, V> newElement = new Node<>(hash, key, value, null);
            table[index] = newElement;
            size++;
            return null;
        } else {
            while (current != null) {
                if (hash == current.hash && (Objects.equals(key, current.key))) {
                    V oldValue = current.value;
                    current.value = value;
                    return oldValue;
                }
                if (current.next == null) {
                    current.next = new Node<>(hash, key, value, null);
                    size++;
                    return null;
                }
                current = current.next;
            }
        }
        return null;
    }

    @Override
    public V get(Object key) {
        int hash = hash(key);
        int index = indexFor(hash, table.length);
        Node<K, V> current = table[index];
        if (current == null) {
            return null;
        } else {
            while (current != null) {
                if (hash == current.hash && Objects.equals(key, current.key)) {
                    return current.value;
                }
                current = current.next;
            }
        }
        return null;
    }

    @Override
    public V remove(Object key) {
        int hash = hash(key);
        int index = indexFor(hash, table.length);
        Node<K, V> current = table[index];
        Node<K, V> previousNode = null;
        if (current == null) {
            return null;
        } else {
            while (current != null) {
                if (hash == current.hash && Objects.equals(key, current.key)) {
                    V oldValue = current.value;
                    if (previousNode == null) {
                        table[index] = current.next;
                    } else {
                        previousNode.next = current.next;
                    }
                    size--;
                    return oldValue;
                }
                previousNode = current;
                current = current.next;
            }
        }
        return null;
    }

    @Override
    public Set<Entry<K, V>> entrySet() {
        return Set.of();
    }

    @Override
    public int size() {
        return size;
    }

    private void resize() {
        Node<K, V>[] oldTable = table;
        int oldCapacity = oldTable.length;
        int newCapacity = oldCapacity * 2;
        Node<K, V>[] newTable = (Node<K, V>[]) new Node[newCapacity];

        for (int i = 0; i < oldCapacity; i++) {
            Node<K, V> current = oldTable[i];
            while (current != null) {
                Node<K, V> next = current.next;
                int newIndex = indexFor(current.hash, newCapacity);
                current.next = newTable[newIndex];
                newTable[newIndex] = current;
                current = next;
            }
        }
        table = newTable;
        threshold = (int) (newCapacity * loadFactor);
    }

    private int hash(Object key) {
        if (key == null) {
            return 0;
        }
        return key.hashCode();
    }

    private int indexFor(int hash, int length) {
        return (hash & 0x7FFFFFFF) % length;
    }
}
