package ridesharingsystem;

/**
 * A Binary Search Tree whose key can be any comparable type: the generic
 * version of the BST class developed in class. Keys are unique and must be
 * compared only with compareTo. n is the number of keys, h the height.
 */


public class  BST <K extends Comparable<K>, T>   implements IBST<K,T> {

        class BSTNode<K extends Comparable<K>, T>  {
	public K key;
	public T data;
	public BSTNode<K, T> left, right;

	public BSTNode(K key, T data) {
		this.key = key;
		this.data = data;
		left = right = null;
	}
        }
    
        BSTNode<K, T> root; 
        BSTNode<K, T > curr;
        int count;

        public BST() {
            curr= root = null;
            count = 0 ;
        }
    
    // Returns true if the tree has no keys. O(1).
    public boolean empty()
    {
            return (root == null);
    }

    // Returns the number of keys in the tree. O(1).
    public int size()
    {
        return count;
    }

    // Searches for the key; if found, the current node becomes its node and true is returned. O(h).
    public boolean findKey(K key)
    {
            BSTNode<K,T> pBstNode = root;
            
            while (pBstNode != null) 
            {
                if (key.compareTo(pBstNode.key) == 0) 
                {
                    curr = pBstNode;
                    return true;
                }
                else if (key.compareTo(pBstNode.key) <0 )
                       pBstNode = pBstNode.left;
                else       
                        pBstNode = pBstNode.right;
            }
            return false; 
        
    }

    
    // Returns the data of the current node (valid only after a successful findKey or insert).
    public T retrieve()
    {
        if (curr != null)
            return curr.data;
        return null;
    }

    
    // Inserts the key with its data; returns false (no change) if the key already exists. O(h).
    public boolean insert(K key, T data)
    {
            if (root == null) 
            {
                curr = root = new BSTNode<K, T>(key, data);
                count ++ ;
                return true;
            }
            
            // insert in BST
            BSTNode<K, T> pBstNode = root;
            BSTNode<K, T> qBSTNode = null ;

            // serach for key
            while (pBstNode != null ) 
            {
                int rest = key.compareTo(pBstNode.key);
                if (rest == 0) 
                    return false;
                else 
                {
                    qBSTNode = pBstNode ;
                    if (rest < 0) 
                        pBstNode = pBstNode.left;
                    else
                        pBstNode = pBstNode.right;
               }
            }
            
            BSTNode<K, T> tempBstNode = new BSTNode<K, T> (key, data);
            
            if (key.compareTo(qBSTNode.key) < 0) 
                qBSTNode.left = tempBstNode;
            else 
                qBSTNode.right = tempBstNode;

            curr = tempBstNode;
            count++ ;
            return true;
    }

    // Removes the key and its data; returns false if the key does not exist. O(h).
    public boolean removeKey(K key)
    {
            // Search for k      
            K k1 = key;
            BSTNode <K, T> p = root;
            BSTNode <K, T> q = null;  // Parent of p
            while (p != null) 
            {
                if  (k1.compareTo(p.key) < 0) 
                {
                    q =p;
                    p = p.left;
                } 
                else if (k1.compareTo(p.key) > 0) 
                {
                    q = p;
                    p = p.right;
                } 
                else 
                { 
                    // Found the key
                    // Check the three cases
                    if ((p.left != null) && (p.right != null)) 
                    { 
                        // Case 3: two children                
                        // Search for the min in the right subtree
                        BSTNode <K, T> min = p.right;
                        q = p;
                        while (min.left != null) 
                        {
                            q = min;
                            min = min.left;
                        }
                        p.key = min.key;
                        p.data = min.data;
                        k1 = min.key;
                        p = min;
                        // Now fall back to either case 1 or 2
                    }
                    // The subtree rooted at p will change here
                    if (p.left != null) 
                        // One child
                        p = p.left;
                    else 
                        // One or no children
                        p = p.right;
                    if (q == null) 
                        // No parent for p, root must change
                            root = p;
                    else 
                    {
                        if (k1.compareTo(q.key) <0) 
                            q.left = p;
                        else 
                            q.right = p;
                    }
                    count --;
                    return true;
                }
            }
            return false; // Not found
    }

    // Returns the data of all nodes in increasing order of key. O(n).
    public LinkedList<T> inOrder()
    {
              LinkedList<T> data = new LinkedList<T> ();
              private_inOrder (root , data);
              return data;
    }

    private void private_inOrder (BSTNode <K,T> node , List<T> data)
    {
       if ( node == null)
           return;

       private_inOrder ( node.left, data);
       data.insert(node.data);
       private_inOrder ( node.right, data);

    }
    
    // Returns, in increasing order of key, the data of every node with low <= key <= high,
    // visiting only the subtrees that can contain such keys. O(h + k), k = number returned.
    public LinkedList<T> rangeSearch(K low, K high)
    {
        LinkedList<T> result = new LinkedList<T>();
        private_rangeSearch(root, low, high, result);
        return result;
    }

    private void private_rangeSearch(BSTNode<K, T> node, K low, K high, LinkedList<T> result) 
    {
        if (node == null) {
            return;
        }

        // 1. If current node's key is greater than 'low', a valid key could exist in the left subtree
        if (node.key.compareTo(low) > 0) {
            private_rangeSearch(node.left, low, high, result);
        }

        // 2. If current node's key is within [low, high], insert it into the list
        if (node.key.compareTo(low) >= 0 && node.key.compareTo(high) <= 0) {
            result.insert(node.data); 
        }

        // 3. If current node's key is less than 'high', a valid key could exist in the right subtree
        if (node.key.compareTo(high) < 0) {
            private_rangeSearch(node.right, low, high, result);
        }
    }
     
    // Returns the number of nodes on the longest root-to-leaf path (0 if empty).
    public int height()
    {
        return privateheight( root);
    }
    
    private int privateheight (BSTNode<K, T> node )
    {
        if (node == null)
           return 0;

       // compute the height of left and right subtrees
       int lHeight = privateheight(node.left);
       int rHeight = privateheight(node.right);

       int max = (lHeight > rHeight)? lHeight:rHeight;
       return 1 + max;
        
    }

    // Returns the number of nodes visited by a search for the key (one comparison per node,
    // 0 if empty). Does not change the tree or the current node.
    public int nbKeyComp(K key)
    {
            int comp = 0;
            BSTNode<K,T> pBstNode = root;
            
            while (pBstNode != null) 
            {
                comp ++;
                if (key.compareTo(pBstNode.key) == 0) 
                    break;
                else if (key.compareTo(pBstNode.key) <0 )
                       pBstNode = pBstNode.left;
                else       
                        pBstNode = pBstNode.right;
            }
            return comp;
    }
}