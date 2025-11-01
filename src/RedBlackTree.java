public class RedBlackTree<T extends Comparable<T>> extends Observable<T> {

    private final RedBlackNode<T> NIL;
    private RedBlackNode<T> raiz;
    private int size = 0;

    public RedBlackTree() {
        NIL = new RedBlackNode<>(null);
        NIL.cor = Cor.PRETO;
        NIL.esquerda = NIL;
        NIL.direita = NIL;
        NIL.pai = NIL;

        this.raiz = NIL;
    }

    /* ==================== ROTAÇÕES ==================== */
    private void rotacaoEsquerda(RedBlackNode<T> x) {
        RedBlackNode<T> y = x.direita;

        x.direita = y.esquerda;
        if (y.esquerda != NIL) {
            y.esquerda.pai = x;
        }

        y.pai = x.pai;
        if (x.pai == NIL) {
            this.raiz = y;
        } else if (x == x.pai.esquerda) {
            x.pai.esquerda = y;
        } else {
            x.pai.direita = y;
        }

        y.esquerda = x;
        x.pai = y;
    }

    private void rotacaoDireita(RedBlackNode<T> y) {
        RedBlackNode<T> x = y.esquerda;

        y.esquerda = x.direita;
        if (x.direita != NIL) {
            x.direita.pai = y;
        }

        x.pai = y.pai;
        if (y.pai == NIL) {
            this.raiz = x;
        } else if (y == y.pai.esquerda) {
            y.pai.esquerda = x;
        } else {
            y.pai.direita = x;
        }

        x.direita = y;
        y.pai = x;
    }

    /* ==================== INSERÇÃO ==================== */
    public boolean add(T novoDado) {
        notificarPercurso("Inserção", novoDado);

        RedBlackNode<T> z = new RedBlackNode<>(novoDado);
        z.esquerda = NIL;
        z.direita = NIL;
        z.pai = NIL;

        RedBlackNode<T> y = NIL;
        RedBlackNode<T> x = this.raiz;

        while (x != NIL) {
            notificarCompacao();
            y = x;
            if (z.dado.compareTo(x.dado) < 0) {
                x = x.esquerda;
            } else {
                x = x.direita;
            }
        }

        z.pai = y;
        if (y == NIL) {
            this.raiz = z;
        } else if (z.dado.compareTo(y.dado) < 0) {
            y.esquerda = z;
        } else {
            y.direita = z;
        }

        z.esquerda = NIL;
        z.direita = NIL;
        z.cor = Cor.VERMELHO;

        corrigirInsercao(z);
        size++;

        notificarConclusao();
        return true;
    }

    private void corrigirInsercao(RedBlackNode<T> z) {
        while (z.pai.cor == Cor.VERMELHO) {
            RedBlackNode<T> pai = z.pai;
            RedBlackNode<T> avo = pai.pai;

            if (pai == avo.esquerda) {
                RedBlackNode<T> tio = avo.direita;
                if (tio.cor == Cor.VERMELHO) {
                    pai.cor = Cor.PRETO;
                    tio.cor = Cor.PRETO;
                    avo.cor = Cor.VERMELHO;
                    z = avo;
                } else {
                    if (z == pai.direita) {
                        z = pai;
                        rotacaoEsquerda(z);
                    }
                    z.pai.cor = Cor.PRETO;
                    z.pai.pai.cor = Cor.VERMELHO;
                    rotacaoDireita(z.pai.pai);
                }
            } else {
                RedBlackNode<T> tio = avo.esquerda;
                if (tio.cor == Cor.VERMELHO) {
                    pai.cor = Cor.PRETO;
                    tio.cor = Cor.PRETO;
                    avo.cor = Cor.VERMELHO;
                    z = avo;
                } else {
                    if (z == pai.esquerda) {
                        z = pai;
                        rotacaoDireita(z);
                    }
                    z.pai.cor = Cor.PRETO;
                    z.pai.pai.cor = Cor.VERMELHO;
                    rotacaoEsquerda(z.pai.pai);
                }
            }
        }

        this.raiz.cor = Cor.PRETO;
    }

    /* ==================== BUSCA ==================== */
    public T search(T dadoBusca) {
        notificarPercurso("Busca", dadoBusca);
        RedBlackNode<T> node = searchNode(this.raiz, dadoBusca);
        notificarConclusao();
        return node == NIL ? null : node.dado;
    }

    private RedBlackNode<T> searchNode(RedBlackNode<T> node, T key) {
        while (node != NIL) {
            notificarCompacao();
            int cmp = key.compareTo(node.dado);
            notificarPercurso("Visitando", node.dado);

            if (cmp == 0) return node;
            else if (cmp < 0) node = node.esquerda;
            else node = node.direita;
        }
        return NIL;
    }

    /* ==================== REMOÇÃO ==================== */
    public void remove(T dadoRemover) {
        notificarPercurso("Remoção", dadoRemover);

        RedBlackNode<T> z = searchNode(this.raiz, dadoRemover);
        if (z == NIL) {
            System.out.println("Elemento não encontrado.");
            notificarConclusao();
            return;
        }

        removeNode(z);
        size--;

        notificarConclusao();
    }

    private void removeNode(RedBlackNode<T> z) {
        RedBlackNode<T> y = z;
        Cor corOriginalY = y.cor;
        RedBlackNode<T> x;

        if (z.esquerda == NIL) {
            x = z.direita;
            transplantar(z, z.direita);
        } else if (z.direita == NIL) {
            x = z.esquerda;
            transplantar(z, z.esquerda);
        } else {
            y = encontrarMinimo(z.direita);
            corOriginalY = y.cor;
            x = y.direita;

            if (y.pai == z) {
                x.pai = y;
            } else {
                transplantar(y, y.direita);
                y.direita = z.direita;
                y.direita.pai = y;
            }

            transplantar(z, y);
            y.esquerda = z.esquerda;
            y.esquerda.pai = y;
            y.cor = z.cor;
        }

        if (corOriginalY == Cor.PRETO) corrigirRemocao(x);
    }

    private void transplantar(RedBlackNode<T> u, RedBlackNode<T> v) {
        if (u.pai == NIL) {
            this.raiz = v;
        } else if (u == u.pai.esquerda) {
            u.pai.esquerda = v;
        } else {
            u.pai.direita = v;
        }
        v.pai = u.pai;
    }

    private RedBlackNode<T> encontrarMinimo(RedBlackNode<T> node) {
        while (node.esquerda != NIL) {
            node = node.esquerda;
        }
        return node;
    }

    private void corrigirRemocao(RedBlackNode<T> x) {
        while (x != this.raiz && x.cor == Cor.PRETO) {
            if (x == x.pai.esquerda) {
                RedBlackNode<T> w = x.pai.direita;
                if (w.cor == Cor.VERMELHO) {
                    w.cor = Cor.PRETO;
                    x.pai.cor = Cor.VERMELHO;
                    rotacaoEsquerda(x.pai);
                    w = x.pai.direita;
                }
                if (w.esquerda.cor == Cor.PRETO && w.direita.cor == Cor.PRETO) {
                    w.cor = Cor.VERMELHO;
                    x = x.pai;
                } else {
                    if (w.direita.cor == Cor.PRETO) {
                        w.esquerda.cor = Cor.PRETO;
                        w.cor = Cor.VERMELHO;
                        rotacaoDireita(w);
                        w = x.pai.direita;
                    }
                    w.cor = x.pai.cor;
                    x.pai.cor = Cor.PRETO;
                    w.direita.cor = Cor.PRETO;
                    rotacaoEsquerda(x.pai);
                    x = this.raiz;
                }
            } else {
                RedBlackNode<T> w = x.pai.esquerda;
                if (w.cor == Cor.VERMELHO) {
                    w.cor = Cor.PRETO;
                    x.pai.cor = Cor.VERMELHO;
                    rotacaoDireita(x.pai);
                    w = x.pai.esquerda;
                }
                if (w.direita.cor == Cor.PRETO && w.esquerda.cor == Cor.PRETO) {
                    w.cor = Cor.VERMELHO;
                    x = x.pai;
                } else {
                    if (w.esquerda.cor == Cor.PRETO) {
                        w.direita.cor = Cor.PRETO;
                        w.cor = Cor.VERMELHO;
                        rotacaoEsquerda(w);
                        w = x.pai.esquerda;
                    }
                    w.cor = x.pai.cor;
                    x.pai.cor = Cor.PRETO;
                    w.esquerda.cor = Cor.PRETO;
                    rotacaoDireita(x.pai);
                    x = this.raiz;
                }
            }
        }
        x.cor = Cor.PRETO;
    }

    /* ==================== TRAVESSIAS ==================== */
    private void preOrder(RedBlackNode<T> node) {
        if (node != NIL) {
            notificarPercurso("PreOrder", node.dado);
            System.out.print(node.dado + " - " + (node.cor == Cor.VERMELHO ? "(R)" : "(P)") + " | ");
            preOrder(node.esquerda);
            preOrder(node.direita);
        }
    }

    public void preOrder() {
        preOrder(this.raiz);
        notificarConclusao();
        System.out.println();
    }

    private void inOrder(RedBlackNode<T> node) {
        if (node != NIL) {
            inOrder(node.esquerda);
            notificarPercurso("InOrder", node.dado);
            System.out.print(node.dado + " - " + (node.cor == Cor.VERMELHO ? "(R)" : "(P)") + " | ");
            inOrder(node.direita);
        }
    }

    public void inOrder() {
        inOrder(this.raiz);
        notificarConclusao();
        System.out.println();
    }

    private void postOrder(RedBlackNode<T> node) {
        if (node != NIL) {
            postOrder(node.esquerda);
            postOrder(node.direita);
            notificarPercurso("PostOrder", node.dado);
            System.out.print(node.dado + " - " + (node.cor == Cor.VERMELHO ? "(R)" : "(P)") + " | ");
        }
    }

    public void postOrder() {
        postOrder(this.raiz);
        notificarConclusao();
        System.out.println();
    }

    /* ==================== UTILITÁRIOS ==================== */
    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
    public RedBlackNode<T> getRootNode() { return raiz; }
}
