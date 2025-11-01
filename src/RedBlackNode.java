enum Cor {
    PRETO, VERMELHO
}

public class RedBlackNode<T extends Comparable<T>> {
    T dado;
    RedBlackNode<T> esquerda;
    RedBlackNode<T> direita;
    RedBlackNode<T> pai;
    Cor cor;

    public RedBlackNode(T dado) {
        this.dado = dado;
        this.esquerda = null;
        this.direita = null;
        this.pai = null;
        this.cor = Cor.VERMELHO;
    }
}
