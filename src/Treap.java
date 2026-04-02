import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Treap<K extends Comparable<K>, V> {

    // Vnořená třída reprezentující jeden uzel stromu
    private class Node {
        K key;
        V value; // data
        int priority;
        Node left;
        Node right;

        public Node(K key, V value, int priority) {
            this.key = key;
            this.value = value;
            this.priority = priority;
            this.left = null;
            this.right = null;
        }

    }

    protected Node root;
    protected Random random;

    // Konstruktor
    public Treap() {
        this.root = null;
        // Generátor pro náhodnou prioritu uzlů
        this.random = new Random();
    }

    /**
     * Operace Najdi - vyhledá prvek podle klíče.
     * Vrací hodnotu (value - data) nebo null, pokud klíč neexistuje.
     */
    public V find(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Klíč nesmí být null.");
        }

        Node current = root;

        while (current != null) {
            int cmp = key.compareTo(current.key);

            if (cmp == 0) {
                // Klíče se rovnají, našli jsme hledaný prvek
                return current.value;
            } else if (cmp < 0) {
                // Hledaný klíč je menší, pokračujeme doleva
                current = current.left;
            } else {
                // Hledaný klíč je větší, pokračujeme doprava
                current = current.right;
            }
        }

        // Prošli jsme strom a prvek nenašli
        return null;
    }

    /**
     * Operace Vlož - vloží nový prvek a zajistí vlastnosti haldy.
     */
    public void insert(K key, V value) {
        if (key == null || value == null) {
            throw new IllegalArgumentException("Klíč ani hodnota nesmí být null.");
        }

        // Zavoláme rekurzivní vkládání od kořene a aktualizujeme kořen
        root = insertRec(root, key, value);
    }

    private Node insertRec(Node node, K key, V value) {
        // 1. a 2. krok: Našli jsme správné místo (list), vytvoříme nový uzel s náhodnou prioritou
        if (node == null) {
            return new Node(key, value, random.nextInt());
        }

        int cmp = key.compareTo(node.key);

        if (cmp < 0) {
            // Jdeme do levého podstromu
            node.left = insertRec(node.left, key, value);

            // 3. krok: Zkontrolujeme haldovou vlastnost (min-halda) a případně rotujeme doprava
            if (node.left.priority < node.priority) {
                node = rotateRight(node);
            }
        } else if (cmp > 0) {
            // Jdeme do pravého podstromu
            node.right = insertRec(node.right, key, value);

            // 3. krok: Zkontrolujeme haldovou vlastnost (min-halda) a případně rotujeme doleva
            if (node.right.priority < node.priority) {
                node = rotateLeft(node);
            }
        } else {
            // Klíč už ve stromu je
            throw new IllegalArgumentException("Prvek se stejným klíčem " + key + " se již ve treapu nachází.");
        }

        return node;
    }

    /**
     * Operace Odeber - odstraní prvek podle klíče a zachová strukturu.
     * Vyhazuje IllegalArgumentException, pokud prvek s klíčem neexistuje.
     */
    public void delete(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Klíč nesmí být null.");
        }

        // Pomocná proměnná pro zjištění, zda byl prvek skutečně nalezen a smazán
        boolean[] deleted = new boolean[1];

        root = deleteRec(root, key, deleted);

        if (!deleted[0]) {
            throw new IllegalArgumentException("Prvek s klíčem " + key + " nebyl smazán.");
        }
    }

    private Node deleteRec(Node node, K key, boolean[] deleted) {
        if (node == null) {
            return null; // Došli jsme na konec, prvek tu není
        }

        int cmp = key.compareTo(node.key);

        if (cmp < 0) {
            // Hledaný klíč je menší, jdeme doleva
            node.left = deleteRec(node.left, key, deleted);
        } else if (cmp > 0) {
            // Hledaný klíč je větší, jdeme doprava
            node.right = deleteRec(node.right, key, deleted);
        } else {
            // Našli jsme uzel ke smazání!
            deleted[0] = true;

            // Případ 1 a 2: Uzel je list nebo má jen jednoho potomka
            if (node.left == null) {
                return node.right;
            } else if (node.right == null) {
                return node.left;
            }

            // Případ 3: Uzel má oba potomky.
            // Musíme ho rotacemi propadnout dolů.
            // Rotujeme tak, aby potomek s vyšší prioritou (menší číslo) šel nahoru.
            if (node.left.priority < node.right.priority) {
                node = rotateRight(node);
                // Původní uzel spadl doprava, pokračujeme v mazání v pravém podstromu
                node.right = deleteRec(node.right, key, deleted);
            } else {
                node = rotateLeft(node);
                // Původní uzel spadl doleva, pokračujeme v mazání v levém podstromu
                node.left = deleteRec(node.left, key, deleted);
            }
        }
        return node;
    }

    /**
     * Pravá rotace
     */
    private Node rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        x.right = y;
        return x;
    }

    /**
     * Levá rotace
     */
    private Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        return y;
    }

    /**
     * Vrátí seznam všech klíčů ve stromu ve vzestupném pořadí (In-order průchod).
     */
    public List<K> inOrderKeys() {
        List<K> keys = new ArrayList<>();
        inOrderRec(root, keys);
        return keys;
    }

    private void inOrderRec(Node node, List<K> keys) {
        if (node != null) {
            inOrderRec(node.left, keys);
            keys.add(node.key);
            inOrderRec(node.right, keys);
        }
    }

    /**
     * Najde předchůdce zadaného klíče.
     * Předchůdce je největší klíč ve stromu, který je ostře menší než zadaný klíč.
     */
    public K getPredecessor(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Klíč nesmí být null.");
        }

        Node current = root;
        Node predecessor = null;

        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp > 0) {
                // Hledaný klíč je větší než aktuální uzel.
                // Aktuální uzel je potenciální předchůdce, ale zkusíme najít ještě větší v pravém podstromu.
                predecessor = current;
                current = current.right;
            } else {
                // Hledaný klíč je menší nebo roven, musíme jít doleva hledat menší hodnoty.
                current = current.left;
            }
        }

        return predecessor != null ? predecessor.key : null;
    }

    /**
     * Najde následníka zadaného klíče.
     * Následník je nejmenší klíč ve stromu, který je ostře větší než zadaný klíč.
     */
    public K getSuccessor(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Klíč nesmí být null.");
        }

        Node current = root;
        Node successor = null;

        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp < 0) {
                // Hledaný klíč je menší než aktuální uzel.
                // Aktuální uzel je potenciální následník, ale zkusíme najít ještě menší v levém podstromu.
                successor = current;
                current = current.left;
            } else {
                // Hledaný klíč je větší nebo roven, musíme jít doprava hledat větší hodnoty.
                current = current.right;
            }
        }

        return successor != null ? successor.key : null;
    }
}